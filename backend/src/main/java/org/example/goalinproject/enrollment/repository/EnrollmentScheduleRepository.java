package org.example.goalinproject.enrollment.repository;

import org.example.goalinproject.entity.ClassSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface EnrollmentScheduleRepository extends JpaRepository<ClassSchedule, Long> {

    // Lấy lịch của lớp, sắp xếp theo thời gian
    List<ClassSchedule> findByTeachingClassIdOrderByStartTimeAsc(Long classId);

    // Tìm ngày bắt đầu (Min start time)
    @Query("SELECT MIN(s.startTime) FROM ClassSchedule s WHERE s.teachingClass.id = :classId")
    LocalDateTime findStartDateByClassId(Long classId);

    // Tìm ngày kết thúc (Max end time)
    @Query("SELECT MAX(s.endTime) FROM ClassSchedule s WHERE s.teachingClass.id = :classId")
    LocalDateTime findEndDateByClassId(Long classId);
    @Query("SELECT s.startTime FROM ClassSchedule s " +
            "WHERE s.teachingClass.id = :classId " +
            "AND s.startTime > :now " +
            "ORDER BY s.startTime ASC LIMIT 1")
    Optional<LocalDateTime> findNextSession(@Param("classId") Long classId, @Param("now") LocalDateTime now);

    @Query("SELECT s FROM ClassSchedule s " +
            "WHERE s.teachingClass.id = :classId " +
            "ORDER BY s.startTime ASC LIMIT 1")
    Optional<ClassSchedule> findFirstSession(@Param("classId") Long classId);

    @Query("SELECT s FROM ClassSchedule s " +
            "WHERE s.teachingClass.id = :classId " +
            "AND s.endTime >= :now " +
            "ORDER BY s.startTime ASC LIMIT 1")
    Optional<ClassSchedule> findRelevantSession(@Param("classId") Long classId, @Param("now") LocalDateTime now);
}