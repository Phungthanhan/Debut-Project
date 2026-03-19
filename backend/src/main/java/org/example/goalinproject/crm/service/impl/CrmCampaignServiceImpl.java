package org.example.goalinproject.crm.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.common.notification.email.EmailService;
import org.example.goalinproject.crm.dto.request.SendBulkRequestDto;
import org.example.goalinproject.crm.dto.request.SendSingleEmailRequestDto; // 🌟 BẮT BUỘC PHẢI IMPORT CÁI NÀY
import org.example.goalinproject.crm.service.CrmCampaignService;
import org.example.goalinproject.entity.ClassEntity;
import org.example.goalinproject.entity.CrmActivity;
import org.example.goalinproject.entity.CrmLead;
import org.example.goalinproject.entity.CrmTemplate;
import org.example.goalinproject.entity.StudentProfiles;
import org.example.goalinproject.repository.ClassRepository;
import org.example.goalinproject.repository.CrmActivityRepository;
import org.example.goalinproject.repository.CrmLeadRepository;
import org.example.goalinproject.repository.CrmTemplateRepository;
import org.example.goalinproject.repository.StudentProfileRepository;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class CrmCampaignServiceImpl implements CrmCampaignService {

    private final EmailService emailService;
    private final CrmTemplateRepository templateRepository;
    private final CrmLeadRepository leadRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final ClassRepository classRepository;
    private final CrmActivityRepository activityRepository;

    // =========================================================================
    // 1. CHIẾN DỊCH MARKETING: GỬI HÀNG LOẠT (BULK EMAIL)
    // =========================================================================
    @Override
    @Async
    @Transactional
    public void processBulkEmailAsync(SendBulkRequestDto request, String jobId) {
        log.info("[{}] Đang bắt đầu quét danh sách khách hàng...", jobId);

        try {
            CrmTemplate template = templateRepository.findById(request.getTemplateId())
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy mẫu truyền thông với ID: " + request.getTemplateId()));

            List<CrmLead> targetLeads = leadRepository.findLeadsByTagCodes(request.getTargetTags());

            int successCount = 0;

            for (CrmLead lead : targetLeads) {
                try {
                    // 🛡️ CHỐT CHẶN ANTI-SPAM
                    String logMarker = "[TemplateID:" + template.getId() + "]";
                    boolean isAlreadySent = activityRepository.existsByLeadIdAndActivityTypeAndContentContaining(
                            lead.getId(), "SYSTEM_EMAIL", logMarker);

                    if (isAlreadySent) {
                        log.info("[{}] Bỏ qua Lead ID {}: Đã từng nhận email này rồi.", jobId, lead.getId());
                        continue;
                    }

                    StudentProfiles student = studentProfileRepository.findById(lead.getStudentId()).orElse(null);
                    if (student == null || student.getUser() == null || student.getUser().getEmail() == null) {
                        continue;
                    }

                    String realEmail = student.getUser().getEmail();
                    String realName = student.getFullName() != null ? student.getFullName() : "bạn";

                    String realClassName = "Lớp học chưa xác định";
                    if (lead.getClassId() != null) {
                        ClassEntity classEntity = classRepository.findById(lead.getClassId()).orElse(null);
                        if (classEntity != null && classEntity.getTitle() != null) {
                            realClassName = classEntity.getTitle();
                        }
                    }

                    String personalizedContent = template.getContent()
                            .replace("{{student_name}}", realName)
                            .replace("{{class_name}}", realClassName);

                    emailService.sendEmail(realEmail, template.getName(), personalizedContent);

                    CrmActivity activity = CrmActivity.builder()
                            .leadId(lead.getId())
                            .activityType("SYSTEM_EMAIL")
                            .content("Hệ thống tự động gửi Email: " + template.getName() + " " + logMarker)
                            .build();
                    activityRepository.save(activity);

                    successCount++;
                    log.info("[{}] Đã gửi thành công và ghi Log cho Lead ID: {}", jobId, lead.getId());
                    Thread.sleep(100);

                } catch (Exception e) {
                    log.error("[{}] Lỗi khi gửi mail cho Lead ID {}: {}", jobId, lead.getId(), e.getMessage());
                }
            }

            log.info("[{}] HOÀN THÀNH CHIẾN DỊCH! Đã gửi mới thành công {}/{} email.", jobId, successCount, targetLeads.size());

        } catch (Exception e) {
            log.error("[{}] Có lỗi nghiêm trọng xảy ra làm gián đoạn chiến dịch: {}", jobId, e.getMessage());
        }
    }

    // =========================================================================
    // 2. TỰ ĐỘNG HÓA KỊCH BẢN: GỬI CHĂM SÓC CÁ NHÂN (1 NGƯỜI DÙNG)
    // =========================================================================
    @Override
    @Async
    @Transactional
    public void sendSingleEmailAsync(SendSingleEmailRequestDto request, String jobId) {
        log.info("[{}] Đang kích hoạt gửi Email VIP cho 1 khách hàng...", jobId);

        try {
            // 1. Lấy thông tin Template
            CrmTemplate template = templateRepository.findById(request.getTemplateId())
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy mẫu truyền thông với ID: " + request.getTemplateId()));

            // 2. Tìm ID của thẻ Lead để chuẩn bị ghi Log
            Long targetLeadId = null;
            Long classId = null;

            // 🌟 ĐÃ FIX: Gọi query trực tiếp thay vì findAll()
            CrmLead matchedLead = leadRepository.findFirstByStudentId(request.getStudentId());

            if (matchedLead != null) {
                targetLeadId = matchedLead.getId();
                classId = matchedLead.getClassId();
            }

            // 3. 🛡️ CHỐT CHẶN ANTI-SPAM (Bảo vệ khách VIP khỏi thư rác)
            if (targetLeadId != null) {
                String logMarker = "[TemplateID:" + template.getId() + "]";
                boolean isAlreadySent = activityRepository.existsByLeadIdAndActivityTypeAndContentContaining(
                        targetLeadId, "SYSTEM_EMAIL", logMarker);

                if (isAlreadySent) {
                    log.info("[{}] Bỏ qua: Khách hàng Nóng (Lead ID: {}) đã nhận được chùm Email này rồi.", jobId, targetLeadId);
                    return; // Dừng luôn, không gửi nữa
                }
            }

            // 4. Lấy thông tin Email và Tên Học viên
            StudentProfiles student = studentProfileRepository.findById(request.getStudentId()).orElse(null);
            if (student == null || student.getUser() == null || student.getUser().getEmail() == null) {
                log.warn("[{}] Bỏ qua vì không tìm thấy địa chỉ Email của học viên ID: {}", jobId, request.getStudentId());
                return;
            }

            String realEmail = student.getUser().getEmail();
            String realName = student.getFullName() != null ? student.getFullName() : "bạn";

            String realClassName = "Lớp học chưa xác định";
            if (classId != null) {
                ClassEntity classEntity = classRepository.findById(classId).orElse(null);
                if (classEntity != null && classEntity.getTitle() != null) {
                    realClassName = classEntity.getTitle();
                }
            }

            // 5. Thay thế Biến động thành chữ thật
            String personalizedContent = template.getContent()
                    .replace("{{student_name}}", realName)
                    .replace("{{class_name}}", realClassName);

            // 6. Gửi Email thật đi
            emailService.sendEmail(realEmail, template.getName(), personalizedContent);

            // 7. Ghi Log vào cột Lịch sử CRM
            if (targetLeadId != null) {
                CrmActivity activity = CrmActivity.builder()
                        .leadId(targetLeadId)
                        .activityType("SYSTEM_EMAIL")
                        .content("Hệ thống tự động gửi Email chăm sóc Khách Nóng: " + template.getName() + " [TemplateID:" + template.getId() + "]")
                        .build();
                activityRepository.save(activity);
            }

            log.info("[{}] Đã gửi thành công Email tới Khách Nóng: {}", jobId, realEmail);

        } catch (Exception e) {
            log.error("[{}] Lỗi nghiêm trọng khi gửi mail đơn cho khách Nóng: {}", jobId, e.getMessage());
        }
    }
}