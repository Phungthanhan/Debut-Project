package org.example.goalinproject.repository;

import org.example.goalinproject.entity.CoachingRefundRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CoachingRefundRuleRepository extends JpaRepository<CoachingRefundRule, Long> {
    Optional<CoachingRefundRule> findByRuleCodeAndIsActiveTrue(String ruleCode);
}