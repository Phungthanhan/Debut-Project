package org.example.goalinproject.repository;

import org.example.goalinproject.entity.CoachingGroupActivityLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CoachingGroupActivityLogRepository extends JpaRepository<CoachingGroupActivityLog, Long> {
    List<CoachingGroupActivityLog> findByClassIdOrderByCreatedAtDesc(Long classId);
}
