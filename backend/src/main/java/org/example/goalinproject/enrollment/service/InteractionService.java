package org.example.goalinproject.enrollment.service;

import org.example.goalinproject.class_service_management.dto.request.SurveySubmitRequest;
import org.example.goalinproject.class_service_management.dto.response.FeedbackDetailResponse;
import org.example.goalinproject.class_service_management.dto.response.FeedbackQuestionResponse;
import org.example.goalinproject.enrollment.dto.request.FeedbackDataResponse;
import org.example.goalinproject.entity.PaymentTransaction;

import java.util.List;

public interface InteractionService {

    FeedbackDetailResponse getSavedRating(Long classId, String targetType);
    void submitSurvey(SurveySubmitRequest request);
    FeedbackDataResponse getFeedbackDataForStudent(Long classId, String targetType);
}
