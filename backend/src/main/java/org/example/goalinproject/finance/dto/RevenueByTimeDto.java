package org.example.goalinproject.finance.dto;
import lombok.AllArgsConstructor;
import lombok.Data;
import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class RevenueByTimeDto {
    private String timePeriod; // VD: "2026-01", "2026-Q1", "2026"
    private BigDecimal totalRevenue;
    public RevenueByTimeDto(String timePeriod, Number totalRevenue) {
        this.timePeriod = timePeriod;
        this.totalRevenue = totalRevenue != null ? new BigDecimal(totalRevenue.toString()) : BigDecimal.ZERO;
    }
}