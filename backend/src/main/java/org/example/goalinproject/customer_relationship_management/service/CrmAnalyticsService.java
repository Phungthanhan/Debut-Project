package org.example.goalinproject.customer_relationship_management.service;

import org.example.goalinproject.customer_relationship_management.dto.response.AnalyticsResponseDto.*;
import org.example.goalinproject.customer_relationship_management.dto.response.PipelineComparisonResponse;

import java.util.List;

public interface CrmAnalyticsService {
    OverviewReport getOverviewReport(String monthYear);
    StaffDetailReport getStaffDetailReport(Long staffId, String monthYear);
    List<ActivityLogResponse> getStaffActivities(Long staffId, String date);
    List<RoiReport> getRoiReport(String monthYear);
    List<LeaderboardRecord> getLeaderboard(String monthYear);
    List<PipelineComparisonResponse> getPipelineComparison(String monthYear);
    List<DailyStatResponse> getDailyStats(String monthYear);
    List<ConversionRateReport> getConversionRateReport(String monthYear);
}