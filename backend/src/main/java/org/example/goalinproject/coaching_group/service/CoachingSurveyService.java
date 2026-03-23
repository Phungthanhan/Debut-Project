package org.example.goalinproject.coaching_group.service;

import org.example.goalinproject.coaching_group.dto.request.SubmitSurveyRequest;
import org.example.goalinproject.coaching_group.dto.response.PendingSurveyResponse;
import org.example.goalinproject.coaching_group.dto.response.SubmitSurveyResponse;

public interface CoachingSurveyService {
    PendingSurveyResponse getPendingSurvey(Long userId);
    SubmitSurveyResponse submitSurvey(Long userId, Long surveyId, SubmitSurveyRequest request);
}
