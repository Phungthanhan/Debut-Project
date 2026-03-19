package org.example.goalinproject.coaching_group.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;

@Data
@Builder
public class BlueprintResponse {
    private Long id;
    private String name;

    @JsonProperty("default_price")
    private BigDecimal defaultPrice;
}