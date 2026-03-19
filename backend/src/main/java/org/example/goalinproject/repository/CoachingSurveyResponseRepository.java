package org.example.goalinproject.repository;

import org.example.goalinproject.entity.CoachingSurveyResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CoachingSurveyResponseRepository extends JpaRepository<CoachingSurveyResponse, Long> {
}