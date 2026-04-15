// backend/src/main/java/org/example/goalinproject/lms/service/AdminLmsDashboardService.java
package org.example.goalinproject.lms.service;

import org.example.goalinproject.lms.dto.response.AdminLmsDashboardResponse;

public interface AdminLmsDashboardService {
    AdminLmsDashboardResponse getAdminOverviewStats();
}