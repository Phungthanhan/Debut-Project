package org.example.goalinproject.customer_relationship_management.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.customer_relationship_management.dto.response.AnalyticsResponseDto.*;
import org.example.goalinproject.customer_relationship_management.dto.response.PipelineComparisonResponse;
import org.example.goalinproject.customer_relationship_management.service.CrmAnalyticsService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/crm/stats") // Hoặc /api/crm/manager/reports
@RequiredArgsConstructor
public class CrmAnalyticsController {

    private final CrmAnalyticsService analyticsService;

    @GetMapping("/overview")
    public ApiResponse<OverviewReport> getOverview(@RequestParam String monthYear) {
        return ApiResponse.success(analyticsService.getOverviewReport(monthYear));
    }

    @GetMapping("/staff/{id}/detail")
    public ApiResponse<StaffDetailReport> getStaffDetail(@PathVariable Long id, @RequestParam String monthYear) {
        return ApiResponse.success(analyticsService.getStaffDetailReport(id, monthYear));
    }

    @GetMapping("/staff/{id}/activities")
    public ApiResponse<List<ActivityLogResponse>> getStaffActivities(@PathVariable Long id, @RequestParam String date) {
        return ApiResponse.success(analyticsService.getStaffActivities(id, date));
    }

    @GetMapping("/conversion-rate")
    public ApiResponse<List<ConversionRateReport>> getConversionRate(@RequestParam String monthYear) {
        return ApiResponse.success(analyticsService.getConversionRateReport(monthYear));
    }

    @GetMapping("/roi")
    public ApiResponse<List<RoiReport>> getRoiReport(@RequestParam String monthYear) {
        return ApiResponse.success(analyticsService.getRoiReport(monthYear));
    }

    @GetMapping("/leaderboard")
    public ApiResponse<List<LeaderboardRecord>> getLeaderboard(@RequestParam String monthYear) {
        return ApiResponse.success(analyticsService.getLeaderboard(monthYear));
    }

    // Thêm API này vào trong CrmAnalyticsController.java

    @GetMapping("/pipeline-comparison")
    public ApiResponse<List<PipelineComparisonResponse>> getPipelineComparison(@RequestParam String monthYear) {
        return ApiResponse.success(analyticsService.getPipelineComparison(monthYear));
    }

    @GetMapping("/daily")
    public ApiResponse<List<DailyStatResponse>> getDailyStats(@RequestParam String monthYear) {
        return ApiResponse.success(analyticsService.getDailyStats(monthYear));
    }
}