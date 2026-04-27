package org.example.goalinproject.customer_relationship_management.dto.response;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class AnalyticsResponseDto {

    @Data
    @Builder
    public static class OverviewReport {
        private Long totalLeads;
        private Long totalWonLeads;
        private BigDecimal totalExpectedRevenue;
        private BigDecimal totalActualRevenue; // Tiền chốt thực tế
    }

    @Data
    @Builder
    public static class StaffDetailReport {
        private Long staffId;
        private String targetMonth;
        private Integer targetLeads;
        private Integer actualLeads;
        private BigDecimal targetRevenue;
        private BigDecimal actualRevenue;
        private Double avgResponseTimeHours; // Thời gian phản hồi trung bình
    }

    @Data
    @Builder
    public static class ActivityLogResponse {
        private Long activityId;
        private String actionType; // CALL, NOTE, STAGE_CHANGE
        private String description;
        private LocalDateTime createdAt;
        private String leadName;
    }

    @Data
    @Builder
    public static class ConversionRateReport {
        private Long stageId;
        private String stageName;
        private Long leadCount;
        private Double conversionPercentage; // Tỉ lệ % so với tổng Lead
    }

    @Data
    @Builder
    public static class RoiReport {
        private String channelName; // utm_source
        private BigDecimal budgetSpent;
        private BigDecimal revenueGenerated;
        private Double roiPercentage; // (Doanh thu - Chi phí) / Chi phí * 100
    }

    @Data
    @Builder
    public static class LeaderboardRecord {
        private Long staffId;
        private String staffName;
        private Long totalWonLeads;
        private BigDecimal totalRevenue;
        private Integer rank;
    }

    public record DailyStatResponse(
            String date, // Định dạng DD/MM
            Long leadCount,
            java.math.BigDecimal revenue
    ) {}
}
