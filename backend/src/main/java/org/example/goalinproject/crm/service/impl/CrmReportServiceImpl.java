package org.example.goalinproject.crm.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.crm.service.CrmReportService;
import org.example.goalinproject.entity.User;
import org.example.goalinproject.repository.CrmReportRepository;
import org.example.goalinproject.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class CrmReportServiceImpl implements CrmReportService {

    private final CrmReportRepository reportRepository;
    private final UserRepository userRepository;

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
}