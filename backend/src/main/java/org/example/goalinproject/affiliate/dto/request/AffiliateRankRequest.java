package org.example.goalinproject.affiliate.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.util.Map;

@Data
public class AffiliateRankRequest {
    // Nếu có truyền id -> Sửa (Update). Nếu null -> Thêm mới (Create)
    private Long id;

    @NotBlank(message = "Tên cấp bậc không được để trống")
    private String name;

    @JsonProperty("kpi_conditions")
    private Map<String, Object> kpiConditions;
}
