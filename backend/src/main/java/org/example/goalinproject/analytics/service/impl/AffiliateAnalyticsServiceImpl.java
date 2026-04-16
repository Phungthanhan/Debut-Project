package org.example.goalinproject.analytics.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.analytics.dto.response.AffiliateStatsResponse;
import org.example.goalinproject.analytics.dto.response.TrackingResolveResponse;
import org.example.goalinproject.analytics.service.AffiliateAnalyticsService;
import org.example.goalinproject.entity.ReferralCode;
import org.example.goalinproject.repository.*;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
@RequiredArgsConstructor
public class AffiliateAnalyticsServiceImpl implements AffiliateAnalyticsService {

    private final ReferralCodeRepository referralCodeRepository;
    private final CrmLeadRepository leadRepository;
    private final CommissionTransactionRepository transactionRepository;
    private final KpiDefinitionRepository kpiDefinitionRepository;
    private final AffiliateProfileRepository profileRepository;

    // =========================================================
    // API 5.1: Phân tích Link giới thiệu
    // =========================================================
    @Override
    public TrackingResolveResponse resolveReferralCode(String code) {
        ReferralCode refCode = referralCodeRepository.findByCode(code)
                .orElseThrow(() -> new RuntimeException("Mã giới thiệu không tồn tại hoặc đã bị vô hiệu hóa"));

        return TrackingResolveResponse.builder()
                .ownerUserId(refCode.getOwnerId())
                .build();
    }

    // =========================================================
    // API 5.2: Lấy số liệu Dashboard cho CTV
    // =========================================================
    @Override
    public AffiliateStatsResponse getAffiliateDashboardStats(Long userId) {
        // 1. Tổng số Leads
        Long totalLeads = leadRepository.countByCreatedBy(userId);
        if (totalLeads == null) totalLeads = 0L;

        // 2. Tổng số khách hàng Đã chốt thành công (Dựa trên số giao dịch F1)
        Long totalConverted = transactionRepository.countDirectTransactionsByUserId(userId);
        if (totalConverted == null) totalConverted = 0L;

        // 3. Tính tỷ lệ chuyển đổi (Conversion Rate) = (Đã chốt / Tổng Leads) * 100
        BigDecimal conversionRate = BigDecimal.ZERO;
        if (totalLeads > 0) {
            conversionRate = BigDecimal.valueOf(totalConverted)
                    .divide(BigDecimal.valueOf(totalLeads), 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100))
                    .setScale(2, RoundingMode.HALF_UP); // Lấy 2 chữ số thập phân (VD: 12.50)
        }

        // 4. Tổng tiền hoa hồng đang chờ duyệt (PENDING)
        BigDecimal pendingCommission = transactionRepository.sumNetAmountByBeneficiaryUserIdAndStatus(userId, "PENDING");

        return AffiliateStatsResponse.builder()
                .totalLeads(totalLeads)
                .conversionRate(conversionRate)
                .pendingCommission(pendingCommission)
                .build();
    }

    // =========================================================
    // API 5.3: Báo cáo Thống kê cho Manager (Toàn Team)
    // =========================================================
    @Override
    public org.example.goalinproject.analytics.dto.response.ManagerDashboardResponse getManagerDashboardStats(Long managerId) {
        // 1. Lấy tổng doanh thu toàn đội
        java.math.BigDecimal totalRevenue = transactionRepository.sumTotalTeamRevenue();

        // 2. Lấy Top 5 cá nhân xuất sắc nhất (Phân trang limit 5)
        org.springframework.data.domain.Pageable top5 = org.springframework.data.domain.PageRequest.of(0, 5);
        java.util.List<CommissionTransactionRepository.TopPerformerProjection> topProjections =
                transactionRepository.findTopPerformers(top5).getContent();

        // 3. Map dữ liệu và truy vấn thêm Tên của CTV
        java.util.List<org.example.goalinproject.analytics.dto.response.TopPerformerDto> topPerformers = topProjections.stream()
                .map(p -> {
                    String fullName = profileRepository.findById(p.getUserId())
                            .map(profile -> profile.getFullName())
                            .orElse("Người dùng #" + p.getUserId());

                    return org.example.goalinproject.analytics.dto.response.TopPerformerDto.builder()
                            .userId(p.getUserId())
                            .fullName(fullName)
                            .revenue(p.getTotalRevenue())
                            .build();
                }).toList();

        return org.example.goalinproject.analytics.dto.response.ManagerDashboardResponse.builder()
                .totalTeamRevenue(totalRevenue)
                .topPerformers(topPerformers)
                .build();
    }

    // =========================================================
    // API 5.4: Lấy danh sách định nghĩa KPI
    // =========================================================
    @Override
    public java.util.List<org.example.goalinproject.analytics.dto.response.KpiDefinitionResponse> getAllKpiDefinitions() {
        return kpiDefinitionRepository.findAll().stream()
                .map(kpi -> org.example.goalinproject.analytics.dto.response.KpiDefinitionResponse.builder()
                        .id(kpi.getId())
                        .metric(kpi.getMetric())
                        .targetValue(kpi.getTargetValue())
                        .period(kpi.getPeriod())
                        .build())
                .toList();
    }
}
