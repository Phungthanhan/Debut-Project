package org.example.goalinproject.interaction_feedback.service;

import org.example.goalinproject.class_service_management.dto.request.SurveySubmitRequest;
import org.example.goalinproject.class_service_management.dto.response.FeedbackDetailResponse;
import org.example.goalinproject.class_service_management.dto.response.FeedbackQuestionResponse;
import org.example.goalinproject.entity.PaymentTransaction;

import java.util.List;

public interface InteractionService {
    FeedbackDetailResponse getSavedRating(Long classId);
    void submitSurvey(SurveySubmitRequest request);
    List<FeedbackQuestionResponse> getFeedbackQuestionsByClass(Long classId);
    List<PaymentTransaction> getMyTransactions();
}
