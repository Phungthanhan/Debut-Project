package org.example.goalinproject.coaching_group.service;

import org.example.goalinproject.coaching_group.dto.request.ConfigureSurveyRulesRequest;
import org.example.goalinproject.coaching_group.dto.request.CreateSurveyRequest;
import org.example.goalinproject.coaching_group.dto.response.SurveyAnalyticsResponse;
import org.example.goalinproject.entity.CoachingSurvey;

import java.util.List;

public interface AdminSurveyManagementService {
    Boolean configureSurveyRules(Long surveyId, ConfigureSurveyRulesRequest request);
    Boolean createFullSurvey(CreateSurveyRequest request);
    List<CoachingSurvey> getAllSurveys();
    CreateSurveyRequest getSurveyDetail(Long surveyId);
    Boolean deleteSurvey(Long surveyId);
    Boolean updateFullSurvey(Long surveyId, CreateSurveyRequest request);
    SurveyAnalyticsResponse getSurveyAnalytics(Long surveyId);
}
