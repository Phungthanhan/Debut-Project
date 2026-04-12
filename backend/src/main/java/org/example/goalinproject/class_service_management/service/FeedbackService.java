package org.example.goalinproject.class_service_management.service;

import org.example.goalinproject.class_service_management.dto.request.FeedbackFormRequest;
import org.example.goalinproject.class_service_management.dto.request.FeedbackQuestionRequest;
import org.example.goalinproject.class_service_management.dto.request.SurveySubmitRequest;
import org.example.goalinproject.class_service_management.dto.response.FeedbackDashboardResponse;
import org.example.goalinproject.class_service_management.dto.response.PageResponse;
import org.example.goalinproject.entity.FeedbackForm;
import org.example.goalinproject.entity.FeedbackFormQuestion;
import org.example.goalinproject.entity.FeedbackResponse;

import java.util.List;

public interface FeedbackService {
    //Form
// Thêm tham số String sort vào cuối
    PageResponse<FeedbackForm> getAllForms(int page, int size, String search, Boolean isActive, String appliesTo, String sort);    FeedbackForm createForm(FeedbackFormRequest request);
    FeedbackForm getFormDetail(Long id);
    FeedbackForm updateForm(Long id, FeedbackFormRequest request);
    void publishForm(Long id);
    void archiveForm(Long id);
    FeedbackForm cloneForm(Long formId);
    FeedbackDashboardResponse getDashboardStats();

    // Question
    List<FeedbackFormQuestion> getQuestionsByForm(Long formId, Integer version);
    FeedbackFormQuestion addQuestion(Long formId, FeedbackQuestionRequest request);
    FeedbackFormQuestion updateQuestion(Long questionId, FeedbackQuestionRequest request);
    void deleteQuestion(Long questionId);
    List<FeedbackFormQuestion> getQuestionsByClassId(Long classId);
    void submitSurvey(SurveySubmitRequest request);
    FeedbackResponse getSavedRating(Long classId);
}
