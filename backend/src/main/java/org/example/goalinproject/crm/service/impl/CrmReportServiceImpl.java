package org.example.goalinproject.crm.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.crm.dto.response.DailyPerformanceResponse;
import org.example.goalinproject.crm.dto.response.TeamDailySummaryResponse;
import org.example.goalinproject.crm.enums.LeadStage;
import org.example.goalinproject.crm.service.CrmReportService;
import org.example.goalinproject.entity.User;
import org.example.goalinproject.repository.CrmActivityRepository;
import org.example.goalinproject.repository.CrmLeadRepository;
import org.example.goalinproject.repository.CrmReportRepository;
import org.example.goalinproject.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class CrmReportServiceImpl implements CrmReportService {

    private final CrmReportRepository reportRepository;
    private final UserRepository userRepository;
    private final CrmActivityRepository crmActivityRepository;
    private final CrmLeadRepository crmLeadRepository;

    @Override
    public List<Map<String, Object>> getInstructorConversionReport() {
        List<CrmReportRepository.InstructorConversionProjection> stats = reportRepository.getInstructorConversionStats();
        List<Map<String, Object>> result = new ArrayList<>();

        for (CrmReportRepository.InstructorConversionProjection stat : stats) {
            Map<String, Object> map = new HashMap<>();
            map.put("instructor_id", stat.getInstructorId());

            String instructorName = "Hệ thống / Ẩn danh";
            if (stat.getInstructorId() != null) {
                User user = userRepository.findById(stat.getInstructorId()).orElse(null);
                if (user != null) {
                    instructorName = user.getFullName() != null ? user.getFullName() : user.getEmail();
                }
            }
            map.put("instructor_name", instructorName);

            int total = stat.getTotalLeads() != null ? stat.getTotalLeads() : 0;
            int won = stat.getWonLeads() != null ? stat.getWonLeads() : 0;

            map.put("total_leads", total);
            map.put("won_leads", won);

            double rate = total > 0 ? Math.round(((double) won / total * 100) * 100.0) / 100.0 : 0.0;
            map.put("conversion_rate", rate);

            // 🌟 LẤY DOANH THU THỰC TẾ (Bóc tách từ PostgreSQL JSONB)
            map.put("total_revenue", stat.getTotalRevenue() != null ? stat.getTotalRevenue() : 0L);

            result.add(map);
        }
        return result;
    }

    @Override
    public List<Map<String, Object>> getSalePerformanceReport() {
        List<CrmReportRepository.SalePerformanceProjection> stats = reportRepository.getSalePerformanceStats();
        List<Map<String, Object>> result = new ArrayList<>();

        for (CrmReportRepository.SalePerformanceProjection stat : stats) {
            Map<String, Object> map = new HashMap<>();
            map.put("sale_id", stat.getSaleId());

            String saleName = "Chưa phân công";
            if (stat.getSaleId() != null) {
                User user = userRepository.findById(stat.getSaleId()).orElse(null);
                if (user != null) {
                    saleName = user.getFullName() != null ? user.getFullName() : user.getEmail();
                }
            }
            map.put("sale_name", saleName);

            int total = stat.getTotalAssigned() != null ? stat.getTotalAssigned() : 0;
            int won = stat.getWonLeads() != null ? stat.getWonLeads() : 0;

            map.put("total_assigned", total);
            map.put("won_leads", won);

            double rate = total > 0 ? Math.round(((double) won / total * 100) * 100.0) / 100.0 : 0.0;
            map.put("win_rate", rate);

            // 🌟 LẤY DOANH SỐ THỰC TẾ
            map.put("total_revenue", stat.getTotalRevenue() != null ? stat.getTotalRevenue() : 0L);

            result.add(map);
        }
        return result;
    }

    @Override
    public List<Map<String, Object>> getTagRoiReport() {
        List<CrmReportRepository.TagRoiProjection> stats = reportRepository.getTagRoiStats();
        List<Map<String, Object>> result = new ArrayList<>();

        for (CrmReportRepository.TagRoiProjection stat : stats) {
            Map<String, Object> map = new HashMap<>();
            map.put("tag_id", stat.getTagId());
            map.put("tag_name", stat.getTagName());
            map.put("tag_code", stat.getTagCode());

            int total = stat.getTotalLeads() != null ? stat.getTotalLeads() : 0;
            int won = stat.getWonLeads() != null ? stat.getWonLeads() : 0;

            map.put("total_leads", total);
            map.put("won_leads", won);

            // 🌟 LẤY DOANH SỐ THỰC TẾ THEO TAG TỪ POSTGRESQL
            map.put("total_revenue", stat.getTotalRevenue() != null ? stat.getTotalRevenue() : 0L);

            result.add(map);
        }
        return result;
    }

    @Override
    public DailyPerformanceResponse getDailyPerformance(Long userId, LocalDate date) {
        // 1. Setup thời gian
        // Vẫn giữ lại start/end cho 2 hàm lấy List ở dưới, và 'now' cho hàm tính SLA
        java.time.LocalDateTime startOfDay = date.atStartOfDay();
        java.time.LocalDateTime endOfDay = startOfDay.plusDays(1);
        java.time.LocalDateTime now = java.time.LocalDateTime.now(java.time.ZoneId.of("Asia/Ho_Chi_Minh"));

        // 2. Lấy Overview Metrics (🔥 SỬ DỤNG NATIVE QUERY VỚI 'date' VÀ '.name()')
        long newAssigned = crmLeadRepository.countNewLeadsAssigned(userId, date);
        long won = crmLeadRepository.countLeadsByStageAndDate(userId, LeadStage.WON.name(), date);
        long lost = crmLeadRepository.countLeadsByStageAndDate(userId, LeadStage.LOST.name(), date);
        long activities = crmActivityRepository.countActivitiesToday(userId, date);

        // Truyền mảng Enum loại trừ cho hàm SLA (Giữ nguyên vì nó đếm theo giờ hiện tại)
        long slaViolated = crmLeadRepository.countSlaViolatedLeads(userId, Arrays.asList(LeadStage.WON, LeadStage.LOST), now);

        DailyPerformanceResponse.OverviewMetrics overview = DailyPerformanceResponse.OverviewMetrics.builder()
                .newLeadsAssigned(newAssigned)
                .leadsWon(won)
                .leadsLost(lost)
                .totalActivities(activities)
                .slaViolated(slaViolated)
                .build();

        // 3. Lấy Lịch sử tương tác (Timeline) - Vẫn dùng startOfDay, endOfDay
        List<DailyPerformanceResponse.ActivityLogDto> timeline = crmActivityRepository
                .findActivitiesToday(userId, startOfDay, endOfDay)
                .stream()
                .map(a -> DailyPerformanceResponse.ActivityLogDto.builder()
                        .id(a.getId())
                        // Nếu activityType trong DB của bạn là Enum, nhớ thêm .name() nhé.
                        // Ví dụ: .activityType(a.getActivityType().name())
                        .activityType(a.getActivityType())
                        .outcome(a.getOutcome())
                        .content(a.getContent())
                        .createdAt(a.getCreatedAt().toString())
                        .build())
                .collect(java.util.stream.Collectors.toList());

        // 4. Lấy Danh sách Lead chốt thành công - Vẫn dùng startOfDay, endOfDay
        List<DailyPerformanceResponse.WonLeadDto> wonLeads = crmLeadRepository
                .findWonLeadsToday(userId, LeadStage.WON, startOfDay, endOfDay)
                .stream()
                .map(l -> DailyPerformanceResponse.WonLeadDto.builder()
                        .leadId(l.getId())
                        .studentId(l.getStudentId())
                        .totalScore(l.getTotalScore())
                        .leadType(l.getLeadType() != null ? l.getLeadType().name() : null)
                        .closedAt(l.getUpdatedAt().toString())
                        .build())
                .collect(java.util.stream.Collectors.toList());

        // 5. Build Final Response
        return DailyPerformanceResponse.builder()
                .overview(overview)
                .timeline(timeline)
                .wonLeads(wonLeads)
                .build();
    }
    @Override
    public List<TeamDailySummaryResponse> getTeamDailySummary(LocalDate date) {
        // Chỉ giữ lại 'now' cho hàm đếm SLA quá hạn
        java.time.LocalDateTime now = java.time.LocalDateTime.now(java.time.ZoneId.of("Asia/Ho_Chi_Minh"));

        List<User> salesTeam = userRepository.findUsersByPermissionCode("CRM_LEAD_UPDATE");
        List<TeamDailySummaryResponse> result = new ArrayList<>();

        for (User sale : salesTeam) {
            Long userId = sale.getId();

            // 🔥 TRUYỀN TRỰC TIẾP 'date' và ÉP ENUM SANG STRING (.name())
            long newAssigned = crmLeadRepository.countNewLeadsAssigned(userId, date);
            long won = crmLeadRepository.countLeadsByStageAndDate(userId, LeadStage.WON.name(), date);
            long lost = crmLeadRepository.countLeadsByStageAndDate(userId, LeadStage.LOST.name(), date);
            long activities = crmActivityRepository.countActivitiesToday(userId, date);

            // SLA Violated vẫn giữ nguyên logic cũ vì nó quét theo giờ hiện tại
            long slaViolated = crmLeadRepository.countSlaViolatedLeads(userId, Arrays.asList(LeadStage.WON, LeadStage.LOST), now);

            DailyPerformanceResponse.OverviewMetrics overview = DailyPerformanceResponse.OverviewMetrics.builder()
                    .newLeadsAssigned(newAssigned)
                    .leadsWon(won)
                    .leadsLost(lost)
                    .totalActivities(activities)
                    .slaViolated(slaViolated)
                    .build();

            String staffName = sale.getFullName() != null ? sale.getFullName() : sale.getEmail();

            result.add(TeamDailySummaryResponse.builder()
                    .staffId(userId)
                    .staffName(staffName)
                    .overview(overview)
                    .build());
        }

        return result;
    }
}