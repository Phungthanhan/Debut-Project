package org.example.goalinproject.coaching_group.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class PayFinalRequest {
    @JsonProperty("use_credit")
    private Boolean useCredit;

    @JsonProperty("credit_amount")
    private BigDecimal creditAmount; // Map với JSON nhưng ta sẽ lấy 0.7 Credit theo chuẩn logic

    @JsonProperty("payment_method")
    private String paymentMethod;
}
