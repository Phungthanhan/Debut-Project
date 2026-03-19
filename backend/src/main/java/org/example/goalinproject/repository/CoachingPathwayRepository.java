package org.example.goalinproject.repository;

import org.example.goalinproject.entity.CoachingPathway;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CoachingPathwayRepository extends JpaRepository<CoachingPathway, Long> {
    List<CoachingPathway> findByIsActiveTrue();
}
