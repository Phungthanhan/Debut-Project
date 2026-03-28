package org.example.goalinproject.customer_relationship_management.dto.response;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class LeadListResponse {
    private Long id;
    private Long studentId;
    private Long stageId;
    private BigDecimal expectedRevenue;
    private Long assignedTo;
    private String utmSource;
    private LocalDateTime createdAt;
    // Thêm vào LeadListResponse.java
    private String studentName;
    private String phone;
}
