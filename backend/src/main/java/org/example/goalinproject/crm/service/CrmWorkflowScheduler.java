package org.example.goalinproject.crm.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.crm.dto.request.SendBulkRequestDto;
import org.example.goalinproject.crm.enums.LeadStage;
import org.example.goalinproject.entity.CrmLead;
import org.example.goalinproject.entity.CrmWorkflow;
import org.example.goalinproject.repository.CrmLeadRepository;
import org.example.goalinproject.repository.CrmWorkflowRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class CrmWorkflowScheduler {

    private final CrmWorkflowRepository workflowRepository;
    private final CrmCampaignService campaignService;
    private final CrmLeadRepository leadRepository; // 🌟 THÊM REPOSITORY VÀO ĐỂ TRUY VẤN

    // Cứ 60 giây Bot sẽ thức dậy một lần
    @Scheduled(fixedRate = 60000)
    public void scanAndExecuteWorkflows() {
        log.info("🤖 [Bot Automation] Đang thức dậy quét Kịch bản tự động...");

        List<CrmWorkflow> activeWorkflows = workflowRepository.findAll().stream()
                .filter(CrmWorkflow::getIsActive)
                .toList();

        for (CrmWorkflow workflow : activeWorkflows) {

            // 🌟 NHÁNH 1: KHI HỌC VIÊN ĐƯỢC GẮN TAG NHU CẦU (Code cũ của bạn)
            if ("TAG_ADDED".equals(workflow.getTriggerType())) {
                String tagCondition = workflow.getTriggerCondition();
                Long templateId = workflow.getActionTemplateId();

                if ("SEND_EMAIL".equals(workflow.getActionType()) && templateId != null) {
                    SendBulkRequestDto request = new SendBulkRequestDto();
                    request.setTemplateId(templateId);
                    request.setTargetTags(List.of(tagCondition));

                    String jobId = "AUTO-TAG-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
                    log.info("🤖 [Bot] Kích hoạt kịch bản TAG_ADDED: '{}'", workflow.getRuleName());
                    campaignService.processBulkEmailAsync(request, jobId);
                }
            }

            // 🌟 NHÁNH 2: CẢNH BÁO SLA QUÁ HẠN 24H (THÊM MỚI)
            else if ("SLA_VIOLATED".equals(workflow.getTriggerType())) {
                // 1. Lấy mốc thời gian cách đây đúng 24 tiếng
                LocalDateTime yesterday = LocalDateTime.now().minusHours(24);

                // 2. Lùng sục trong DB xem ông Lead nào nằm ở cột NEW quá 24 tiếng
                List<CrmLead> violatedLeads = leadRepository.findByCurrentStageAndCreatedAtBefore(LeadStage.NEW, yesterday);

                if (!violatedLeads.isEmpty() && "NOTIFY_MANAGER".equals(workflow.getActionType())) {
                    for (CrmLead lead : violatedLeads) {
                        // In ra Console màu đỏ cho ngầu
                        log.warn("🚨 [SLA Báo động] Lead ID: {} đã bị Sale ID: {} bỏ quên quá 24h!",
                                lead.getId(), lead.getAssignedTo() != null ? lead.getAssignedTo() : "N/A");

                        // TODO: Gọi NotificationService khi xong
                        // notificationService.sendWarningToManager("Lead ID " + lead.getId() + " đang bị bỏ lỡ!");
                    }
                }
            }
        }
        log.info("🤖 [Bot Automation] Quét xong. Đi ngủ tiếp!");
    }
}