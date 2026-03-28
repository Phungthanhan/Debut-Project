package org.example.goalinproject.repository;

import org.example.goalinproject.customer_relationship_management.enums.LeadStage;
import org.example.goalinproject.entity.CrmLead;
import org.example.goalinproject.entity.CrmSaleProfile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface CrmLeadRepository extends JpaRepository<CrmLead, Long>, CrmLeadCustomRepository {

    // --- CÁC HÀM NATIVE QUERY TRUY VẤN CHÉO DB ĐỂ TÍNH ĐIỂM (KHÔNG PHỤ THUỘC MODULE KHÁC) ---

    // 1. Lấy user_id từ student_id
    @Query(value = "SELECT user_id FROM student_profiles WHERE id = :studentId LIMIT 1", nativeQuery = true)
    Long findUserIdByStudentId(@Param("studentId") Long studentId);

    // 2. Đếm số bài test DISC đã làm xong
    @Query(value = "SELECT COUNT(*) FROM disc_test_attempts WHERE user_id = :userId AND status IN ('SCORED', 'SUBMITTED', 'COMPLETED')", nativeQuery = true)
    int countCompletedDiscTests(@Param("userId") Long userId);

    // 3. Tính tổng số buổi học đã hoàn thành của một lớp
    @Query(value = "SELECT COUNT(*) FROM class_schedules WHERE class_id = :classId AND is_completed = true", nativeQuery = true)
    int countCompletedSchedulesByClass(@Param("classId") Long classId);

    // 4. Tính số buổi học viên đó đã điểm danh (có mặt)
    @Query(value = "SELECT COUNT(a.id) FROM student_schedule_attendances a " +
            "JOIN class_schedules s ON a.schedule_id = s.id " +
            "WHERE a.student_id = :studentId AND s.class_id = :classId AND a.is_checked_in = true", nativeQuery = true)
    int countCheckedInSchedules(@Param("studentId") Long studentId, @Param("classId") Long classId);


    // 5. Thuật toán Round-Robin: Lấy Sale đang xử lý ít Lead nhất (không tính thẻ đã WON/LOST)
    // Trong CrmLeadRepository.java
    @Query(value = "SELECT u.id FROM users u " +
            "JOIN user_roles ur ON u.id = ur.user_id " +
            "JOIN role_permissions rp ON ur.role_id = rp.role_id " +
            "JOIN permissions p ON rp.permission_id = p.id " +
            "LEFT JOIN crm_sale_profiles csp ON u.id = csp.user_id " +
            "WHERE p.code = 'CRM_LEAD_UPDATE' " + // 🌟 Check đúng Quyền là Sale
            "AND (csp.is_auto_receive IS NULL OR csp.is_auto_receive = true) " + // 🌟 Check không bị khóa
            "ORDER BY (SELECT COUNT(l.id) FROM crm_leads l " +
            "          WHERE l.assigned_to = u.id " +
            "          AND l.current_stage IN ('NEW', 'CONTACTING')) ASC " +
            "LIMIT 1", nativeQuery = true)
    Long findNextSaleIdRoundRobin();

    // Dùng Native Query JOIN thủ công qua 3 bảng
    @Query(value = """
    SELECT DISTINCT l.* FROM crm_leads l 
    JOIN crm_lead_tags clt ON l.id = clt.lead_id 
    JOIN crm_tags t ON clt.tag_id = t.id 
    WHERE t.code IN :tagCodes
    """, nativeQuery = true)
    List<CrmLead> findLeadsByTagCodes(@Param("tagCodes") List<String> tagCodes);


    // ====================================================================
    // 🌟 6. THÊM MỚI: TÌM LEAD BỊ BỎ QUÊN (SLA_VIOLATED)
    // ====================================================================
    // Spring Data JPA tự động hiểu: Tìm các Lead có currentStage = ? VÀ createdAt < ?
    List<CrmLead> findByStageIdAndCreatedAtBefore(Long stageId, LocalDateTime date);
    CrmLead findFirstByStudentId(Long studentId);
    @Query(value = "SELECT COUNT(*) FROM crm_leads WHERE assigned_to = :userId AND CAST(created_at AS DATE) = CAST(:targetDate AS DATE)", nativeQuery = true)
    long countNewLeadsAssigned(@Param("userId") Long userId, @Param("targetDate") java.time.LocalDate targetDate);

    // 2. Đếm Lead đã Chốt/Trượt trong ngày
    @Query(value = "SELECT COUNT(*) FROM crm_leads WHERE assigned_to = :userId AND current_stage = :stage AND CAST(updated_at AS DATE) = CAST(:targetDate AS DATE)", nativeQuery = true)
    long countLeadsByStageAndDate(@Param("userId") Long userId, @Param("stage") Long stageId, @Param("targetDate") java.time.LocalDate targetDate);

    //Từ đây bắt đầu minh handle

    long countByCreatedBy(Long createdBy);

    // Lấy danh sách Lead đang nằm trong 1 Phễu cụ thể
    List<CrmLead> findByPipelineId(Long pipelineId);

    // Nếu có phân quyền, chỉ lấy Lead của chính Sale/CTV đó:
    // List<CrmLead> findByPipelineIdAndAssignedTo(Long pipelineId, Long assignedTo);

    long countByStageId(Long stageId);

    long countByStageIdAndAssignedTo(Long stageId, Long assignedTo);

    Page<CrmLead> findByStageIdOrderBySlaDeadlineAsc(Long stageId, Pageable pageable);

    Page<CrmLead> findByStageIdAndAssignedToOrderBySlaDeadlineAsc(Long stageId, Long assignedTo, Pageable pageable);

    // 1. Đếm Lead theo ID cột và Ngày (Dùng Native Query của PostgreSQL để ép kiểu ngày)
    @Query(value = "SELECT COUNT(*) FROM crm_leads WHERE assigned_to = :userId AND stage_id = :stageId AND DATE(created_at) = :date", nativeQuery = true)
    long countLeadsByStageIdAndDate(
            @Param("userId") Long userId,
            @Param("stageId") Long stageId,
            @Param("date") LocalDate date
    );

    // 2. Đếm số Lead vi phạm SLA (Loại trừ các cột đã Chốt hoặc Rớt)
    @Query("SELECT COUNT(l) FROM CrmLead l WHERE l.assignedTo = :userId AND l.stageId NOT IN :excludeStageIds AND l.slaDeadline < :now")
    long countSlaViolatedLeads(
            @Param("userId") Long userId,
            @Param("excludeStageIds") List<Long> excludeStageIds,
            @Param("now") LocalDateTime now
    );

    // 3. Tìm danh sách Lead chốt thành công trong ngày
    @Query("SELECT l FROM CrmLead l WHERE l.assignedTo = :userId AND l.stageId = :stageId AND l.updatedAt >= :startOfDay AND l.updatedAt < :endOfDay")
    List<CrmLead> findWonLeadsToday(
            @Param("userId") Long userId,
            @Param("stageId") Long stageId,
            @Param("startOfDay") LocalDateTime startOfDay,
            @Param("endOfDay") LocalDateTime endOfDay
    );

    // 1. Tìm các Lead chưa có người chăm sóc (Nằm trong Ao chung)
    List<CrmLead> findByAssignedToIsNullAndPipelineId(Long pipelineId);

    // 2. Tìm các Lead bị vi phạm SLA (Quá hạn phản hồi) để hệ thống tự động thu hồi
    @Query("SELECT l FROM CrmLead l WHERE l.assignedTo IS NOT NULL AND l.slaDeadline < :now")
    List<CrmLead> findOverdueLeads(@Param("now") LocalDateTime now);

    // ====================================================================
    // 🌟 NHÓM 6: BÁO CÁO & PHÂN TÍCH (ANALYTICS)
    // ====================================================================

    // 1. Thống kê Overview (Ví dụ stage_id = 5 là WON)
    // 1. Thống kê Overview (Đã Fix lỗi cột)
    @Query(value = "SELECT COUNT(id) as totalLeads, " +
            "SUM(CASE WHEN stage_id = :wonStageId THEN 1 ELSE 0 END) as totalWonLeads, " +
            "SUM(expected_revenue) as totalExpectedRev, " +
            "SUM(CASE WHEN stage_id = :wonStageId THEN expected_revenue ELSE 0 END) as totalActualRev " +
            "FROM crm_leads WHERE TO_CHAR(expected_closing_date, 'MM-YYYY') = :month", nativeQuery = true)
    List<Object[]> getOverviewReport(@Param("month") String month, @Param("wonStageId") Long wonStageId);

    // 2. Lấy Actual Revenue và Leads của 1 nhân viên trong tháng
    @Query(value = "SELECT COUNT(id), SUM(expected_revenue) " +
            "FROM crm_leads WHERE assigned_to = :staffId AND stage_id = :wonStageId " +
            "AND TO_CHAR(expected_closing_date, 'MM-YYYY') = :month", nativeQuery = true)
    List<Object[]> getStaffActualPerformance(@Param("staffId") Long staffId, @Param("month") String month, @Param("wonStageId") Long wonStageId);

    // 3. Phễu chuyển đổi (Đếm số Lead theo từng Stage)
    @Query(value = "SELECT s.id, s.name, COUNT(l.id) " +
            "FROM crm_stages s LEFT JOIN crm_leads l ON s.id = l.stage_id " +
            "GROUP BY s.id, s.name ORDER BY s.order_index ASC", nativeQuery = true)
    List<Object[]> getFunnelConversionRate();

    // 4. Bảng xếp hạng Top Sales (Leaderboard) trong tháng
    @Query(value = "SELECT l.assigned_to, COUNT(l.id) as won_leads, SUM(l.expected_revenue) as total_rev " +
            "FROM crm_leads l " +
            "WHERE l.stage_id = :wonStageId AND TO_CHAR(l.expected_closing_date, 'MM-YYYY') = :month " +
            "GROUP BY l.assigned_to " +
            "ORDER BY total_rev DESC LIMIT 10", nativeQuery = true)
    List<Object[]> getLeaderboard(@Param("month") String month, @Param("wonStageId") Long wonStageId);

    // 1. So sánh tổng quan giữa các Pipeline (Dùng cho API bạn yêu cầu)
    @Query(value = "SELECT p.name, COUNT(l.id) as total_leads, SUM(COALESCE(l.expected_revenue, 0)) as total_revenue " +
            "FROM crm_pipelines p " +
            "LEFT JOIN crm_leads l ON p.id = l.pipeline_id " +
            "AND TO_CHAR(l.created_at, 'MM-YYYY') = :monthYear " +
            "GROUP BY p.id, p.name", nativeQuery = true)
    List<Object[]> getPipelineComparison(@Param("monthYear") String monthYear);

    // 2. Tốc độ chốt sale trung bình (Lead Velocity) - Trả về số ngày
    // Tính khoảng cách từ lúc tạo (created_at) đến lúc cập nhật thành WON (updated_at)
    @Query(value = "SELECT COALESCE(AVG(EXTRACT(EPOCH FROM (l.updated_at - l.created_at))/86400), 0) " +
            "FROM crm_leads l " +
            "WHERE l.pipeline_id = :pipelineId AND l.stage_id = :wonStageId " +
            "AND TO_CHAR(l.updated_at, 'MM-YYYY') = :monthYear", nativeQuery = true)
    Double getAverageLeadVelocityDays(@Param("pipelineId") Long pipelineId,
                                      @Param("wonStageId") Long wonStageId,
                                      @Param("monthYear") String monthYear);

    // 3. Tiền đang nằm trên bàn (Pipeline Value)
    // Loại trừ stage WON và LOST, chỉ tính các Lead đang in-progress
    @Query(value = "SELECT COALESCE(SUM(expected_revenue), 0) FROM crm_leads " +
            "WHERE pipeline_id = :pipelineId AND stage_id NOT IN (:wonStageId, :lostStageId)", nativeQuery = true)
    java.math.BigDecimal getPipelineValue(@Param("pipelineId") Long pipelineId,
                                          @Param("wonStageId") Long wonStageId,
                                          @Param("lostStageId") Long lostStageId);

    // 4. Tỷ lệ rớt khách (Churn Rate)
    @Query(value = "SELECT " +
            "SUM(CASE WHEN stage_id = :lostStageId THEN 1 ELSE 0 END) * 100.0 / NULLIF(COUNT(id), 0) " +
            "FROM crm_leads WHERE pipeline_id = :pipelineId " +
            "AND TO_CHAR(created_at, 'MM-YYYY') = :monthYear", nativeQuery = true)
    Double getChurnRatePercentage(@Param("pipelineId") Long pipelineId,
                                  @Param("lostStageId") Long lostStageId,
                                  @Param("monthYear") String monthYear);
    // Thêm hàm này vào CrmLeadRepository.java
    @Query(value = "SELECT TO_CHAR(d.day, 'DD/MM') as date_str, " +
            "COUNT(l.id) as lead_count, " +
            "SUM(COALESCE(l.expected_revenue, 0)) as total_rev " +
            "FROM generate_series(CAST(:startDate AS date), CAST(:endDate AS date), '1 day'::interval) d(day) " +
            "LEFT JOIN crm_leads l ON DATE(l.created_at) = DATE(d.day) " +
            "GROUP BY d.day ORDER BY d.day ASC", nativeQuery = true)
    List<Object[]> getDailyStats(@Param("startDate") java.time.LocalDate startDate,
                                 @Param("endDate") java.time.LocalDate endDate);

    // 🌟 1. FIX LỖI PHỄU: Chỉ đếm Lead của LUỒNG ĐANG CHỌN (pipelineId)
    @Query(value = "SELECT s.id, s.name, COUNT(l.id) " +
            "FROM crm_stages s " +
            "LEFT JOIN crm_leads l ON s.id = l.stage_id AND TO_CHAR(l.created_at, 'MM-YYYY') = :month " +
            "WHERE s.pipeline_id = :pipelineId " +
            "GROUP BY s.id, s.name, s.order_index " +
            "ORDER BY s.order_index ASC", nativeQuery = true)
    List<Object[]> getFunnelConversionRate(@Param("pipelineId") Long pipelineId, @Param("month") String month);

    // 🌟 2. LẤY DỮ LIỆU ROI THẬT (Doanh thu thực tế vs Chi phí Marketing)
    @Query(value = "SELECT m.channel_name, m.amount_spent, COALESCE(SUM(l.expected_revenue), 0) " +
            "FROM marketing_budgets m " +
            "LEFT JOIN crm_leads l ON m.channel_name = l.utm_source " +
            "AND l.stage_id = :wonStageId AND TO_CHAR(l.expected_closing_date, 'MM-YYYY') = :monthYear " +
            "WHERE m.month_year = :monthYear " +
            "GROUP BY m.channel_name, m.amount_spent", nativeQuery = true)
    List<Object[]> getMarketingRoi(@Param("monthYear") String monthYear, @Param("wonStageId") Long wonStageId);

    @Modifying
    @Query("UPDATE CrmLead l SET l.pipelineId = :newPid, l.stageId = :newSid " +
            "WHERE l.pipelineId = :oldPid " +
            "AND l.stageId NOT IN (SELECT s.id FROM CrmStage s WHERE s.pipelineId = :oldPid AND (s.isWonStage = true OR s.isLostStage = true))")
    void migrateActiveLeads(@Param("oldPid") Long oldPid,
                            @Param("newPid") Long newPid,
                            @Param("newSid") Long newSid);

    // Đếm số khách chưa có người nhận trong 1 Pipeline
    long countByPipelineIdAndAssignedToIsNull(Long pipelineId);

    // Lấy toàn bộ SĐT trong hệ thống để check trùng (Nên dùng Native Query để lấy mỗi cột phone cho nhẹ)
    @Query(value = "SELECT DISTINCT (custom_data->>'raw_phone') FROM crm_leads WHERE student_id IS NULL " +
            "UNION " +
            "SELECT phone FROM student_profiles", nativeQuery = true)
    Set<String> findAllExistingPhones();

    long countByPipelineId(Long pipelineId);

    // 🌟 Tìm Lead theo SĐT (Quét cả bảng học viên và bảng khách lạ)
    @Query(value = "SELECT l.* FROM crm_leads l " +
            "LEFT JOIN student_profiles sp ON l.student_id = sp.user_id " +
            "WHERE sp.phone = :phone OR l.custom_data->>'raw_phone' = :phone " +
            "LIMIT 1", nativeQuery = true)
    Optional<CrmLead> findFirstByPhoneNative(@Param("phone") String phone);
}