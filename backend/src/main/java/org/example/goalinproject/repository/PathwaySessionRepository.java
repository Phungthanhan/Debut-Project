package org.example.goalinproject.repository;

import org.example.goalinproject.entity.PathwaySession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PathwaySessionRepository extends JpaRepository<PathwaySession, Long> {
    List<PathwaySession> findByPathwayIdOrderBySessionIndexAsc(Long pathwayId);
    Optional<PathwaySession> findByPathwayIdAndSessionIndex(Long pathwayId, int sessionIndex);
}
