package org.example.goalinproject.customer_relationship_management.dto.response;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class SalesDashboardResponse {
    private KpiSummary kpi;
    private List<LeadHint> upcomingLeads; // Khách sắp chốt/có lịch
    private List<LeadHint> staleLeads;    // Khách bị ngâm lâu

    @Data @Builder
    public static class KpiSummary {
        private Long kpiId;              // 🌟 THÊM ID ĐỂ DUYỆT
        private String status;           // 🌟 THÊM TRẠNG THÁI
        private BigDecimal targetRevenue;
        private BigDecimal actualRevenue;
        private Integer targetLeads;
        private Integer actualLeads;
        private BigDecimal proposedTargetRevenue; // 🌟 THÊM ĐỂ HIỂN THỊ
        private Integer proposedTargetLeads;      // 🌟 THÊM ĐỂ HIỂN THỊ
        private String reviseReason;
    }

    @Data @Builder
    public static class LeadHint {
        private Long leadId;
        private String studentName;
        private String phone;
        private BigDecimal expectedRevenue;
        private LocalDateTime expectedClosingDate;
        private LocalDateTime lastInteractionAt;
        private Long daysStale; // Số ngày bị bỏ quên
    }
}
