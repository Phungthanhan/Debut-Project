package org.example.goalinproject.repository;

import org.example.goalinproject.entity.DiscScoringRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DiscScoringRuleRepository extends JpaRepository<DiscScoringRule, Long> {
    List<DiscScoringRule> findAllByDiscTestId(Long discTestId);

    List<DiscScoringRule> findAllByDiscTestIdAndIsActiveTrue(Long discTestId);
}
