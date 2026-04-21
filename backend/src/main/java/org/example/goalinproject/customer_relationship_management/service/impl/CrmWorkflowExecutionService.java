package org.example.goalinproject.customer_relationship_management.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.common.notification.payload.NotificationPayloads;
import org.example.goalinproject.common.notification.service.NotificationFacadeService;
import org.example.goalinproject.customer_relationship_management.dto.response.LeadPreviewDto;
import org.example.goalinproject.customer_relationship_management.service.CrmSegmentService;
import org.example.goalinproject.customer_relationship_management.service.utils.WorkflowTimeUtil; // 🌟 IMPORT TIỆN ÍCH KHUNG GIỜ
import org.example.goalinproject.entity.*;
import org.example.goalinproject.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class CrmWorkflowExecutionService {

    private final CrmAutomationEnrollmentRepository enrollmentRepository;
    private final CrmAutomationNodeRepository nodeRepository;
    private final CrmLeadRepository leadRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final NotificationFacadeService notificationFacadeService;
    private final CrmTemplateRepository crmTemplateRepository;
    private final CrmAutomationCampaignRepository campaignRepository;
    private final CrmSegmentRepository segmentRepository;

    // INJECT THÊM SERVICE NÀY ĐỂ ROBOT GỌI HÀM LỌC PHÂN KHÚC
    private final CrmSegmentService segmentService;

    // =========================================================================
    // 🤖 ROBOT 1: QUÉT PHÂN KHÚC ĐỂ TÌM KHÁCH MỚI NHÉT VÀO LUỒNG
    // =========================================================================
    @Transactional
    public void scanAndEnrollLeads() {
        List<CrmAutomationCampaign> activeCampaigns = campaignRepository.findAll().stream()
                .filter(c -> c.getIsActive() && "SEGMENT".equals(c.getTriggerType().name()))
                .toList();

        for (CrmAutomationCampaign campaign : activeCampaigns) {
            try {
                if (campaign.getTriggerCondition() == null || campaign.getEntryNodeId() == null) continue;

                Long segmentId = Long.parseLong(campaign.getTriggerCondition());
                CrmSegment segment = segmentRepository.findById(segmentId).orElse(null);
                if (segment == null) continue;

                List<LeadPreviewDto> matchedLeads = segmentService.previewSegmentLeads(segment.getFiltersJson());

                for (LeadPreviewDto lead : matchedLeads) {
                    if (!enrollmentRepository.existsByCampaignIdAndLeadId(campaign.getId(), lead.getId())) {
                        CrmAutomationEnrollment newEnrollment = CrmAutomationEnrollment.builder()
                                .campaignId(campaign.getId())
                                .leadId(lead.getId())
                                .currentNodeId(campaign.getEntryNodeId())
                                .status("ACTIVE")
                                .executeAt(LocalDateTime.now())
                                .build();
                        enrollmentRepository.save(newEnrollment);
                        log.info("🎉 Kéo Lead ID #{} vào Chiến dịch ID #{}", lead.getId(), campaign.getId());
                    }
                }
            } catch (Exception e) {
                log.error("❌ Lỗi khi quét Phân khúc cho Campaign ID {}: {}", campaign.getId(), e.getMessage());
            }
        }
    }

    // =========================================================================
    // 🤖 ROBOT 2: THỰC THI CÁC BƯỚC (Gửi mail, Delay, Rẽ nhánh)
    // =========================================================================
    @Transactional
    public void executePendingWorkflows() {
        LocalDateTime now = LocalDateTime.now();
        // TÌM TIẾN TRÌNH ACTIVE VÀ ĐẾN GIỜ CHẠY
        List<CrmAutomationEnrollment> pendingList = enrollmentRepository
                .findByStatusAndExecuteAtLessThanEqual("ACTIVE", now);

        if (pendingList.isEmpty()) return;

        log.info("🚀 [WORKFLOW-ENGINE] Đang xử lý {} tiến trình tới hạn...", pendingList.size());

        for (CrmAutomationEnrollment enrollment : pendingList) {
            try {
                processSingleEnrollment(enrollment, now);
            } catch (Exception e) {
                log.error("❌ Lỗi xử lý tiến trình ID {}: {}", enrollment.getId(), e.getMessage());
                enrollment.setStatus("FAILED");
                enrollmentRepository.save(enrollment);
            }
        }
    }

    private void processSingleEnrollment(CrmAutomationEnrollment enrollment, LocalDateTime now) {

        // 1. LẤY CAMPAIGN VÀ KIỂM TRA VAN AN TOÀN (EXIT GOAL)
        CrmAutomationCampaign campaign = campaignRepository.findById(enrollment.getCampaignId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Campaign"));

        if (campaign.getExitSegmentId() != null) {
            if (checkIsLeadInSegment(enrollment.getLeadId(), campaign.getExitSegmentId())) {
                log.info("🛑 HỦY KỊCH BẢN: Lead #{} đã đạt điều kiện dừng (Lọt vào Phân khúc #{})", enrollment.getLeadId(), campaign.getExitSegmentId());
                enrollment.setStatus("CANCELLED");
                enrollmentRepository.save(enrollment);
                return; // DỪNG LUÔN, không chạy Node nào nữa
            }
        }

        // 2. KIỂM TRA XEM ĐÃ HẾT ĐƯỜNG CHƯA
        Long currentNodeId = enrollment.getCurrentNodeId();
        if (currentNodeId == null) {
            enrollment.setStatus("COMPLETED");
            enrollmentRepository.save(enrollment);
            log.info("✅ Khách hàng ID {} đã đi đến cuối kịch bản.", enrollment.getLeadId());
            return;
        }

        CrmAutomationNode node = nodeRepository.findById(currentNodeId)
                .orElseThrow(() -> new RuntimeException("Node không tồn tại"));

        Map<String, Object> config = node.getConfigJson();
        Long nextNodeId = node.getNextNodeId();
        LocalDateTime nextExecuteAt = now;

        CrmLead lead = leadRepository.findById(enrollment.getLeadId())
                .orElseThrow(() -> new RuntimeException("Lead không tồn tại"));

        // 3. THỰC THI LOGIC THEO LOẠI NODE
        switch (node.getNodeType()) {
            case ACTION_SEND_EMAIL:
                if (lead.getIsSubscribedEmail() != null && !lead.getIsSubscribedEmail()) {
                    log.warn("🛑 BỎ QUA Lead ID {}: Khách đã Unsubscribe Email!", lead.getId());
                    break;
                }

                Long brevoTemplateId = Long.valueOf(config.get("templateId").toString());
                CrmTemplate template = crmTemplateRepository.findByProviderTemplateIdAndChannel(String.valueOf(brevoTemplateId), "EMAIL")
                        .orElse(null);

                Map<String, Object> dynamicVariables;
                if (template != null) {
                    dynamicVariables = buildDynamicVariablesForLead(lead, template.getRequiredVariables());
                } else {
                    dynamicVariables = new HashMap<>(); // Fail-safe
                }

                log.info("📧 Đẩy lệnh gửi Email (Mẫu Brevo: {}) cho Lead ID {}", brevoTemplateId, lead.getId());

                // 🌟 1. Đóng gói biến động vào Payload chuẩn
                NotificationPayloads.CustomCampaignPayload payload = new NotificationPayloads.CustomCampaignPayload(
                        lead.getFullName() != null ? lead.getFullName() : "Khách hàng",
                        dynamicVariables
                );
                // 🌟 2. Gọi Facade bằng Payload thay vì Map
                if (lead.getStudentId() != null) {
                    // Gửi cho User đã có tài khoản
                    notificationFacadeService.sendCrmEmailNotification(
                            lead.getStudentId(),
                            brevoTemplateId,
                            payload // 🔥 Đã đổi từ dynamicVariables sang payload
                    );
                } else {
                    // Gửi cho Khách vãng lai (Guest)
                    String email = extractEmailFromLead(lead);
                    if (email != null && !email.isEmpty()) {
                        notificationFacadeService.sendCrmEmailToGuest(
                                email,
                                brevoTemplateId,
                                payload // 🔥 Đã đổi từ dynamicVariables sang payload
                        );
                    } else {
                        log.warn("⚠️ Lead ID {} không có Email, bỏ qua bước gửi Mail.", lead.getId());
                    }
                }
                break;

            case ACTION_SEND_ZALO:
                log.info("💬 Tạm bỏ qua gửi Zalo cho Lead {} vì hệ thống đang dùng Brevo.", enrollment.getLeadId());
                break;

            case DELAY:
                Object durationObj = config.get("duration");
                Object unitObj = config.get("unit");

                // 🌟 BƯỚC 1: Đọc cờ "workingHoursOnly" từ chuỗi JSON của Frontend gửi xuống
                boolean workingHoursOnly = config.containsKey("workingHoursOnly")
                        && Boolean.parseBoolean(config.get("workingHoursOnly").toString());

                int duration = durationObj != null ? Integer.parseInt(durationObj.toString()) : 0;
                String unit = unitObj != null ? unitObj.toString() : "DAYS";

                log.info("⏳ Khách ID {} sẽ chờ {} {} trước khi đi tiếp.", enrollment.getLeadId(), duration, unit);

                // 🌟 BƯỚC 2: Cộng thời gian bình thường
                if ("MINUTES".equals(unit)) {
                    nextExecuteAt = now.plusMinutes(duration);
                } else if ("HOURS".equals(unit)) {
                    nextExecuteAt = now.plusHours(duration);
                } else {
                    nextExecuteAt = now.plusDays(duration);
                }

                // 🌟 BƯỚC 3: KÍCH HOẠT KHUNG GIỜ AN TOÀN (Nếu người dùng bật)
                if (workingHoursOnly) {
                    nextExecuteAt = WorkflowTimeUtil.adjustToSafeTimeWindow(nextExecuteAt);
                    log.info("🛡️ Khung giờ an toàn được bật. Đã ép thời gian gửi tiếp theo thành: {}", nextExecuteAt);
                }
                break;

            case CONDITION:
                boolean isConditionMet = true; // Phase 1 tạm True
                if (!isConditionMet) {
                    nextNodeId = node.getFalseNextNodeId();
                }
                break;

            default:
                log.warn("⚠️ Loại Node {} chưa được hỗ trợ!", node.getNodeType());
        }

        // 4. CHỐT SỔ: CẬP NHẬT TRẠNG THÁI TIẾN TRÌNH
        enrollment.setCurrentNodeId(nextNodeId);
        enrollment.setExecuteAt(nextExecuteAt);

        if (nextNodeId == null && !node.getNodeType().name().equals("DELAY")) {
            enrollment.setStatus("COMPLETED");
        }

        enrollmentRepository.save(enrollment);
    }

    // =========================================================================
    // HÀM PHỤ TRỢ (HELPER METHODS)
    // =========================================================================

    private boolean checkIsLeadInSegment(Long leadId, Long segmentId) {
        try {
            CrmSegment segment = segmentRepository.findById(segmentId).orElseThrow();
            List<LeadPreviewDto> leads = segmentService.previewSegmentLeads(segment.getFiltersJson());
            return leads.stream().anyMatch(l -> l.getId().equals(leadId));
        } catch (Exception e) {
            log.error("❌ Lỗi khi kiểm tra Exit Goal: {}", e.getMessage());
            return false;
        }
    }

    private String extractEmailFromLead(CrmLead lead) {
        // Đọc thẳng từ cột email (Nhanh và an toàn)
        return lead.getEmail();
    }

    @Transactional
    public void cleanupOldData(int daysToKeep) {
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(daysToKeep);
        int deletedCount = enrollmentRepository.deleteOldFinishedEnrollments(cutoffDate);
        if (deletedCount > 0) {
            log.info("🧹 [CLEANUP] Đã dọn dẹp {} bản ghi automation cũ hơn {} ngày.", deletedCount, daysToKeep);
        }
    }

    private Map<String, Object> buildDynamicVariablesForLead(CrmLead lead, List<String> requiredVariables) {
        Map<String, Object> params = new HashMap<>();
        if (requiredVariables == null || requiredVariables.isEmpty()) return params;

        // 🌟 1. Lấy dữ liệu tĩnh từ cột cứng của Lead
        String leadName = lead.getFullName() != null ? lead.getFullName() : "Quý khách";
        String leadPhone = lead.getPhone() != null ? lead.getPhone() : "";
        String leadEmail = lead.getEmail() != null ? lead.getEmail() : "";

        // 🌟 2. Nếu là Học viên, ưu tiên lấy data mới nhất từ Hồ sơ (phòng khi họ tự update)
        if (lead.getStudentId() != null) {
            final String[] pName = {leadName};
            final String[] pPhone = {leadPhone};
            studentProfileRepository.findByUserId(lead.getStudentId()).ifPresent(profile -> {
                if (profile.getFullName() != null && !profile.getFullName().isEmpty()) pName[0] = profile.getFullName();
                if (profile.getPhone() != null && !profile.getPhone().isEmpty()) pPhone[0] = profile.getPhone();
            });
            leadName = pName[0];
            leadPhone = pPhone[0];
        }

        // 🌟 3. Mapping các biến vào danh sách Brevo yêu cầu
        for (String varName : requiredVariables) {
            if (varName.equalsIgnoreCase("studentName") || varName.equalsIgnoreCase("fullName") || varName.equalsIgnoreCase("name")) {
                params.put(varName, leadName);
            }
            else if (varName.equalsIgnoreCase("phone") || varName.equalsIgnoreCase("phoneNumber")) {
                params.put(varName, leadPhone);
            }
            else if (varName.equalsIgnoreCase("email")) {
                params.put(varName, leadEmail);
            }
            else if (varName.equalsIgnoreCase("expectedRevenue")) {
                params.put(varName, lead.getExpectedRevenue() != null ? lead.getExpectedRevenue() : 0);
            }
            else if (varName.equalsIgnoreCase("utmSource")) {
                params.put(varName, lead.getUtmSource() != null ? lead.getUtmSource() : "");
            }
            else {
                // Các thông tin mở rộng khác (Ví dụ link Affiliate, Môn học quan tâm...) vẫn lấy từ JSONB
                if (lead.getCustomData() != null && lead.getCustomData().containsKey(varName)) {
                    params.put(varName, lead.getCustomData().get(varName));
                } else {
                    params.put(varName, "");
                }
            }
        }
        return params;
    }
}