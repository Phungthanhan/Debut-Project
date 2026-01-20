package org.example.goalinproject.disc.admin.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.util.Map;

@Data
public class CreateDiscScoringRuleRequest {

    private Integer version;

    @NotNull(message = "Cấu hình rule không được để trống")
    // Sử dụng Map để hứng JSONB linh hoạt (chartData, type...)
    private Map<String, Object> ruleConfig;

    private Boolean isActive;
}
