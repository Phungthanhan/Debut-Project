package org.example.goalinproject.crm.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TeamDailySummaryResponse {
    private Long staffId;
    private String staffName;
    private DailyPerformanceResponse.OverviewMetrics overview;
}