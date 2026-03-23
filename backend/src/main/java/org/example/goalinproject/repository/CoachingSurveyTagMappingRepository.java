package org.example.goalinproject.repository;

import org.example.goalinproject.entity.CoachingSurveyTagMapping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CoachingSurveyTagMappingRepository extends JpaRepository<CoachingSurveyTagMapping, Long> {
    List<CoachingSurveyTagMapping> findBySurveyIdAndQuestionIdAndOptionId(Long surveyId, Long questionId, String optionId);
    @Modifying
    @Query("DELETE FROM CoachingSurveyTagMapping m WHERE m.surveyId = :surveyId")
    void deleteBySurveyId(Long surveyId);

    List<CoachingSurveyTagMapping> findBySurveyId(Long surveyId);
}
