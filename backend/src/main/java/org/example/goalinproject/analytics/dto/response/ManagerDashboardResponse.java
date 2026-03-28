package org.example.goalinproject.analytics.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
public class ManagerDashboardResponse {
    @JsonProperty("total_team_revenue")
    private BigDecimal totalTeamRevenue;

    @JsonProperty("top_performers")
    private List<TopPerformerDto> topPerformers;
}
