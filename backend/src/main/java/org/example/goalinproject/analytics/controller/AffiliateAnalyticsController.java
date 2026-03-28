package org.example.goalinproject.analytics.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.analytics.dto.response.AffiliateStatsResponse;
import org.example.goalinproject.analytics.service.AffiliateAnalyticsService;
import org.example.goalinproject.common.annotation.CurrentUser;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.entity.User;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/dashboard/affiliates")
@RequiredArgsConstructor
public class AffiliateAnalyticsController {

    private final AffiliateAnalyticsService analyticsService;

    // API 5.2: Báo cáo Thống kê Dashboard CTV
    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<AffiliateStatsResponse> getMyDashboardStats(@CurrentUser User user) {
        return ApiResponse.<AffiliateStatsResponse>builder()
                .code(1000)
                .message("Success")
                .result(analyticsService.getAffiliateDashboardStats(user.getId()))
                .build();
    }
}
