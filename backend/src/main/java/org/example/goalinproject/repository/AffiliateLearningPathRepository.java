package org.example.goalinproject.repository;

import org.example.goalinproject.entity.AffiliateLearningPath;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AffiliateLearningPathRepository extends JpaRepository<AffiliateLearningPath, Long> {
    Optional<AffiliateLearningPath> findByIsDefaultForAffiliateTrue();
}