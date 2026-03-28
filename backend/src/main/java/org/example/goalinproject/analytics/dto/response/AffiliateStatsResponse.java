package org.example.goalinproject.analytics.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;

@Data
@Builder
public class AffiliateStatsResponse {
    @JsonProperty("total_leads")
    private Long totalLeads;

    @JsonProperty("conversion_rate")
    private BigDecimal conversionRate;

    @JsonProperty("pending_commission")
    private BigDecimal pendingCommission;
}
