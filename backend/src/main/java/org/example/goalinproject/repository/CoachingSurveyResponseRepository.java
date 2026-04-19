package org.example.goalinproject.repository;

import org.example.goalinproject.entity.CoachingSurveyResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CoachingSurveyResponseRepository extends JpaRepository<CoachingSurveyResponse, Long> {
    List<CoachingSurveyResponse> findBySurveyId(Long surveyId);
}