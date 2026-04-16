package org.example.goalinproject.coaching_group.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class CancelClassResponse {
    @JsonProperty("refundedAmount")
    private BigDecimal refundedAmount;

    @JsonProperty("refundTo")
    private String refundTo; // Luôn là "INTERNAL_CREDIT" theo thiết kế
}
