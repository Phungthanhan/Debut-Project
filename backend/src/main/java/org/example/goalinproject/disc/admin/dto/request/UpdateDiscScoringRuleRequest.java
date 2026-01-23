package org.example.goalinproject.disc.admin.dto.request;

import lombok.Data;
import java.util.Map;

@Data
public class UpdateDiscScoringRuleRequest {

    // Map JSON linh động
    private Map<String, Object> ruleConfig;

    private Boolean isActive;

    private Integer version;
}
