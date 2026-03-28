package org.example.goalinproject.commission.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;

@Data
@Builder
public class CommissionHistoryResponse {
    @JsonProperty("order_id")
    private Long orderId;

    @JsonProperty("level_from")
    private Integer levelFrom;

    @JsonProperty("net_amount")
    private BigDecimal netAmount;

    private String status;
}
