package org.example.goalinproject.repository;

import org.example.goalinproject.entity.AffiliateQuizAttempt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AffiliateQuizAttemptRepository extends JpaRepository<AffiliateQuizAttempt, Long> {
}
