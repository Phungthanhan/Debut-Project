package org.example.goalinproject.repository;

import org.example.goalinproject.entity.GroupCoachingSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface GroupCoachingSessionRepository extends JpaRepository<GroupCoachingSession, Long> {

    long countByClassId(Long classId);
    long countByClassIdAndEndTimeBefore(Long classId, LocalDateTime time);

    List<GroupCoachingSession> findByClassIdOrderBySessionNumberAsc(Long classId);

}
