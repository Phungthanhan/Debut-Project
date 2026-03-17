package org.example.goalinproject.crm.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.crm.dto.request.SendBulkRequestDto;
import org.example.goalinproject.entity.CrmWorkflow;
import org.example.goalinproject.repository.CrmWorkflowRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class CrmWorkflowScheduler {

    private final CrmWorkflowRepository workflowRepository;
    private final CrmCampaignService campaignService; // Gọi API gửi mail ngầm Ngày 7

    // Cứ 60 giây (60000ms) Bot sẽ thức dậy một lần
    @Scheduled(fixedRate = 60000)
    public void scanAndExecuteWorkflows() {
        log.info("🤖 [Bot Automation] Đang thức dậy quét Kịch bản tự động...");

        // 1. Lấy tất cả các Kịch bản đang bật (Active) từ Database
        List<CrmWorkflow> activeWorkflows = workflowRepository.findAll().stream()
                .filter(CrmWorkflow::getIsActive)
                .toList();

        for (CrmWorkflow workflow : activeWorkflows) {
            // Nếu sự kiện là "Gắn Tag"
            if ("TAG_ADDED".equals(workflow.getTriggerType())) {
                String tagCondition = workflow.getTriggerCondition(); // VD: #DuHoc
                Long templateId = workflow.getActionTemplateId();

                // Nếu hành động là "Gửi Email"
                if ("SEND_EMAIL".equals(workflow.getActionType()) && templateId != null) {

                    SendBulkRequestDto request = new SendBulkRequestDto();
                    request.setTemplateId(templateId);
                    request.setTargetTags(List.of(tagCondition));

                    String jobId = "AUTO-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
                    log.info("🤖 [Bot Automation] Kích hoạt kịch bản: '{}'. JobID: {}", workflow.getRuleName(), jobId);

                    // 2. Kích hoạt luồng gửi mail ngầm (Gọi CrmCampaignService)
                    campaignService.processBulkEmailAsync(request, jobId);
                }
            }
        }
        log.info("🤖 [Bot Automation] Quét xong. Đi ngủ tiếp!");
    }
}