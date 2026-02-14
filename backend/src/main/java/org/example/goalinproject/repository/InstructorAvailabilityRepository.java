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
}
