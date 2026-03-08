package org.example.goalinproject.finance.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class RevenueByTypeDto {
    private String transactionType; // COACHING_1_1, CLASS, DISC, WORKSHOP
    private BigDecimal totalRevenue;
    private Long totalTransactions;
    public RevenueByTypeDto(String transactionType, Number totalRevenue, Number totalTransactions) {
        this.transactionType = transactionType;
        this.totalRevenue = totalRevenue != null ? new BigDecimal(totalRevenue.toString()) : BigDecimal.ZERO;
        this.totalTransactions = totalTransactions != null ? totalTransactions.longValue() : 0L;
    }
}
