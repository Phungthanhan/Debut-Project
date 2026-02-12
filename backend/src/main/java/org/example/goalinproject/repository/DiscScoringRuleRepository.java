package org.example.goalinproject.repository;

import org.example.goalinproject.entity.DiscScoringRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DiscScoringRuleRepository extends JpaRepository<DiscScoringRule, Long> {
    List<DiscScoringRule> findAllByDiscTestId(Long discTestId);

    List<DiscScoringRule> findAllByDiscTestIdOrderByIdAsc(Long templateId);

    List<DiscScoringRule> findAllByDiscTestIdAndIsActiveTrue(Long discTestId);
<<<<<<< HEAD

    @Query("SELECT MAX(r.version) FROM DiscScoringRule r WHERE r.discTest.id = :testId")
    Integer findMaxVersionByTestId(@Param("testId") Long testId);

    DiscScoringRule findTopByDiscTestIdAndIsActiveTrue(Long discTestId);
}
=======
}
>>>>>>> origin/feature/enrollment
