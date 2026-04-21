package org.example.goalinproject.repository;

import org.example.goalinproject.class_service_management.enums.ECoachingStatus;
import org.example.goalinproject.class_service_management.enums.EOperatorStatus;
import org.example.goalinproject.entity.CoachingSession;
import org.example.goalinproject.entity.CoachingSlot;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface CoachingSessionRepository extends JpaRepository<CoachingSession, Long> {
    List<CoachingSession> findByOperatorIdAndOperatorStatus(Long operatorId, EOperatorStatus operatorStatus);

    @Query("SELECT c FROM CoachingSession c WHERE " +
            "(LOWER(c.title) LIKE :search OR LOWER(c.description) LIKE :search) AND " +
            "(:#{#status == null ? 1 : 0} = 1 OR c.status = :status) AND " +
            "(:#{#minPrice == null ? 1 : 0} = 1 OR c.cost >= :minPrice) AND " +
            "(:#{#maxPrice == null ? 1 : 0} = 1 OR c.cost <= :maxPrice) AND " +
            "(:#{#startDate == null ? 1 : 0} = 1 OR c.createdAt >= :startDate) AND " +
            "(:#{#endDate == null ? 1 : 0} = 1 OR c.createdAt <= :endDate) AND " +
            "(:#{#studentId == null ? 1 : 0} = 1 OR c.studentId = :studentId) AND " +
            "(:#{#instructorId == null ? 1 : 0} = 1 OR c.instructorId = :instructorId) AND " +
            "(:#{#operatorId == null ? 1 : 0} = 1 OR c.operatorId = :operatorId)")
    Page<CoachingSession> findWithFilters(
            @Param("search") String search,
            @Param("status") ECoachingStatus status,
            @Param("minPrice") Double minPrice,
            @Param("maxPrice") Double maxPrice,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            @Param("studentId") Long studentId,
            @Param("instructorId") Long instructorId,
            @Param("operatorId") Long operatorId,
            Pageable pageable
    );


    @Query("SELECT c FROM CoachingSession c WHERE c.studentId = :studentId " +
            "AND c.isPaid = false " +
            "AND c.cost > 0 " +
            "AND c.status IN (:statuses) " +
            "ORDER BY c.createdAt DESC")
    List<CoachingSession> findPendingPaymentSessions(
            @Param("studentId") Long studentId,
            @Param("statuses") List<ECoachingStatus> statuses
    );

    // (Tuỳ chọn) Chỉ lấy các session ĐÃ THANH TOÁN (isPaid = true) để hiển thị ở Lịch học
    List<CoachingSession> findByStudentIdAndIsPaidTrueOrderByStartTimeDesc(Long studentId);

    // ==========================================
    // 🌟 THÊM 2 HÀM NÀY ĐỂ FIX LỖI DASHBOARD 🌟
    // ==========================================

    // 1. Đếm tổng số phiên Coaching của một giảng viên
    long countByInstructorId(Long instructorId);

    // 2. Đếm số lượng học viên duy nhất (Distinct) trong các phiên Coaching
    @Query("SELECT COUNT(DISTINCT c.studentId) FROM CoachingSession c WHERE c.instructorId = :instructorId")
    long countDistinctStudentsByInstructorId(@Param("instructorId") Long instructorId);

}
