package org.example.goalinproject.disc.admin.service;

import org.example.goalinproject.disc.admin.dto.request.CreateSurveyQuestionRequest;
import org.example.goalinproject.disc.admin.dto.request.CreateSurveyRequest;
import org.example.goalinproject.disc.admin.dto.response.SurveyQuestionResponse;
import org.example.goalinproject.disc.admin.dto.response.SurveyResponse;

import java.util.List;

public interface SurveyAdminService {

    SurveyResponse createSurvey(Long currentUserId, CreateSurveyRequest request);

    List<SurveyResponse> getAllSurveys();

    SurveyQuestionResponse addQuestionToSurvey(Long currentUserId, Long surveyId, CreateSurveyQuestionRequest request);

    List<SurveyQuestionResponse> getSurveyQuestions(Long surveyId);

    SurveyQuestionResponse updateQuestion(Long userId, Long surveyId, Long questionId, CreateSurveyQuestionRequest request);

    void deleteQuestion(Long surveyId, Long questionId);

    // [THÊM MỚI] Hàm cập nhật trạng thái bật/tắt của Survey
    void updateSurveyStatus(Long surveyId, Boolean isActive);
}