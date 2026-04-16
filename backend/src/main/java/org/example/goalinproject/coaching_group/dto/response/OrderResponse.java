package org.example.goalinproject.coaching_group.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class OrderResponse {
    @JsonProperty("order_id")
    private Long orderId;

    @JsonProperty("payment_url")
    private String paymentUrl;
}
