package org.example.goalinproject.repository;

import org.example.goalinproject.entity.AffiliateQuizQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface AffiliateQuizQuestionRepository extends JpaRepository<AffiliateQuizQuestion, Long> {
    List<AffiliateQuizQuestion> findByQuizId(Long quizId);
}
