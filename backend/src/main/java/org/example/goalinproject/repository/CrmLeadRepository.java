package org.example.goalinproject.repository;

import org.example.goalinproject.customer_relationship_management.enums.LeadStage;
import org.example.goalinproject.entity.CrmLead;
import org.example.goalinproject.entity.CrmSaleProfile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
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
public interface CrmLeadRepository extends JpaRepository<CrmLead, Long>, CrmLeadCustomRepository, JpaSpecificationExecutor<CrmLead> {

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
    // Lấy toàn bộ SĐT trong hệ thống để check trùng
    @Query(value = "SELECT DISTINCT phone FROM crm_leads WHERE phone IS NOT NULL " +
            "UNION " +
            "SELECT phone FROM student_profiles WHERE phone IS NOT NULL", nativeQuery = true)
    Set<String> findAllExistingPhones();

    long countByPipelineId(Long pipelineId);

    // 🌟 Tìm Lead theo SĐT (Quét cả bảng học viên và bảng khách lạ)
    // 🌟 Tìm Lead theo SĐT (Quét cả bảng học viên và bảng khách lạ)
    @Query(value = "SELECT l.* FROM crm_leads l " +
            "LEFT JOIN student_profiles sp ON l.student_id = sp.user_id " +
            "WHERE sp.phone = :phone OR l.phone = :phone " +
            "LIMIT 1", nativeQuery = true)
    Optional<CrmLead> findFirstByPhoneNative(@Param("phone") String phone);

    // 1. Đếm số lượng Khách đang chăm (Chưa Chốt/Chưa Rớt) trong các Luồng bị gỡ
    // Đếm số khách ĐANG CHĂM SÓC tại các luồng bị tước quyền (Bỏ qua khách đã Chốt/Rớt)
    @Query("SELECT COUNT(l) FROM CrmLead l JOIN CrmStage s ON l.stageId = s.id " +
            "WHERE l.assignedTo = :userId AND l.pipelineId IN :pipelineIds " +
            "AND s.isWonStage = false AND s.isLostStage = false")
    int countActiveLeadsInPipelines(@Param("userId") Long userId, @Param("pipelineIds") Set<Long> pipelineIds);

    // Thu hồi khách về Ao chung (Chỉ thu hồi khách ĐANG CHĂM SÓC)
    // Trả về int (số lượng khách đã được rút về Ao)
    @Modifying
    @Query("UPDATE CrmLead l SET l.assignedTo = null, l.slaDeadline = null " +
            "WHERE l.assignedTo = :userId AND l.pipelineId IN :pipelineIds " +
            "AND l.stageId NOT IN (SELECT s.id FROM CrmStage s WHERE s.isWonStage = true OR s.isLostStage = true)")
    int returnLeadsToPoolInPipelines(@Param("userId") Long userId, @Param("pipelineIds") java.util.Set<Long> pipelineIds);

    // Trả về int (số lượng khách đã được chuyển giao)
    @Modifying
    @Query("UPDATE CrmLead l SET l.assignedTo = :newAssigneeId, l.slaDeadline = :deadline " +
            "WHERE l.assignedTo = :userId AND l.pipelineId IN :pipelineIds " +
            "AND l.stageId NOT IN (SELECT s.id FROM CrmStage s WHERE s.isWonStage = true OR s.isLostStage = true)")
    int reassignLeadsInPipelines(@Param("userId") Long userId, @Param("newAssigneeId") Long newAssigneeId, @Param("pipelineIds") java.util.Set<Long> pipelineIds, @Param("deadline") LocalDateTime deadline);

    // Lấy tất cả khách nằm ở cột LOST trong khoảng thời gian (Dựa vào ngày cập nhật cuối cùng)
    @Query("SELECT l FROM CrmLead l WHERE l.stageId IN (SELECT s.id FROM CrmStage s WHERE s.isLostStage = true) " +
            "AND l.updatedAt >= :startDate AND l.updatedAt <= :endDate")
    List<CrmLead> findLostLeadsByDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT l.lostReasonId, COUNT(l.id) FROM CrmLead l " +
            "WHERE l.stageId IN (SELECT s.id FROM CrmStage s WHERE s.isLostStage = true) " +
            "AND l.updatedAt >= :startDate AND l.updatedAt <= :endDate " +
            "GROUP BY l.lostReasonId")
    List<Object[]> countLostLeadsByReason(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT DISTINCT l.pipelineId FROM CrmLead l WHERE l.assignedTo = :saleId")
    List<Long> findDistinctPipelineIdsByAssignedTo(@Param("saleId") Long saleId);

    // 1. Tìm khách sắp đến ngày chốt (trong 7 ngày tới)
    @Query("SELECT l FROM CrmLead l " +
            "WHERE l.assignedTo = :saleId " +
            "AND l.stageId NOT IN (SELECT s.id FROM CrmStage s WHERE s.isWonStage = true OR s.isLostStage = true) " +
            "AND l.expectedClosingDate BETWEEN :now AND :next7Days " +
            "ORDER BY l.expectedClosingDate ASC")
    List<CrmLead> findUpcomingLeads(@Param("saleId") Long saleId, @Param("now") LocalDateTime now, @Param("next7Days") LocalDateTime next7Days);

    // 2. Tìm khách bị bỏ quên (Không tương tác quá X ngày)
    @Query("SELECT l FROM CrmLead l " +
            "WHERE l.assignedTo = :saleId " +
            "AND l.stageId NOT IN (SELECT s.id FROM CrmStage s WHERE s.isWonStage = true OR s.isLostStage = true) " +
            "AND (l.lastInteractionAt IS NULL OR l.lastInteractionAt < :staleThreshold) " +
            "ORDER BY l.lastInteractionAt ASC")
    List<CrmLead> findStaleLeads(@Param("saleId") Long saleId, @Param("staleThreshold") LocalDateTime staleThreshold);

    // ====================================================================
    // 🌟 QUERY LẤY DOANH THU VÀ SỐ KHÁCH THỰC TẾ CHO DASHBOARD SALE
    // ====================================================================
    @Query(value = "SELECT COUNT(l.id), SUM(COALESCE(l.expected_revenue, 0)) FROM crm_leads l " +
            "WHERE l.assigned_to = :saleId " +
            "AND l.stage_id IN (SELECT id FROM crm_stages WHERE is_won_stage = true) " +
            "AND TO_CHAR(l.updated_at, 'MM-YYYY') = :monthYear", nativeQuery = true)
    List<Object[]> getActualKpiForSale(@Param("saleId") Long saleId, @Param("monthYear") String monthYear);

    @Query("SELECT l FROM CrmLead l " +
            "WHERE l.stageId IN (SELECT s.id FROM CrmStage s WHERE s.isWonStage = true) " +
            "AND l.updatedAt >= :startDate AND l.updatedAt <= :endDate " +
            "ORDER BY l.updatedAt DESC")
    List<CrmLead> findWonLeadsByDateRange(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );

    boolean existsByTransactionCode(String transactionCode);

    // ====================================================================================
    // THUẬT TOÁN ROUND-ROBIN MỚI: CÁCH LY THEO PIPELINE VÀ KIỂM TRA SỨC CHỨA ĐỘC LẬP
    // ====================================================================================
    @Query(value = """
        SELECT u.id FROM users u
        JOIN crm_sale_pipeline_configs spc ON u.id = spc.user_id
        WHERE spc.pipeline_id = :pipelineId
        AND spc.is_active = true 
        AND (
            -- Tính số khách ĐANG CHĂM của Sale này TẠI PIPELINE NÀY
            SELECT COUNT(l.id) FROM crm_leads l 
            WHERE l.assigned_to = u.id 
            AND l.pipeline_id = :pipelineId 
            AND l.stage_id NOT IN (
                SELECT s.id FROM crm_stages s WHERE s.is_won_stage = true OR s.is_lost_stage = true
            )
        ) < spc.max_capacity
        ORDER BY (
            -- Ưu tiên Sale đang có ÍT KHÁCH NHẤT trong PIPELINE NÀY
            SELECT COUNT(l.id) FROM crm_leads l 
            WHERE l.assigned_to = u.id 
            AND l.pipeline_id = :pipelineId 
            AND l.stage_id NOT IN (
                SELECT s.id FROM crm_stages s WHERE s.is_won_stage = true OR s.is_lost_stage = true
            )
        ) ASC, 
        u.id ASC -- Nếu số khách bằng nhau, chia theo thứ tự ID để tránh lỗi vòng lặp
        LIMIT 1
    """, nativeQuery = true)
    Long findNextSaleIdRoundRobinForPipeline(@Param("pipelineId") Long pipelineId);

    // Đếm số khách ĐANG CHĂM của 1 Sale trong 1 Pipeline cụ thể
    @Query("SELECT COUNT(l) FROM CrmLead l WHERE l.assignedTo = :userId AND l.pipelineId = :pipelineId " +
            "AND l.stageId NOT IN (SELECT s.id FROM CrmStage s WHERE s.isWonStage = true OR s.isLostStage = true)")
    int countActiveLeadsForSaleInPipeline(@Param("userId") Long userId, @Param("pipelineId") Long pipelineId);

    @Modifying
    @Query(value = "UPDATE crm_leads SET is_subscribed_email = false WHERE email = :email", nativeQuery = true)
    void disableSubscriptionByRawEmail(@Param("email") String email);

    Boolean existsByPhone(String phone);

    @Modifying
    @Query("UPDATE CrmLead l SET l.assignedTo = :saleId, l.slaDeadline = :deadline, l.updatedAt = CURRENT_TIMESTAMP " +
            "WHERE l.id IN :leadIds AND l.assignedTo IS NULL")
    int claimLeadsAtomic(@Param("leadIds") List<Long> leadIds,
                         @Param("saleId") Long saleId,
                         @Param("deadline") LocalDateTime deadline);

    // ====================================================================
    // 🌟 TÌM KHÁCH BỊ NGÂM (QUÁ HẠN TƯƠNG TÁC ĐỂ THU HỒI)
    // ====================================================================
    @Query("SELECT l FROM CrmLead l " +
            "WHERE l.assignedTo IS NOT NULL " +
            "AND l.stageId NOT IN (SELECT s.id FROM CrmStage s WHERE s.isWonStage = true OR s.isLostStage = true) " +
            "AND (l.lastInteractionAt IS NULL AND l.createdAt < :staleThreshold OR l.lastInteractionAt < :staleThreshold)")
    List<CrmLead> findStaleAssignedLeads(@Param("staleThreshold") LocalDateTime staleThreshold);

    // Lấy danh sách khách ĐANG CHĂM SÓC của 1 Sale (Bỏ qua Won/Lost)
    @Query("SELECT l FROM CrmLead l WHERE l.assignedTo = :userId AND l.stageId NOT IN (SELECT s.id FROM CrmStage s WHERE s.isWonStage = true OR s.isLostStage = true)")
    List<CrmLead> findActiveLeadsForReassign(@Param("userId") Long userId);

    Optional<CrmLead> findFirstByEmail(String email);

    List<CrmLead> findByEmailOrPhone(String email, String phone);
}