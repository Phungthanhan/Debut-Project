package org.example.goalinproject.coachinggroup.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class PaymentInfo {
    @JsonProperty("status")
    private String status; // DEPOSIT_ONLY, FULL_PAID

    @JsonProperty("paidAmount")
    private BigDecimal paidAmount;

    @JsonProperty("remainingAmount")
    private BigDecimal remainingAmount;
}
