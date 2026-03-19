package org.example.goalinproject.repository;

import org.example.goalinproject.entity.CoachingSurveyQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CoachingSurveyQuestionRepository extends JpaRepository<CoachingSurveyQuestion, Long> {
    List<CoachingSurveyQuestion> findBySurveyIdOrderByOrderIndexAsc(Long surveyId);
    void deleteBySurveyId(Long surveyId);
}
