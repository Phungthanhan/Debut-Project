package org.example.goalinproject.repository;

import org.example.goalinproject.entity.CoachingSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CoachingRepository extends JpaRepository<CoachingSession, Long> {
}
