package org.example.goalinproject.crm.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.common.notification.email.EmailService;
import org.example.goalinproject.crm.dto.request.SendBulkRequestDto;
import org.example.goalinproject.crm.service.CrmCampaignService;
import org.example.goalinproject.entity.ClassEntity;
import org.example.goalinproject.entity.CrmActivity;
import org.example.goalinproject.entity.CrmLead;
import org.example.goalinproject.entity.CrmTemplate;
import org.example.goalinproject.entity.StudentProfiles;
import org.example.goalinproject.repository.ClassRepository;
import org.example.goalinproject.repository.CrmActivityRepository; // 🌟 BẮT BUỘC PHẢI CÓ CÁI NÀY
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
    private final CrmActivityRepository activityRepository; // 🌟 BẮT BUỘC PHẢI CÓ CÁI NÀY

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
                    // ==============================================================
                    // 🛡️ CHỐT CHẶN ANTI-SPAM: KIỂM TRA LỊCH SỬ TRƯỚC KHI GỬI
                    // ==============================================================
                    String logMarker = "[TemplateID:" + template.getId() + "]";
                    boolean isAlreadySent = activityRepository.existsByLeadIdAndActivityTypeAndContentContaining(
                            lead.getId(), "SYSTEM_EMAIL", logMarker);

                    if (isAlreadySent) {
                        log.info("[{}] Bỏ qua Lead ID {}: Đã từng nhận email này rồi.", jobId, lead.getId());
                        continue; // Bỏ qua, chạy sang người tiếp theo luôn!
                    }
                    // ==============================================================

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

                    // 1. GỬI EMAIL THẬT
                    emailService.sendEmail(realEmail, template.getName(), personalizedContent);

                    // 2. GHI LOG VÀO BẢNG HOẠT ĐỘNG (Để chặn Spam lần sau)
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
}