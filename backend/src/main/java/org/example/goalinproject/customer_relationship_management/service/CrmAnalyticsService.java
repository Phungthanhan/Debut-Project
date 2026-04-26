package org.example.goalinproject.customer_relationship_management.service;

import org.example.goalinproject.customer_relationship_management.dto.response.AnalyticsResponseDto.*;
import org.example.goalinproject.customer_relationship_management.dto.response.PipelineComparisonResponse;

import java.util.List;

public interface CrmAnalyticsService {
    List<ActivityLogResponse> getStaffActivities(Long staffId, String date);
    List<PipelineComparisonResponse> getPipelineComparison(String monthYear);
    OverviewReport getOverviewReport(String monthYear, Long pipelineId);
    StaffDetailReport getStaffDetailReport(Long staffId, String monthYear, Long pipelineId);
    List<RoiReport> getRoiReport(String monthYear, Long pipelineId);
    List<ConversionRateReport> getConversionRateReport(String monthYear, Long pipelineId);
    List<DailyStatResponse> getDailyStats(String monthYear, Long pipelineId);
    List<LeaderboardRecord> getLeaderboard(String monthYear, Long pipelineId);
}