package org.example.goalinproject.finance.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.finance.repository.FinanceRepository;
import org.example.goalinproject.finance.service.FinanceService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.PrintWriter;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class FinanceServiceImpl implements FinanceService {

    private final FinanceRepository financeRepo;

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getDashboardStats(LocalDateTime start, LocalDateTime end, String groupBy) {
        validateDateRange(start, end);

        String timeFormat = switch (groupBy.toLowerCase()) {
            case "year" -> "YYYY";
            case "day" -> "YYYY-MM-DD";
            default -> "YYYY-MM";
        };

        var revenueByTime = financeRepo.getRevenueByTime(start, end, timeFormat);
        var revenueByType = financeRepo.getRevenueByType(start, end);
        var statusStats = financeRepo.getTransactionStatusStats(start, end);

        BigDecimal totalRevenue = BigDecimal.ZERO;
        BigDecimal totalRefunded = BigDecimal.ZERO;

        for (var stat : statusStats) {
            if ("PAID".equals(stat.getStatus())) totalRevenue = stat.getAmount();
            if ("REFUNDED".equals(stat.getStatus())) totalRefunded = stat.getAmount();
        }

        double refundRate = 0.0;
        BigDecimal totalGross = totalRevenue.add(totalRefunded);
        if (totalGross.compareTo(BigDecimal.ZERO) > 0) {
            refundRate = totalRefunded.divide(totalGross, 4, RoundingMode.HALF_UP).doubleValue() * 100;
        }

        Map<String, Object> dashboard = new HashMap<>();
        dashboard.put("revenueByTime", revenueByTime);
        dashboard.put("revenueByType", revenueByType);
        dashboard.put("statusDistribution", statusStats);
        dashboard.put("totalRevenue", totalRevenue);
        dashboard.put("totalRefunded", totalRefunded);
        dashboard.put("refundRate", refundRate);

        return dashboard;
    }

    @Override
    @Transactional(readOnly = true)
    public void exportToCsv(PrintWriter writer, LocalDateTime start, LocalDateTime end) {
        validateDateRange(start, end);
        writer.println("Mã GD,Người dùng,Loại dịch vụ,Trạng thái,Số tiền,Thời gian");

        financeRepo.findAll().stream()
                .filter(t -> t.getCreatedAt().isAfter(start) && t.getCreatedAt().isBefore(end))
                .forEach(t -> {
                    String amount = t.getAmount() != null ? t.getAmount().toString() : "0";
                    String type = t.getTransactionType() != null ? t.getTransactionType().name() : "";
                    String status = t.getStatus() != null ? t.getStatus().name() : "";
                    writer.printf("\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\"\n",
                            t.getTxnRef(), t.getUserId(), type, status, amount, t.getCreatedAt());
                });
    }

    private void validateDateRange(LocalDateTime start, LocalDateTime end) {
        if (start.isAfter(end)) throw new IllegalArgumentException("Ngày bắt đầu không được lớn hơn ngày kết thúc.");
        if (ChronoUnit.DAYS.between(start, end) > 366) throw new IllegalArgumentException("Khoảng thời gian tối đa là 1 năm.");
    }
}