package org.example.goalinproject.affiliate.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;
import java.util.Map;

@Data
@Builder
public class AffiliateRankResponse {
    private Long id;
    private String name;

    // Ép Spring Boot trả về đúng key "kpi_conditions" theo chuẩn JSON của bạn
    @JsonProperty("kpi_conditions")
    private Map<String, Object> kpiConditions;
}
