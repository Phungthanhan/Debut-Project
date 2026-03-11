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
    // Hiện tại OperatingServiceImpl chỉ cần dùng hàm findById() có sẵn.
    // Nếu sau này bạn cần tìm Session theo Student hay Instructor thì thêm hàm:
    // List<CoachingSession> findByStudentId(Long studentId);
    List<CoachingSession> findByOperatorIdAndOperatorStatus(Long operatorId, EOperatorStatus operatorStatus);

    @Query("SELECT c FROM CoachingSession c WHERE " +
            "(:search = '' OR LOWER(c.title) LIKE :search) AND " +
            "(:status = '' OR CAST(c.status AS string) = :status) AND " +
            "(:minPrice IS NULL OR c.cost >= :minPrice) AND " +
            "(:maxPrice IS NULL OR c.cost <= :maxPrice) AND " +
            "(CAST(:startDate AS timestamp) IS NULL OR c.startTime >= :startDate) AND " +
            "(CAST(:endDate AS timestamp) IS NULL OR c.startTime <= :endDate) AND " +
            "(:instructorId IS NULL OR c.instructorId = :instructorId)")
    Page<CoachingSession> findWithFilters(
            @Param("search") String search,
            @Param("status") String status,
            @Param("minPrice") Double minPrice,
            @Param("maxPrice") Double maxPrice,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            @Param("instructorId") Long instructorId,
            Pageable pageable
    );
    @Query("SELECT s FROM CoachingSession s WHERE s.instructorId = :instructorId AND s.startTime BETWEEN :start AND :end")
    List<CoachingSession> findByInstructorIdAndDateRange(
            @Param("instructorId") Long instructorId,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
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

    // Lấy tất cả session của 1 học viên, sắp xếp thời gian bắt đầu giảm dần
    List<CoachingSession> findByStudentIdOrderByStartTimeDesc(Long studentId);

    // Lấy session của học viên theo trạng thái (nếu muốn filter)
    List<CoachingSession> findByStudentIdAndStatusOrderByStartTimeDesc(Long studentId, ECoachingStatus status);

    // (Tuỳ chọn) Chỉ lấy các session ĐÃ THANH TOÁN (isPaid = true) để hiển thị ở Lịch học
    List<CoachingSession> findByStudentIdAndIsPaidTrueOrderByStartTimeDesc(Long studentId);

}
