package org.example.goalinproject.repository;
<<<<<<< HEAD

import org.example.goalinproject.entity.ClassSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
=======
import org.example.goalinproject.entity.ClassSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
>>>>>>> origin/feature/enrollment
import java.util.List;

@Repository
public interface ClassScheduleRepository extends JpaRepository<ClassSchedule, Long> {
<<<<<<< HEAD

    @Query("SELECT s FROM ClassSchedule s " +
            "WHERE s.operatorId = :operatorId " +
            "AND s.operatorStatus = :status " +
            "AND s.startTime BETWEEN :startOfDay AND :endOfDay")
    List<ClassSchedule> findByOperatorAndDate(
            @Param("operatorId") Long operatorId,
            @Param("status") String status, // Hoặc Enum nếu bạn dùng Enum
            @Param("startOfDay") LocalDateTime startOfDay,
            @Param("endOfDay") LocalDateTime endOfDay
    );

    // Thêm hàm này vào
    List<ClassSchedule> findByOperatorIdAndOperatorStatusAndStartTimeBetween(
            Long operatorId,
            String operatorStatus,
            LocalDateTime startOfDay,
            LocalDateTime endOfDay
    );

    List<ClassSchedule> findByIsCompletedFalseAndEndTimeBefore(LocalDateTime now);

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
}
=======
    List<ClassSchedule> findByTeachingClassIdOrderByStartTimeAsc(Long classId);
}
>>>>>>> origin/feature/enrollment
