package org.example.goalinproject.analytics.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.analytics.dto.response.ManagerDashboardResponse;
import org.example.goalinproject.analytics.service.AffiliateAnalyticsService;
import org.example.goalinproject.common.annotation.CurrentUser;
import org.example.goalinproject.common.constant.AffiliatePermissions;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.entity.User;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/dashboard/managers")
@RequiredArgsConstructor
public class ManagerDashboardController {

    private final AffiliateAnalyticsService analyticsService;

    // API 5.3: Dashboard Quản lý Team
    @GetMapping("/team")
    @PreAuthorize("hasAuthority('" + AffiliatePermissions.MANAGER_DASHBOARD_VIEW + "')")
    public ApiResponse<ManagerDashboardResponse> getTeamDashboard(@CurrentUser User manager) {
        return ApiResponse.<ManagerDashboardResponse>builder()
                .code(1000)
                .message("Success")
                .result(analyticsService.getManagerDashboardStats(manager.getId()))
                .build();
    }
}
