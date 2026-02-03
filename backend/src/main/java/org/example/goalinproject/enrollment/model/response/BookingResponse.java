package org.example.goalinproject.enrollment.model.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;

@Builder
@Data
public class BookingResponse {
    @JsonProperty("transaction_id")
    private Long transactionId;

    @JsonProperty("final_amount")
    private BigDecimal finalAmount;

    @JsonProperty("payment_url")
    private String paymentUrl;
}