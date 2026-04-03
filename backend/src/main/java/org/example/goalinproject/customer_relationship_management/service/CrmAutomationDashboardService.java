package org.example.goalinproject.customer_relationship_management.service;

import org.example.goalinproject.entity.CrmMarketingInteraction;
import java.util.List;
import java.util.Map;

public interface CrmAutomationDashboardService {

    /**
     * Lấy các chỉ số tổng quan cho toàn bộ hệ thống Automation
     */
    Map<String, Object> getGlobalMetrics();

    /**
     * Lấy danh sách 50 hoạt động (logs) mới nhất
     */
    List<CrmMarketingInteraction> getRecentActivities();
}