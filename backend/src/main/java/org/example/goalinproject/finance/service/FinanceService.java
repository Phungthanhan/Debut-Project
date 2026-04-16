package org.example.goalinproject.finance.service;

import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.util.Map;

public interface FinanceService {
    Map<String, Object> getDashboardStats(LocalDateTime start, LocalDateTime end, String groupBy);
    void exportToCsv(PrintWriter writer, LocalDateTime start, LocalDateTime end);
}