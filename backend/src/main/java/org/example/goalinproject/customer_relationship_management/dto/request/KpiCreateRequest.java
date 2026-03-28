package org.example.goalinproject.customer_relationship_management.dto.request;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class KpiCreateRequest {
    private Long salesId;
    private String periodType; // Thêm dòng này
    private String targetPeriod; // Đổi targetMonth thành cái này
    private Integer targetLeads;
    private BigDecimal targetRevenue;
    private LocalDate deadline; // 🌟 Thêm hạn chót
}
