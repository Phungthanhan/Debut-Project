package org.example.goalinproject.customer_relationship_management.dto.response;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class LeadPreviewDto {
    private Long id;
    private String name;
    private String phone;
    private Long stageId;
    private Long assignedTo;
    // 🌟 THÊM MỚI CHO PREVIEW ĐỘNG
    private String utmSource;
    private BigDecimal expectedRevenue;
    private LocalDateTime createdAt;
}
