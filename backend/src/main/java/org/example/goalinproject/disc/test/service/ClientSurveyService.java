package org.example.goalinproject.disc.test.service;

import org.example.goalinproject.disc.test.dto.request.SubmitSurveyRequest;
import org.example.goalinproject.disc.test.dto.response.ClientSurveyResponse;
import org.example.goalinproject.disc.test.dto.response.SurveySubmitResponse;

public interface ClientSurveyService {
    ClientSurveyResponse getSurveyDetail(Long surveyId);

    // Thêm hàm nộp bài
    SurveySubmitResponse submitSurvey(Long userId, Long surveyId, Long discAttemptId, SubmitSurveyRequest request);


}
