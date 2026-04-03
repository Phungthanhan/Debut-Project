package org.example.goalinproject.repository;

import org.example.goalinproject.entity.AffiliateQuizEssayAnswer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AffiliateQuizEssayAnswerRepository extends JpaRepository<AffiliateQuizEssayAnswer, Long> {
    List<AffiliateQuizEssayAnswer> findByAttemptId(Long attemptId);

}