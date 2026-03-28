package org.example.goalinproject.commission.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class AdminTransactionResponse {
    private Long id;

    @JsonProperty("order_id")
    private Long orderId;

    @JsonProperty("beneficiary_user_id")
    private Long beneficiaryUserId;

    @JsonProperty("level_from")
    private Integer levelFrom;

    @JsonProperty("gross_amount")
    private BigDecimal grossAmount;

    @JsonProperty("tax_deducted_amount")
    private BigDecimal taxDeductedAmount;

    @JsonProperty("net_amount")
    private BigDecimal netAmount;

    private String status;

    @JsonProperty("created_at")
    private LocalDateTime createdAt;
}
