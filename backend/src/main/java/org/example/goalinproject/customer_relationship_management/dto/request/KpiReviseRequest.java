package org.example.goalinproject.customer_relationship_management.dto.request;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class KpiReviseRequest {
    private Integer targetLeads;
    private BigDecimal targetRevenue;
    private LocalDate deadline;
    private String reason; // 🌟 BẮT BUỘC PHẢI CÓ LÝ DO
}