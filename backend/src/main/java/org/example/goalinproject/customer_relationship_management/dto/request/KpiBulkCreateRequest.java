package org.example.goalinproject.customer_relationship_management.dto.request;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
public class KpiBulkCreateRequest {
    private String periodType;
    private String targetPeriod;
    private List<KpiItem> items;

    @Data
    public static class KpiItem {
        private Long salesId;
        private Integer targetLeads;
        private BigDecimal targetRevenue;
        private LocalDate deadline;
    }
}
