package org.example.goalinproject.customer_relationship_management.listener;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.customer_relationship_management.service.CrmLiveStreamService;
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
    private final CrmLiveStreamService liveStreamService;

    // 🌟 ĐỊNH NGHĨA SỰ KIỆN NỘI BỘ
    public record LeadTriggerEvent(Long leadId, String triggerType, String triggerCondition) {}

    // 🌟 LẮNG NGHE VÀ XỬ LÝ BẤT ĐỒNG BỘ (Không làm chậm luồng của Sale)
    @Async
    @EventListener
    @Transactional
    public void handleLeadTrigger(LeadTriggerEvent event) {
        log.info("⚡ [AUTOMATION-TRIGGER] Nhận sự kiện {} cho Lead #{}", event.triggerType(), event.leadId());
        String title = "Tương tác mới";
        String message = "Khách hàng #" + event.leadId() + " vừa thực hiện: " + event.triggerType();
        String notiType = "INFO";

        // Tùy chỉnh câu chữ dựa trên loại Trigger
        if ("EMAIL_OPEN".equalsIgnoreCase(event.triggerType())) {
            title = "Khách mở Email!";
            message = "Tuyệt vời! Khách hàng #" + event.leadId() + " vừa mở email chiến dịch!";
            notiType = "EMAIL_OPEN";
        } else if ("SEGMENT_JOIN".equalsIgnoreCase(event.triggerType())) {
            title = "Khách vào Segment";
            message = "Khách hàng #" + event.leadId() + " vừa lọt vào phân khúc tự động.";
            notiType = "SEGMENT_JOIN";
        }
        liveStreamService.broadcastInteraction(title, message, notiType);

        List<CrmAutomationCampaign> matchedCampaigns = campaignRepository.findAll().stream()
                .filter(c -> c.getIsActive()
                        && c.getTriggerType().name().equals(event.triggerType())
                        && (c.getTriggerCondition() == null || c.getTriggerCondition().equals(event.triggerCondition())))
                .toList();

        for (CrmAutomationCampaign campaign : matchedCampaigns) {
            boolean alreadyEnrolled = enrollmentRepository.existsByCampaignIdAndLeadId(campaign.getId(), event.leadId());

            if (!alreadyEnrolled && campaign.getEntryNodeId() != null) {
                CrmAutomationEnrollment newEnrollment = CrmAutomationEnrollment.builder()
                        .campaignId(campaign.getId())
                        .leadId(event.leadId())
                        .currentNodeId(campaign.getEntryNodeId()) // Bắt đầu từ Node đầu tiên
                        .status("ACTIVE")
                        .executeAt(LocalDateTime.now()) // Đưa vào Queue ngay lập tức
                        .build();

                enrollmentRepository.save(newEnrollment);
                log.info("🎯 Đã đưa Lead #{} vào Queue của Chiến dịch #{}", event.leadId(), campaign.getId());
            }
        }
    }
}
