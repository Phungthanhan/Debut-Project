package org.example.goalinproject.crm.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.common.notification.service.NotificationFacadeService;
import org.example.goalinproject.crm.dto.request.SendBulkRequestDto;
import org.example.goalinproject.crm.dto.request.SendSingleEmailRequestDto;
import org.example.goalinproject.crm.service.CrmCampaignService;
import org.example.goalinproject.entity.ClassEntity;
import org.example.goalinproject.entity.CrmActivity;
import org.example.goalinproject.entity.CrmLead;
import org.example.goalinproject.entity.CrmTemplate;
import org.example.goalinproject.entity.StudentProfiles;
import org.example.goalinproject.entity.User;
import org.example.goalinproject.repository.ClassRepository;
import org.example.goalinproject.repository.CrmActivityRepository;
import org.example.goalinproject.repository.CrmLeadRepository;
import org.example.goalinproject.repository.CrmTemplateRepository;
import org.example.goalinproject.repository.StudentProfileRepository;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class CrmCampaignServiceImpl implements CrmCampaignService {

    // 🌟 ĐÃ ĐỔI: Sử dụng Hàng đợi Notification (Queue) thay vì gửi trực tiếp
    private final NotificationFacadeService notificationFacadeService;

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
                    // Chốt chặn Anti-spam
                    String logMarker = "[BrevoTemplateID:" + template.getBrevoTemplateId() + "]";
                    boolean isAlreadySent = activityRepository.existsByLeadIdAndActivityTypeAndContentContaining(
                            lead.getId(), "SYSTEM_EMAIL", logMarker);

                    if (isAlreadySent) continue;

                    StudentProfiles student = studentProfileRepository.findById(lead.getStudentId()).orElse(null);
                    if (student == null || student.getUser() == null || student.getUser().getId() == null) continue;

                    User user = student.getUser();
                    String realName = student.getFullName() != null ? student.getFullName() : "Bạn";
                    String realClassName = getClassName(lead.getClassId());

                    // 🌟 ĐÓNG GÓI BIẾN (Brevo sẽ tự điền)
                    Map<String, Object> params = new HashMap<>();
                    params.put("student_name", realName);
                    params.put("class_name", realClassName);

                    // 🌟 ĐẨY VÀO QUEUE (Hàm này bạn đã viết ở bước trước)
                    notificationFacadeService.sendCrmEmailNotification(user.getId(), template.getBrevoTemplateId(), params);

                    // Ghi Log CRM
                    CrmActivity activity = CrmActivity.builder()
                            .leadId(lead.getId())
                            .activityType("SYSTEM_EMAIL")
                            .content("Đã đưa vào Queue chờ gửi Brevo Email: " + template.getName() + " " + logMarker)
                            .build();
                    activityRepository.save(activity);

                    successCount++;
                } catch (Exception e) {
                    log.error("[{}] Lỗi khi đưa mail vào queue cho Lead ID {}: {}", jobId, lead.getId(), e.getMessage());
                }
            }
            log.info("[{}] HOÀN THÀNH CHIẾN DỊCH! Đã đẩy vào queue {} email.", jobId, successCount);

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
            CrmTemplate template = templateRepository.findById(request.getTemplateId())
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy mẫu truyền thông."));

            Long targetLeadId = null;
            Long classId = null;
            CrmLead matchedLead = leadRepository.findFirstByStudentId(request.getStudentId());

            if (matchedLead != null) {
                targetLeadId = matchedLead.getId();
                classId = matchedLead.getClassId();

                String logMarker = "[BrevoTemplateID:" + template.getBrevoTemplateId() + "]";
                boolean isAlreadySent = activityRepository.existsByLeadIdAndActivityTypeAndContentContaining(
                        targetLeadId, "SYSTEM_EMAIL", logMarker);
                if (isAlreadySent) return;
            }

            StudentProfiles student = studentProfileRepository.findById(request.getStudentId()).orElse(null);
            if (student == null || student.getUser() == null || student.getUser().getId() == null) return;

            User user = student.getUser();
            String realName = student.getFullName() != null ? student.getFullName() : "Bạn";
            String realClassName = getClassName(classId);

            // ĐÓNG GÓI BIẾN
            Map<String, Object> params = new HashMap<>();
            params.put("student_name", realName);
            params.put("class_name", realClassName);

            // ĐẨY VÀO QUEUE
            notificationFacadeService.sendCrmEmailNotification(user.getId(), template.getBrevoTemplateId(), params);

            if (targetLeadId != null) {
                CrmActivity activity = CrmActivity.builder()
                        .leadId(targetLeadId)
                        .activityType("SYSTEM_EMAIL")
                        .content("Đã đưa vào Queue gửi Email khách Nóng: " + template.getName() + " [BrevoTemplateID:" + template.getBrevoTemplateId() + "]")
                        .build();
                activityRepository.save(activity);
            }
        } catch (Exception e) {
            log.error("[{}] Lỗi nghiêm trọng khi gửi mail đơn cho khách Nóng: {}", jobId, e.getMessage());
        }
    }

    // Hàm tiện ích lấy tên lớp học
    private String getClassName(Long classId) {
        if (classId != null) {
            ClassEntity classEntity = classRepository.findById(classId).orElse(null);
            if (classEntity != null && classEntity.getTitle() != null) {
                return classEntity.getTitle();
            }
        }
        return "Lớp học chưa xác định";
    }
}