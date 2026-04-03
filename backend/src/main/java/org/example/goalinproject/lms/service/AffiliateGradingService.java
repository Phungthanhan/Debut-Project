package org.example.goalinproject.lms.service;

import org.example.goalinproject.lms.dto.request.SubmitGradeRequest;
import org.example.goalinproject.lms.dto.response.GradingDetailResponse;
import org.example.goalinproject.entity.AffiliateQuizAttempt;
import java.util.List;

public interface AffiliateGradingService {
    List<AffiliateQuizAttempt> getPendingAttempts();
    GradingDetailResponse getAttemptDetailForGrading(Long attemptId);
    void submitGrade(Long attemptId, SubmitGradeRequest request);
}