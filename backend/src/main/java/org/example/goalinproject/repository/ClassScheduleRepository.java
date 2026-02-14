package org.example.goalinproject.repository;

import org.example.goalinproject.entity.ClassSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ClassScheduleRepository extends JpaRepository<ClassSchedule, Long> {
    // 1. Lấy lịch sắp xếp theo thời gian
    // 🔥 FIX: Đổi tên hàm cho khớp field classId
    List<ClassSchedule> findByClassIdOrderByStartTimeAsc(Long classId);

    // 2. Tìm ngày bắt đầu (Min start time)
    // 🔥 FIX: s.teachingClass.id -> s.classId
    @Query("SELECT MIN(s.startTime) FROM ClassSchedule s WHERE s.classId = :classId")
    LocalDateTime findStartDateByClassId(@Param("classId") Long classId);

    // 3. Tìm ngày kết thúc (Max end time)
    // 🔥 FIX: s.teachingClass.id -> s.classId
    @Query("SELECT MAX(s.endTime) FROM ClassSchedule s WHERE s.classId = :classId")
    LocalDateTime findEndDateByClassId(@Param("classId") Long classId);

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

    @Query("SELECT s FROM ClassSchedule s " +
            "WHERE s.classId IN (" +
            "SELECT c.id FROM ClassEntity c WHERE c.instructorId = :instructorId" +
            ") " +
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

    Optional<ClassSchedule> findFirstByClassIdAndEndTimeGreaterThanEqualOrderByStartTimeAsc(Long classId, LocalDateTime now);

}
