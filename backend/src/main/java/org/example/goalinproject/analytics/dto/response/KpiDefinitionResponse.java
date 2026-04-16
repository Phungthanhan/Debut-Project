package org.example.goalinproject.analytics.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;

@Data
@Builder
public class KpiDefinitionResponse {
    private Long id;

    private String metric;

    @JsonProperty("target_value")
    private BigDecimal targetValue;

    private String period;
}
