package org.example.goalinproject.repository;

import org.example.goalinproject.entity.SurveyQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SurveyQuestionRepository extends JpaRepository<SurveyQuestion, Long> {
    // Sẽ dùng cho hàm GET ở bài sau
    List<SurveyQuestion> findBySurveyIdOrderByOrderIndexAsc(Long surveyId);

}