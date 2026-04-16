package org.example.goalinproject.customer_relationship_management.listener;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.entity.CrmAutomationCampaign;
import org.example.goalinproject.entity.CrmAutomationEnrollment;
import org.example.goalinproject.repository.CrmAutomationCampaignRepository;
import org.example.goalinproject.repository.CrmAutomationEnrollmentRepository;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class CrmAutomationTriggerListener {

    private final CrmAutomationCampaignRepository campaignRepository;
    private final CrmAutomationEnrollmentRepository enrollmentRepository;

    // 🌟 ĐỊNH NGHĨA SỰ KIỆN NỘI BỘ
    public record LeadTriggerEvent(Long leadId, String triggerType, String triggerCondition) {}

    // 🌟 LẮNG NGHE VÀ XỬ LÝ BẤT ĐỒNG BỘ (Không làm chậm luồng của Sale)
    @Async
    @EventListener
    @Transactional
    public void handleLeadTrigger(LeadTriggerEvent event) {
        log.info("⚡ [AUTOMATION-TRIGGER] Nhận sự kiện {} cho Lead #{}", event.triggerType(), event.leadId());

        // 1. Tìm các Chiến dịch (Campaign) đang Active và khớp với loại Trigger này
        List<CrmAutomationCampaign> matchedCampaigns = campaignRepository.findAll().stream()
                .filter(c -> c.getIsActive()
                        && c.getTriggerType().name().equals(event.triggerType())
                        && (c.getTriggerCondition() == null || c.getTriggerCondition().equals(event.triggerCondition())))
                .toList();

        // 2. Đẩy Lead vào Queue (Enrollment) của các chiến dịch đó
        for (CrmAutomationCampaign campaign : matchedCampaigns) {
            boolean alreadyEnrolled = enrollmentRepository.existsByCampaignIdAndLeadId(campaign.getId(), event.leadId());

            if (!alreadyEnrolled && campaign.getEntryNodeId() != null) {
                CrmAutomationEnrollment newEnrollment = CrmAutomationEnrollment.builder()
                        .campaignId(campaign.getId())
                        .leadId(event.leadId())
                        .currentNodeId(campaign.getEntryNodeId()) // Bắt đầu từ Node đầu tiên (có thể là Node DELAY)
                        .status("ACTIVE")
                        .executeAt(LocalDateTime.now()) // Đưa vào Queue ngay lập tức, Robot sẽ tự tính toán thời gian Delay của Node
                        .build();

                enrollmentRepository.save(newEnrollment);
                log.info("🎯 Đã đưa Lead #{} vào Queue của Chiến dịch #{}", event.leadId(), campaign.getId());
            }
        }
    }
}
