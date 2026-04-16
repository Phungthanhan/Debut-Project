package org.example.goalinproject.repository;

import org.example.goalinproject.entity.ClassPreparationLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ClassPreparationLogRepository extends JpaRepository<ClassPreparationLog, Long> {

    // Tìm log cache cho Class
    Optional<ClassPreparationLog> findByClassIdAndDataChecksum(Long classId, String dataChecksum);

    // Tìm log cache cho Coaching Session
    Optional<ClassPreparationLog> findByCoachingSessionIdAndDataChecksum(Long coachingSessionId, String dataChecksum);

    Optional<ClassPreparationLog> findFirstByClassIdAndDataChecksumOrderByGeneratedAtDesc(Long classId, String dataChecksum);

    Optional<ClassPreparationLog> findFirstByCoachingSessionIdAndDataChecksumOrderByGeneratedAtDesc(Long coachingSessionId, String dataChecksum);
}