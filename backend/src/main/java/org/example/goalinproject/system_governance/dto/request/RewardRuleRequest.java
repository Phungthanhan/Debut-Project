package org.example.goalinproject.system_governance.dto.request;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class RewardRuleRequest {
    private BigDecimal rewardValue;
    private String conditionJson;
    private Boolean isActive;
}