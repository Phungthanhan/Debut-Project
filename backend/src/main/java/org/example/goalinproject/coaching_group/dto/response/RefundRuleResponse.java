package org.example.goalinproject.coaching_group.dto.response;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class RefundRuleResponse {
    private Long id;
    private String ruleCode;
    private BigDecimal feePercentage;
    private Boolean isActive;
    private String description;
    private LocalDateTime updatedAt;
}
