package org.example.goalinproject.customer_relationship_management.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.customer_relationship_management.dto.response.SalesDashboardResponse;
import org.example.goalinproject.customer_relationship_management.service.CrmSalesDashboardService;
import org.example.goalinproject.entity.CrmLead;
import org.example.goalinproject.entity.CrmSalesKpi;
import org.example.goalinproject.repository.CrmLeadRepository;
import org.example.goalinproject.repository.CrmSalesKpiRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CrmSalesDashboardServiceImpl implements CrmSalesDashboardService {

    private final CrmLeadRepository crmLeadRepository;
    private final CrmSalesKpiRepository kpiRepository; // 🌟 ĐÃ MỞ KHÓA

    @Override
    @Transactional(readOnly = true)
    public SalesDashboardResponse getDashboardData(Long saleId) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime next7Days = now.plusDays(7);
        LocalDateTime staleThreshold = now.minusDays(3); // Quá 3 ngày không đụng tới là tính Stale

        // 1. Lấy khách hàng sắp chốt & Khách hàng bị ngâm
        List<CrmLead> upcoming = crmLeadRepository.findUpcomingLeads(saleId, now, next7Days);
        List<SalesDashboardResponse.LeadHint> upcomingHints = upcoming.stream().map(this::mapToHint).collect(Collectors.toList());

        List<CrmLead> stale = crmLeadRepository.findStaleLeads(saleId, staleThreshold);
        List<SalesDashboardResponse.LeadHint> staleHints = stale.stream().map(this::mapToHint).collect(Collectors.toList());

        String currentMonthYear = LocalDate.now().format(DateTimeFormatter.ofPattern("MM-yyyy"));

        // 🌟 TÌM KPI MỚI NHẤT DÙ ĐÃ CHỐT HAY ĐANG CHỜ DUYỆT
        CrmSalesKpi kpiEntity = kpiRepository.findTopBySalesIdAndPeriodTypeAndTargetPeriodAndStatusInOrderByCreatedAtDesc(
                saleId, "MONTH", currentMonthYear, List.of("LOCKED", "PENDING_APPROVAL")).orElse(null);

        Integer targetLeads = (kpiEntity != null && kpiEntity.getTargetLeads() != null) ? kpiEntity.getTargetLeads() : 0;
        BigDecimal targetRev = (kpiEntity != null && kpiEntity.getTargetRevenue() != null) ? kpiEntity.getTargetRevenue() : BigDecimal.ZERO;

        // Lấy Thực tế Sale làm được
        List<Object[]> actualStats = crmLeadRepository.getActualKpiForSale(saleId, currentMonthYear);
        Integer actualLeads = 0;
        BigDecimal actualRev = BigDecimal.ZERO;

        if (actualStats != null && !actualStats.isEmpty() && actualStats.get(0)[0] != null) {
            Object[] row = actualStats.get(0);
            actualLeads = ((Number) row[0]).intValue();
            actualRev = row[1] != null ? (BigDecimal) row[1] : BigDecimal.ZERO;
        }

        // 🌟 BƠM THÊM DATA PENDING VÀO RESPONSE
        SalesDashboardResponse.KpiSummary kpiSummary = SalesDashboardResponse.KpiSummary.builder()
                .kpiId(kpiEntity != null ? kpiEntity.getId() : null)
                .status(kpiEntity != null ? kpiEntity.getStatus() : "NONE")
                .targetRevenue(targetRev)
                .actualRevenue(actualRev)
                .targetLeads(targetLeads)
                .actualLeads(actualLeads)
                .proposedTargetLeads(kpiEntity != null ? kpiEntity.getProposedTargetLeads() : null)
                .proposedTargetRevenue(kpiEntity != null ? kpiEntity.getProposedTargetRevenue() : null)
                .reviseReason(kpiEntity != null ? kpiEntity.getReviseReason() : null)
                .build();

        return SalesDashboardResponse.builder()
                .kpi(kpiSummary)
                .upcomingLeads(upcomingHints)
                .staleLeads(staleHints)
                .build();
    }

    private SalesDashboardResponse.LeadHint mapToHint(CrmLead lead) {
        long daysStale = 0;
        if (lead.getLastInteractionAt() != null) {
            daysStale = ChronoUnit.DAYS.between(lead.getLastInteractionAt(), LocalDateTime.now());
        } else {
            daysStale = ChronoUnit.DAYS.between(lead.getCreatedAt(), LocalDateTime.now());
        }

        String name = lead.getStudentId() != null ? "Khách #" + lead.getStudentId() : "Chưa rõ tên";
        if (lead.getCustomData() != null && lead.getCustomData().containsKey("rawName")) {
            name = lead.getCustomData().get("rawName").toString();
        }

        return SalesDashboardResponse.LeadHint.builder()
                .leadId(lead.getId())
                .studentName(name)
                .phone(lead.getCustomData() != null && lead.getCustomData().containsKey("rawPhone") ? lead.getCustomData().get("rawPhone").toString() : "N/A")
                .expectedRevenue(lead.getExpectedRevenue())
                .expectedClosingDate(lead.getExpectedClosingDate())
                .lastInteractionAt(lead.getLastInteractionAt() != null ? lead.getLastInteractionAt() : lead.getCreatedAt())
                .daysStale(daysStale)
                .build();
    }
}