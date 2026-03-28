package org.example.goalinproject.customer_relationship_management.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.customer_relationship_management.dto.response.PipelineComparisonResponse;
import org.example.goalinproject.entity.CrmSalesKpi;
import org.example.goalinproject.repository.CrmLeadRepository;
import org.example.goalinproject.repository.CrmSalesKpiRepository;
import org.example.goalinproject.customer_relationship_management.dto.response.AnalyticsResponseDto.*;
import org.example.goalinproject.customer_relationship_management.service.CrmAnalyticsService;
import org.example.goalinproject.repository.CrmStageRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CrmAnalyticsServiceImpl implements CrmAnalyticsService {

    private final CrmLeadRepository crmLeadRepository;
    private final CrmSalesKpiRepository kpiRepository;
    private final CrmStageRepository crmStageRepository;

    // Giả sử hệ thống đang mặc định lấy báo cáo cho Pipeline có ID = 1 (Ví dụ: Luồng Sale Nội Bộ)
    // Nếu màn hình Dashboard của bạn có bộ lọc cho phép chọn PipelineId thì bạn truyền nó từ Controller xuống.
    // Ở đây tôi lấy tạm ID = 1 hoặc lấy ID của Pipeline đầu tiên trong DB để query.
    private Long getDefaultPipelineId() {
        // Trong hệ thống thật, nếu Frontend truyền `pipelineId` xuống thì dùng.
        // Tạm thời trả về 1L (ID của Luồng Bán Lẻ B2C) hoặc có thể sửa logic sau.
        return 1L;
    }

    @Override
    @Transactional(readOnly = true)
    public OverviewReport getOverviewReport(String monthYear) {
        Long pipelineId = getDefaultPipelineId();
        // 🌟 Lấy động ID của cột WON
        Long wonStageId = crmStageRepository.findWonStageIdByPipeline(pipelineId).orElse(0L);

        List<Object[]> results = crmLeadRepository.getOverviewReport(monthYear, wonStageId);
        if (results.isEmpty() || results.get(0) == null) {
            return OverviewReport.builder().build();
        }

        Object[] row = results.get(0);
        return OverviewReport.builder()
                .totalLeads(row[0] != null ? ((Number) row[0]).longValue() : 0L)
                .totalWonLeads(row[1] != null ? ((Number) row[1]).longValue() : 0L)
                .totalExpectedRevenue(row[2] != null ? new BigDecimal(row[2].toString()) : BigDecimal.ZERO)
                .totalActualRevenue(row[3] != null ? new BigDecimal(row[3].toString()) : BigDecimal.ZERO)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public StaffDetailReport getStaffDetailReport(Long staffId, String monthYear) {
        Long pipelineId = getDefaultPipelineId();
        Long wonStageId = crmStageRepository.findWonStageIdByPipeline(pipelineId).orElse(0L);

        CrmSalesKpi kpi = kpiRepository.findBySalesIdAndPeriodTypeAndTargetPeriod(staffId, "MONTH", monthYear)
                .orElse(new CrmSalesKpi());
        List<Object[]> actuals = crmLeadRepository.getStaffActualPerformance(staffId, monthYear, wonStageId);
        Integer actualLeads = 0;
        BigDecimal actualRev = BigDecimal.ZERO;

        if (!actuals.isEmpty() && actuals.get(0) != null) {
            Object[] row = actuals.get(0);
            actualLeads = row[0] != null ? ((Number) row[0]).intValue() : 0;
            actualRev = row[1] != null ? new BigDecimal(row[1].toString()) : BigDecimal.ZERO;
        }

        return StaffDetailReport.builder()
                .staffId(staffId)
                .targetMonth(monthYear)
                .targetLeads(kpi.getTargetLeads() != null ? kpi.getTargetLeads() : 0)
                .targetRevenue(kpi.getTargetRevenue() != null ? kpi.getTargetRevenue() : BigDecimal.ZERO)
                .actualLeads(actualLeads)
                .actualRevenue(actualRev)
                .avgResponseTimeHours(1.5)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<LeaderboardRecord> getLeaderboard(String monthYear) {
        Long pipelineId = getDefaultPipelineId();
        Long wonStageId = crmStageRepository.findWonStageIdByPipeline(pipelineId).orElse(0L);

        List<Object[]> results = crmLeadRepository.getLeaderboard(monthYear, wonStageId);
        List<LeaderboardRecord> leaderboard = new ArrayList<>();

        int rank = 1;
        for (Object[] row : results) {
            leaderboard.add(LeaderboardRecord.builder()
                    .staffId(row[0] != null ? ((Number) row[0]).longValue() : null)
                    .staffName("Sale " + row[0]) // Sau này sẽ gọi JOIN để lấy tên
                    .totalWonLeads(row[1] != null ? ((Number) row[1]).longValue() : 0L)
                    .totalRevenue(row[2] != null ? new BigDecimal(row[2].toString()) : BigDecimal.ZERO)
                    .rank(rank++)
                    .build());
        }
        return leaderboard;
    }

    @Override
    public List<ActivityLogResponse> getStaffActivities(Long staffId, String date) {
        return new ArrayList<>();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PipelineComparisonResponse> getPipelineComparison(String monthYear) {
        List<Object[]> results = crmLeadRepository.getPipelineComparison(monthYear);

        return results.stream().map(row -> new PipelineComparisonResponse(
                (String) row[0],
                row[1] != null ? ((Number) row[1]).longValue() : 0L,
                row[2] != null ? new BigDecimal(row[2].toString()) : BigDecimal.ZERO
        )).toList();
    }

    // Thêm hàm này vào trong Class
    @Override
    @Transactional(readOnly = true)
    public List<DailyStatResponse> getDailyStats(String monthYear) {
        // Tách chuỗi "MM-YYYY" để lấy ngày đầu tháng và cuối tháng
        YearMonth ym = YearMonth.parse(monthYear, DateTimeFormatter.ofPattern("MM-yyyy"));
        LocalDate startDate = ym.atDay(1);
        LocalDate endDate = ym.atEndOfMonth();

        List<Object[]> results = crmLeadRepository.getDailyStats(startDate, endDate);

        return results.stream().map(row -> new DailyStatResponse(
                (String) row[0],
                row[1] != null ? ((Number) row[1]).longValue() : 0L,
                row[2] != null ? new BigDecimal(row[2].toString()) : BigDecimal.ZERO
        )).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ConversionRateReport> getConversionRateReport(String monthYear) {
        Long pipelineId = getDefaultPipelineId(); // Sẽ lấy Phễu số 1 (Luồng Bán Lẻ) để tránh bị lặp các bước
        List<Object[]> results = crmLeadRepository.getFunnelConversionRate(pipelineId, monthYear);
        List<ConversionRateReport> funnel = new ArrayList<>();

        long totalLeads = results.stream().mapToLong(row -> row[2] != null ? ((Number) row[2]).longValue() : 0L).sum();

        for (Object[] row : results) {
            long count = row[2] != null ? ((Number) row[2]).longValue() : 0L;
            double percentage = totalLeads == 0 ? 0.0 : (double) count / totalLeads * 100;

            funnel.add(ConversionRateReport.builder()
                    .stageId(row[0] != null ? ((Number) row[0]).longValue() : null)
                    .stageName(row[1] != null ? (String) row[1] : "")
                    .leadCount(count)
                    .conversionPercentage(Math.round(percentage * 10.0) / 10.0)
                    .build());
        }
        return funnel;
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoiReport> getRoiReport(String monthYear) {
        Long pipelineId = getDefaultPipelineId();
        Long wonStageId = crmStageRepository.findWonStageIdByPipeline(pipelineId).orElse(0L);

        List<Object[]> results = crmLeadRepository.getMarketingRoi(monthYear, wonStageId);
        List<RoiReport> roiReports = new ArrayList<>();

        for (Object[] row : results) {
            BigDecimal budget = row[1] != null ? new BigDecimal(row[1].toString()) : BigDecimal.ZERO;
            BigDecimal revenue = row[2] != null ? new BigDecimal(row[2].toString()) : BigDecimal.ZERO;

            // Tính % ROI
            double roiPercent = 0.0;
            if (budget.compareTo(BigDecimal.ZERO) > 0) {
                roiPercent = revenue.subtract(budget).divide(budget, 4, java.math.RoundingMode.HALF_UP).doubleValue() * 100;
            } else if (revenue.compareTo(BigDecimal.ZERO) > 0) {
                roiPercent = 100.0;
            }

            roiReports.add(RoiReport.builder()
                    .channelName(row[0] != null ? (String) row[0] : "Unknown")
                    .budgetSpent(budget)
                    .revenueGenerated(revenue)
                    .roiPercentage(Math.round(roiPercent * 10.0) / 10.0)
                    .build());
        }
        return roiReports;
    }
}