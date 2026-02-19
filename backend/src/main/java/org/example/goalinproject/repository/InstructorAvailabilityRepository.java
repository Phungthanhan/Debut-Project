package org.example.goalinproject.repository;

import org.example.goalinproject.entity.InstructorAvailability;
import org.springframework.data.jpa.repository.JpaRepository;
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
            "AND i.isLocked = false") // Nhớ check xem slot này đã bị khóa chưa
    List<InstructorAvailability> findAvailableSlots(
            @Param("instructorId") Long instructorId,
            @Param("reqStart") LocalDateTime reqStart,
            @Param("reqEnd") LocalDateTime reqEnd
    );
    List<InstructorAvailability> findByInstructorId(Long instructorId);


    @Query("SELECT a FROM InstructorAvailability a " +
            "WHERE a.isLocked = false " +
            "AND a.startTime < :to AND a.endTime > :from")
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
}
