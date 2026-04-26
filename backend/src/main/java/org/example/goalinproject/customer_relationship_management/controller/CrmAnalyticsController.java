package org.example.goalinproject.customer_relationship_management.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.constant.CrmPermissions;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.customer_relationship_management.dto.response.AnalyticsResponseDto.*;
import org.example.goalinproject.customer_relationship_management.dto.response.PipelineComparisonResponse;
import org.example.goalinproject.customer_relationship_management.service.CrmAnalyticsService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/crm/stats")
@RequiredArgsConstructor
public class CrmAnalyticsController {

    private final CrmAnalyticsService analyticsService;

    @GetMapping("/overview")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_REPORT_VIEW + "')")
    public ApiResponse<OverviewReport> getOverview(
            @RequestParam String monthYear,
            @RequestParam(required = false) Long pipelineId) { // 🌟 FIX
        return ApiResponse.success(analyticsService.getOverviewReport(monthYear, pipelineId));
    }

    @GetMapping("/staff/{id}/detail")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_REPORT_VIEW + "')")
    public ApiResponse<StaffDetailReport> getStaffDetail(
            @PathVariable Long id,
            @RequestParam String monthYear,
            @RequestParam(required = false) Long pipelineId) { // 🌟 FIX
        return ApiResponse.success(analyticsService.getStaffDetailReport(id, monthYear, pipelineId));
    }

    @GetMapping("/staff/{id}/activities")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_REPORT_VIEW + "')")
    public ApiResponse<List<ActivityLogResponse>> getStaffActivities(@PathVariable Long id, @RequestParam String date) {
        return ApiResponse.success(analyticsService.getStaffActivities(id, date));
    }

    @GetMapping("/conversion-rate")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_REPORT_VIEW + "')")
    public ApiResponse<List<ConversionRateReport>> getConversionRate(
            @RequestParam String monthYear,
            @RequestParam(required = false) Long pipelineId) { // 🌟 FIX
        return ApiResponse.success(analyticsService.getConversionRateReport(monthYear, pipelineId));
    }

    @GetMapping("/roi")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_REPORT_VIEW + "')")
    public ApiResponse<List<RoiReport>> getRoiReport(
            @RequestParam String monthYear,
            @RequestParam(required = false) Long pipelineId) { // 🌟 FIX
        return ApiResponse.success(analyticsService.getRoiReport(monthYear, pipelineId));
    }

    @GetMapping("/leaderboard")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_REPORT_VIEW + "')")
    public ApiResponse<List<LeaderboardRecord>> getLeaderboard(
            @RequestParam String monthYear,
            @RequestParam(required = false) Long pipelineId) { // 🌟 FIX
        return ApiResponse.success(analyticsService.getLeaderboard(monthYear, pipelineId));
    }

    @GetMapping("/pipeline-comparison")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_REPORT_VIEW + "')")
    public ApiResponse<List<PipelineComparisonResponse>> getPipelineComparison(@RequestParam String monthYear) {
        return ApiResponse.success(analyticsService.getPipelineComparison(monthYear)); // Không cần pipelineId vì API này so sánh tất cả
    }

    @GetMapping("/daily")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_REPORT_VIEW + "')")
    public ApiResponse<List<DailyStatResponse>> getDailyStats(
            @RequestParam String monthYear,
            @RequestParam(required = false) Long pipelineId) { // 🌟 FIX
        return ApiResponse.success(analyticsService.getDailyStats(monthYear, pipelineId));
    }
}