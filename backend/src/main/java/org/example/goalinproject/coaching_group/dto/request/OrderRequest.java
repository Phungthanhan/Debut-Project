package org.example.goalinproject.coaching_group.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class OrderRequest {
    @JsonProperty("package_id")
    private Long packageId;

    @JsonProperty("payment_method")
    private String paymentMethod; // VD: "VNPAY"
}