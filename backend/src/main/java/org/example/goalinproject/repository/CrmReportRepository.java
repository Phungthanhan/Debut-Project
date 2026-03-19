package org.example.goalinproject.repository;

import org.example.goalinproject.entity.CrmLead;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CrmReportRepository extends JpaRepository<CrmLead, Long> {

    // =========================================================================
    // 1. BÁO CÁO TỶ LỆ CHỐT ĐƠN VÀ DOANH THU CỦA GIẢNG VIÊN
    // =========================================================================
    interface InstructorConversionProjection {
        Long getInstructorId();
        Integer getTotalLeads();
        Integer getWonLeads();
        Long getTotalRevenue(); // 🌟 THÊM: Doanh thu thực tế mang lại
    }

    @Query(value = "SELECT l.created_by as instructorId, " +
            "COUNT(l.id) as totalLeads, " +
            "SUM(CASE WHEN l.current_stage = 'WON' THEN 1 ELSE 0 END) as wonLeads, " +
            "COALESCE(SUM(CAST(cp.registration_data->>'final_price' AS DECIMAL)), 0) as totalRevenue " +
            "FROM crm_leads l " +
            "LEFT JOIN class_participations cp ON l.student_id = cp.student_id AND l.class_id = cp.class_id AND l.current_stage = 'WON' " +
            "WHERE l.created_by IS NOT NULL " +
            "GROUP BY l.created_by " +
            "ORDER BY totalRevenue DESC", nativeQuery = true)
    List<InstructorConversionProjection> getInstructorConversionStats();


    // =========================================================================
    // 2. BÁO CÁO HIỆU SUẤT VÀ DOANH SỐ CỦA ĐỘI SALE
    // =========================================================================
    interface SalePerformanceProjection {
        Long getSaleId();
        Integer getTotalAssigned();
        Integer getWonLeads();
        Long getTotalRevenue(); // 🌟 THÊM: Tổng tiền Sale chốt được
    }

    @Query(value = "SELECT l.assigned_to as saleId, " +
            "COUNT(l.id) as totalAssigned, " +
            "SUM(CASE WHEN l.current_stage = 'WON' THEN 1 ELSE 0 END) as wonLeads, " +
            "COALESCE(SUM(CAST(cp.registration_data->>'final_price' AS DECIMAL)), 0) as totalRevenue " +
            "FROM crm_leads l " +
            "LEFT JOIN class_participations cp ON l.student_id = cp.student_id AND l.class_id = cp.class_id AND l.current_stage = 'WON' " +
            "WHERE l.assigned_to IS NOT NULL " +
            "GROUP BY l.assigned_to " +
            "ORDER BY totalRevenue DESC", nativeQuery = true)
    List<SalePerformanceProjection> getSalePerformanceStats();


    // =========================================================================
    // 3. BÁO CÁO ROI THEO TAG NHU CẦU (#DuHoc, #IELTS...)
    // =========================================================================
    interface TagRoiProjection {
        Long getTagId();
        String getTagName();
        String getTagCode();
        Integer getTotalLeads();
        Integer getWonLeads();
        Long getTotalRevenue(); // 🌟 THÊM: Doanh thu thực của Tag này
    }

    @Query(value = "SELECT t.id as tagId, t.name as tagName, t.code as tagCode, " +
            "COUNT(l.id) as totalLeads, " +
            "SUM(CASE WHEN l.current_stage = 'WON' THEN 1 ELSE 0 END) as wonLeads, " +
            "COALESCE(SUM(CAST(cp.registration_data->>'final_price' AS DECIMAL)), 0) as totalRevenue " +
            "FROM crm_tags t " +
            "JOIN crm_lead_tags clt ON t.id = clt.tag_id " +
            "JOIN crm_leads l ON clt.lead_id = l.id " +
            "LEFT JOIN class_participations cp ON l.student_id = cp.student_id AND l.class_id = cp.class_id AND l.current_stage = 'WON' " +
            "GROUP BY t.id, t.name, t.code " +
            "ORDER BY totalRevenue DESC", nativeQuery = true)
    List<TagRoiProjection> getTagRoiStats();
}