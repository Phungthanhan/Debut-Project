package org.example.goalinproject.customer_relationship_management.service;

import java.util.List;
import java.util.Map;

public interface CrmAutomationDashboardService {
    Map<String, Object> getGlobalMetrics();

    // Đổi kiểu trả về ở đây
    List<Map<String, Object>> getRecentActivities();
}