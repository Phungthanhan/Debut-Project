package org.example.goalinproject.repository;

import org.example.goalinproject.crm.enums.LeadStage;
import org.example.goalinproject.entity.CrmLead;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.util.List;

@Repository
public interface CrmLeadRepository extends JpaRepository<CrmLead, Long> {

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

    long countByCurrentStage(LeadStage currentStage);
    long countByCurrentStageAndAssignedTo(LeadStage currentStage, Long assignedTo);

    Page<CrmLead> findByCurrentStageOrderBySlaDeadlineAsc(LeadStage currentStage, Pageable pageable);
    Page<CrmLead> findByCurrentStageAndAssignedToOrderBySlaDeadlineAsc(LeadStage currentStage, Long assignedTo, Pageable pageable);

    @Query("SELECT DISTINCT l FROM CrmLead l JOIN l.tags t WHERE t.code IN :tagCodes")
    List<CrmLead> findLeadsByTagCodes(@Param("tagCodes") List<String> tagCodes);


    // ====================================================================
    // 🌟 6. THÊM MỚI: TÌM LEAD BỊ BỎ QUÊN (SLA_VIOLATED)
    // ====================================================================
    // Spring Data JPA tự động hiểu: Tìm các Lead có currentStage = ? VÀ createdAt < ?
    List<CrmLead> findByCurrentStageAndCreatedAtBefore(LeadStage stage, java.time.LocalDateTime time);
    CrmLead findFirstByStudentId(Long studentId);
    @Query(value = "SELECT COUNT(*) FROM crm_leads WHERE assigned_to = :userId AND CAST(created_at AS DATE) = CAST(:targetDate AS DATE)", nativeQuery = true)
    long countNewLeadsAssigned(@Param("userId") Long userId, @Param("targetDate") java.time.LocalDate targetDate);

    // 2. Đếm Lead đã Chốt/Trượt trong ngày
    @Query(value = "SELECT COUNT(*) FROM crm_leads WHERE assigned_to = :userId AND current_stage = :stage AND CAST(updated_at AS DATE) = CAST(:targetDate AS DATE)", nativeQuery = true)
    long countLeadsByStageAndDate(@Param("userId") Long userId, @Param("stage") String stage, @Param("targetDate") java.time.LocalDate targetDate);
    @Query("SELECT COUNT(l) FROM CrmLead l WHERE l.assignedTo = :userId AND l.currentStage NOT IN :excludedStages AND l.slaDeadline < :now")
    long countSlaViolatedLeads(Long userId, List<LeadStage> excludedStages, LocalDateTime now);

    // 4. Lấy danh sách Lead WON trong ngày - Đã sửa thành truyền Enum
    @Query("SELECT l FROM CrmLead l WHERE l.assignedTo = :userId AND l.currentStage = :stage AND l.updatedAt >= :startOfDay AND l.updatedAt < :endOfDay ORDER BY l.updatedAt DESC")
    List<CrmLead> findWonLeadsToday(Long userId, LeadStage stage, LocalDateTime startOfDay, LocalDateTime endOfDay);
}