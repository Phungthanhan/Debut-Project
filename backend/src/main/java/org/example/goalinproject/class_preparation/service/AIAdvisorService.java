package org.example.goalinproject.class_preparation.service;

import org.example.goalinproject.class_preparation.dto.request.AIAdvisorRequest;
import org.example.goalinproject.class_preparation.dto.response.AIAdvisorResponse;
import org.example.goalinproject.class_preparation.dto.response.ClassInsightResponse;

public interface AIAdvisorService {
    AIAdvisorResponse getAdvice(Long classId, Long coachingSessionId, ClassInsightResponse insights, AIAdvisorRequest request);
}
