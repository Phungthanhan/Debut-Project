package org.example.goalinproject.finance.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class TransactionStatusStatDto {
    private String status; // PENDING, PAID, REFUNDED, FAILED
    private Long count;
    private BigDecimal amount;
    public TransactionStatusStatDto(String status, Number count, Number amount) {
        this.status = status;
        this.count = count != null ? count.longValue() : 0L;
        this.amount = amount != null ? new BigDecimal(amount.toString()) : BigDecimal.ZERO;
    }
}