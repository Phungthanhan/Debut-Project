package org.example.goalinproject.disc.admin.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.util.Map;

@Data
public class CreateDiscScoringRuleRequest {

    @NotBlank(message = "Tên quy tắc chấm điểm không được để trống")
    private String name;

    private String type; // Frontend gửi "28_POINTS"

    // [MỚI] Thêm trường Description (Tùy chọn)
    private String description;

    @NotNull(message = "Cấu hình rule không được để trống")
    // Sử dụng Map để hứng JSONB linh hoạt (chartData, type...)
    private Map<String, Object> ruleConfig;

    private Boolean isActive;
}
