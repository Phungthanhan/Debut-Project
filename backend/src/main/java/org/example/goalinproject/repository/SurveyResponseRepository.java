package org.example.goalinproject.repository;

import org.example.goalinproject.entity.SurveyResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SurveyResponseRepository extends JpaRepository<SurveyResponse, Long> {
    Optional<SurveyResponse> findTopByStudentIdAndSurveyIdOrderBySubmittedAtDesc(Long studentId, Long surveyId);

    Optional<SurveyResponse> findByDiscAttemptId(Long discAttemptId);

    boolean existsBySurveyIdAndStudentId(Long surveyId, Long studentId);
}
