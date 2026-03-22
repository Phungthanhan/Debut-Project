package org.example.goalinproject.repository;

import org.example.goalinproject.entity.InstructorAvailability;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface InstructorAvailabilityRepository extends JpaRepository<InstructorAvailability, Long> {

    @Query("SELECT i FROM InstructorAvailability i " +
            "WHERE i.instructorId = :instructorId " +
            "AND i.startTime <= :reqStart " +
            "AND i.endTime >= :reqEnd " +
            "AND i.isLocked = false")
    List<InstructorAvailability> findAvailableSlots(
            @Param("instructorId") Long instructorId,
            @Param("reqStart") LocalDateTime reqStart,
            @Param("reqEnd") LocalDateTime reqEnd
    );

    @Query(value = """
        SELECT a.* FROM instructor_availabilities a 
        WHERE a.instructor_id = :instructorId 
        AND (a.is_locked = false OR a.is_locked IS NULL)
        AND NOT EXISTS (
            SELECT 1 FROM class_schedules s
            LEFT JOIN classes c ON s.class_id = c.id
            WHERE (s.instructor_id = a.instructor_id OR c.instructor_id = a.instructor_id)
            AND (s.is_cancelled = false OR s.is_cancelled IS NULL)
            AND s.start_time < a.end_time AND s.end_time > a.start_time
        )
    """, nativeQuery = true)
    List<InstructorAvailability> findByInstructorId(@Param("instructorId") Long instructorId);

    @Query(value = """
        SELECT a.* FROM instructor_availabilities a 
        WHERE (a.is_locked = false OR a.is_locked IS NULL) 
        AND a.start_time < :to AND a.end_time > :from
        AND NOT EXISTS (
            SELECT 1 FROM class_schedules s
            LEFT JOIN classes c ON s.class_id = c.id
            WHERE (s.instructor_id = a.instructor_id OR c.instructor_id = a.instructor_id)
            AND (s.is_cancelled = false OR s.is_cancelled IS NULL)
            AND s.start_time < a.end_time AND s.end_time > a.start_time
        )
    """, nativeQuery = true)
    List<InstructorAvailability> findAllFreeSlotsInRange(
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to
    );

    @Query("SELECT a FROM InstructorAvailability a " +
            "WHERE a.instructorId = :instructorId " +
            "AND a.isLocked = true " +
            "AND (a.startTime < :endTime AND a.endTime > :startTime)")
    List<InstructorAvailability> findLockedSlots(
            @Param("instructorId") Long instructorId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );

    @Query("SELECT ia FROM InstructorAvailability ia " +
            "WHERE ia.instructorId = :instructorId " +
            "AND ia.endTime > :now " +
            "ORDER BY ia.startTime ASC")
    List<InstructorAvailability> findFutureAvailabilities(
            @Param("instructorId") Long instructorId,
            @Param("now") LocalDateTime now
    );

    // ... (Giữ nguyên hàm findFutureAvailabilities cũ)

    // Bổ sung hàm kiểm tra xem có bị trùng lịch không
    @Query("SELECT COUNT(ia) FROM InstructorAvailability ia " +
            "WHERE ia.instructorId = :instructorId " +
            "AND ia.startTime < :endTime AND ia.endTime > :startTime")
    long countOverlappingSlots(
            @Param("instructorId") Long instructorId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );

    @Modifying
    @Query("DELETE FROM InstructorAvailability i " +
            "WHERE i.instructorId = :instructorId " +
            "AND (i.isLocked = false OR i.isLocked IS NULL) " +
            "AND i.startTime >= :startTime " +
            "AND i.startTime <= :endTime")
    void deleteByInstructorIdAndIsLockedFalseAndStartTimeBetween(
            @Param("instructorId") Long instructorId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );

    // 🔥 BỔ SUNG: Dọn dẹp toàn bộ lịch rảnh đã trôi qua trong quá khứ
    @Modifying
    @Query("DELETE FROM InstructorAvailability i WHERE i.endTime < :now")
    int deletePastAvailabilities(@Param("now") LocalDateTime now);
}