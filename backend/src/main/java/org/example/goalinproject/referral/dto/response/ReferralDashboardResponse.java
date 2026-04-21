package org.example.goalinproject.referral.dto.response;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
public class ReferralDashboardResponse {
    private String myCode;
    private BigDecimal totalEarned;    // Tổng kiếm được (All time)
    private BigDecimal pendingAmount;  // Đang chờ duyệt
    private Long totalInvited;
    private Long monthlyUsage;
    private List<ReferralLeadResponse> recentLeads;
    private Long pendingCount;
    private Long successCount;
    private Long cancelledCount;
}