package org.example.goalinproject.coaching_group.dto.request;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class UpdateRefundRuleRequest {
    private BigDecimal feePercentage;
    private String description;
}
