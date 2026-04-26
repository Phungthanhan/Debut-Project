package org.example.goalinproject.customer_relationship_management.dto.request;

import jakarta.validation.constraints.Min;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class KpiCreateRequest {
    private Long salesId;
    private String periodType; // Thêm dòng này
    private String targetPeriod; // Đổi targetMonth thành cái này
    @Min(value = 0, message = "Chỉ tiêu số Lead không được âm")
    private Integer targetLeads;

    @Min(value = 0, message = "Chỉ tiêu Doanh thu không được âm")
    private BigDecimal targetRevenue;
    private LocalDate deadline; // 🌟 Thêm hạn chót
}
