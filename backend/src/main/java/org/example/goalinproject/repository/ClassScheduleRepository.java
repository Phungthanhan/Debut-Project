package org.example.goalinproject.repository;

import org.example.goalinproject.entity.ClassSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ClassScheduleRepository extends JpaRepository<ClassSchedule, Long> {
    // 1. Lấy lịch sắp xếp theo thời gian

    // 2. Tìm ngày bắt đầu (Min start time)
    // 🔥 FIX: s.teachingClass.id -> s.classId
    @Query("SELECT MIN(s.startTime) FROM ClassSchedule s WHERE s.classId = :classId")
    LocalDateTime findStartDateByClassId(@Param("classId") Long classId);

    List<ClassSchedule> findByClassIdAndStartTimeAfter(Long classId, LocalDateTime startTime);

    @Query("SELECT s FROM ClassSchedule s, ClassEntity c " +
            "WHERE s.classId = c.id " +
            "AND s.endTime < :now " +
            "AND (s.isCancelled = false OR s.isCancelled IS NULL) " +
            "AND c.status IN ('OPEN', 'IN_PROGRESS')")
    List<ClassSchedule> findSchedulesPastEndTime(@Param("now") LocalDateTime now);

    // 3. Tìm ngày kết thúc (Max end time)
    // 🔥 FIX: s.teachingClass.id -> s.classId
    @Query("SELECT MAX(s.endTime) FROM ClassSchedule s WHERE s.classId = :classId")
    LocalDateTime findEndDateByClassId(@Param("classId") Long classId);

    @Query("SELECT CASE WHEN COUNT(s) > 0 THEN true ELSE false END FROM ClassSchedule s " +
            "JOIN ClassEntity c ON s.classId = c.id " +
            "LEFT JOIN WorkshopProposal w ON c.workshopProposalId = w.id " +
            "WHERE (c.operatorId = :userId OR w.instructorId = :userId) " +
            "AND (:excludeClassId IS NULL OR c.id != :excludeClassId) " +
            "AND s.startTime < :newEnd AND s.endTime > :newStart " +
            "AND c.status != 'CANCELLED'") // Bỏ qua các lớp đã hủy
    boolean isUserBusyInClass(
            @Param("userId") Long userId,
            @Param("newStart") LocalDateTime newStart,
            @Param("newEnd") LocalDateTime newEnd,
            @Param("excludeClassId") Long excludeClassId
    );

    // 4. Tìm buổi học tiếp theo
    // 🔥 FIX: s.teachingClass.id -> s.classId
    @Query("SELECT s.startTime FROM ClassSchedule s " +
            "WHERE s.classId = :classId " +
            "AND s.startTime > :now " +
            "ORDER BY s.startTime ASC LIMIT 1")
    Optional<LocalDateTime> findNextSession(@Param("classId") Long classId, @Param("now") LocalDateTime now);

    // 5. Tìm buổi học đầu tiên
    // 🔥 FIX: s.teachingClass.id -> s.classId
    @Query("SELECT s FROM ClassSchedule s " +
            "WHERE s.classId = :classId " +
            "ORDER BY s.startTime ASC LIMIT 1")
    Optional<ClassSchedule> findFirstSession(@Param("classId") Long classId);

    // 6. Tìm buổi học liên quan (đang diễn ra hoặc sắp tới)
    // 🔥 FIX: s.teachingClass.id -> s.classId
    @Query("SELECT s FROM ClassSchedule s " +
            "WHERE s.classId = :classId " +
            "AND s.endTime >= :now " +
            "ORDER BY s.startTime ASC LIMIT 1")
    Optional<ClassSchedule> findRelevantSession(@Param("classId") Long classId, @Param("now") LocalDateTime now);

    // 🔥 FIX: Lọc bỏ các lớp đã HỦY (CANCELLED), lớp NHÁP (DRAFT) và các lịch bị hủy
    @Query("SELECT s FROM ClassSchedule s, ClassEntity c " +
            "WHERE s.classId = c.id " +
            "AND c.instructorId = :instructorId " +
            "AND c.status NOT IN ('CANCELLED', 'DRAFT') " +
            "AND (s.isCancelled = false OR s.isCancelled IS NULL) " +
            "AND s.startTime BETWEEN :fromTime AND :toTime")
    List<ClassSchedule> findByInstructorAndDateRange(
            @Param("instructorId") Long instructorId,
            @Param("fromTime") LocalDateTime fromTime,
            @Param("toTime") LocalDateTime toTime
    );

    List<ClassSchedule> findByIsCompletedFalseAndEndTimeBefore(LocalDateTime now);

    List<ClassSchedule> findByOperatorIdAndOperatorStatusAndStartTimeBetween(
            Long operatorId,
            String operatorStatus,
            LocalDateTime startOfDay,
            LocalDateTime endOfDay
    );

    Optional<ClassSchedule> findFirstByClassIdOrderByStartTimeAsc(Long classId);

    @Query("SELECT cs FROM ClassSchedule cs JOIN ClassEntity c ON cs.classId = c.id WHERE c.instructorId = :instructorId AND cs.startTime >= :now ORDER BY cs.startTime ASC")
    List<ClassSchedule> findUpcomingByInstructor(@Param("instructorId") Long instructorId, @Param("now") java.time.LocalDateTime now);

    // ✅ FIX 1: Sửa s.classEntity.id -> s.classId
    @Query("SELECT s FROM ClassSchedule s WHERE s.classId = :classId")
    List<ClassSchedule> findByClassId(@Param("classId") Long classId);

    ClassSchedule findClassScheduleByClassId(Long classId);

    // ✅ FIX 2: Sửa s.classEntity.id -> s.classId
    @Query("SELECT s FROM ClassSchedule s WHERE s.classId = :classId ORDER BY s.startTime ASC")
    List<ClassSchedule> findByClassIdOrderByStartTimeAsc(@Param("classId") Long classId);

    // ✅ FIX 3: Sửa s.classEntity.id -> s.classId
    @Modifying
    @Query("DELETE FROM ClassSchedule s WHERE s.classId = :classId")
    void deleteByClassId(@Param("classId") Long classId);

    // ==========================================
    // CÁC HÀM NATIVE QUERY (SQL THUẦN) - GIỮ NGUYÊN
    // ==========================================

    @Query(value = """
        SELECT s.* FROM class_schedules s
        JOIN classes c ON s.class_id = c.id
        WHERE (s.instructor_id = :instructorId OR (s.instructor_id IS NULL AND c.instructor_id = :instructorId))
        AND s.is_cancelled = false
        AND (s.start_time < :endTime AND s.end_time > :startTime)
    """, nativeQuery = true)
    List<ClassSchedule> findConflictingSchedules(@Param("instructorId") Long instructorId, @Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    @Query(value = """
        SELECT s.* FROM class_schedules s
        JOIN classes c ON s.class_id = c.id
        WHERE (s.instructor_id = :instructorId OR (s.instructor_id IS NULL AND c.instructor_id = :instructorId))
        AND s.is_cancelled = false
        AND c.status != 'CANCELLED'
        ORDER BY s.start_time ASC
    """, nativeQuery = true)
    List<ClassSchedule> findSchedulesByInstructorId(@Param("instructorId") Long instructorId);

    @Query(value = """
        SELECT s.* FROM class_schedules s
        JOIN classes c ON s.class_id = c.id
        WHERE (c.instructor_id IS NOT NULL OR s.instructor_id IS NOT NULL)
        AND (s.is_cancelled IS NULL OR s.is_cancelled = false)
        AND c.status != 'CANCELLED'
        AND s.start_time < :to AND s.end_time > :from
    """, nativeQuery = true)
    List<ClassSchedule> findAllBusySchedulesInRange(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);

    // Chỉ tìm theo thời gian kết thúc và chưa có link Record
    List<ClassSchedule> findByEndTimeBetweenAndRecordingUrlIsNull(LocalDateTime startTime, LocalDateTime endTime);
    // Tìm danh sách lịch học của nhiều lớp học cùng lúc
    List<ClassSchedule> findByClassIdIn(List<Long> classIds);
}
