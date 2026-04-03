package org.example.goalinproject.customer_relationship_management.dto.response;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
public class KpiResponse {
    private Long id;
    private Long salesId;

    private String periodType; // "MONTH", "QUARTER", "YEAR"
    private String targetPeriod; // "03-2026", "Q1-2026", "2026"

    private Integer targetLeads;
    private BigDecimal targetRevenue;
    private LocalDate deadline; // 🌟 Trả về Hạn chót cho Frontend
    private String status;

    // Thêm vào KpiResponse.java
    private Integer proposedTargetLeads;
    private BigDecimal proposedTargetRevenue;
    private LocalDate proposedDeadline;
    private String reviseReason;
}