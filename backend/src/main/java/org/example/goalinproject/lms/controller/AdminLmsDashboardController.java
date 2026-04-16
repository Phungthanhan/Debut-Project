// backend/src/main/java/org/example/goalinproject/lms/controller/AdminLmsDashboardController.java
package org.example.goalinproject.lms.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.lms.dto.response.AdminLmsDashboardResponse;
import org.example.goalinproject.lms.service.AdminLmsDashboardService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/lms/dashboard")
@RequiredArgsConstructor
public class AdminLmsDashboardController {

    private final AdminLmsDashboardService dashboardService;

    @GetMapping("/overview")
    @PreAuthorize("hasAuthority('LMS_DASHBOARD_VIEW')") // Bảo mật
    public ApiResponse<AdminLmsDashboardResponse> getAdminDashboardOverview() {
        return ApiResponse.<AdminLmsDashboardResponse>builder()
                .code(1000)
                .message("Lấy dữ liệu thống kê LMS thành công")
                .result(dashboardService.getAdminOverviewStats())
                .build();
    }
}