package org.example.goalinproject.analytics.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.analytics.service.LmsAnalyticsService;
import org.example.goalinproject.common.response.ApiResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/admin/analytics")
@RequiredArgsConstructor
public class LmsAnalyticsController {

    private final LmsAnalyticsService analyticsService;

    // API lấy toàn bộ dữ liệu cho Dashboard màn hình chính
    @GetMapping("/dashboard")
    public ApiResponse<Map<String, Object>> getDashboardOverview() {
        return ApiResponse.success(analyticsService.getDashboardOverview());
    }
}