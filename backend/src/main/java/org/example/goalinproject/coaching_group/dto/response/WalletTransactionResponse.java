package org.example.goalinproject.coaching_group.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class WalletTransactionResponse {
    private Long id;

    @JsonProperty("transactionType")
    private String type; // DEPOSIT, PAYMENT, REFUND, WITHDRAWAL

    private BigDecimal amount;

    @JsonProperty("date")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss") // Format ngày giờ cho rõ ràng
    private LocalDateTime date;

    private String note;
}