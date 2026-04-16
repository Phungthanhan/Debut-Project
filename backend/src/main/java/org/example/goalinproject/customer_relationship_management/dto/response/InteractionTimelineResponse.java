package org.example.goalinproject.customer_relationship_management.dto.response;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class InteractionTimelineResponse {
    private Long interactionId;
    private Long leadId;
    private String leadName; // (Tùy chọn) Dùng khi xem báo cáo theo Campaign
    private Long campaignId;
    private String campaignName;
    private Long templateId;
    private String templateName;
    private String channel; // EMAIL, ZALO, SMS
    private String interactionType;
    private String trackingData;
    private String details;
    private LocalDateTime interactedAt;
}
