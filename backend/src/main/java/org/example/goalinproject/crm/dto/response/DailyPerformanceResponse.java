// src/main/java/org/example/goalinproject/crm/dto/response/DailyPerformanceResponse.java
package org.example.goalinproject.crm.dto.response;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class DailyPerformanceResponse {
    private OverviewMetrics overview;
    private List<ActivityLogDto> timeline;
    private List<WonLeadDto> wonLeads;

    @Data
    @Builder
    public static class OverviewMetrics {
        private long newLeadsAssigned; // Lead mới nhận hôm nay
        private long leadsWon;         // Chốt thành công
        private long leadsLost;        // Trượt
        private long totalActivities;  // Tổng số lượt gọi/nhắn/note
        private long slaViolated;      // Số lead đang bị quá hạn
    }

    @Data
    @Builder
    public static class ActivityLogDto {
        private Long id;
        private String activityType;
        private String outcome;
        private String content;
        private String createdAt; // Format ISO 8601
    }

    @Data
    @Builder
    public static class WonLeadDto {
        private Long leadId;
        private Long studentId;
        private Integer totalScore;
        private String leadType;
        private String closedAt; // Thời gian chốt
    }
}