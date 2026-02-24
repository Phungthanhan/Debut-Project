package org.example.goalinproject.class_service_management.service;

import org.example.goalinproject.class_service_management.dto.response.FeedbackDetailResponse;
import org.example.goalinproject.class_service_management.dto.response.FeedbackResultResponse;

import java.util.List;

public interface FeedbackResultService {
    List<FeedbackResultResponse> getFeedbacksByClass(Long classId);

    List<FeedbackResultResponse> getFeedbacksByInstructor(Long instructorId);

    FeedbackDetailResponse getFeedbackDetail(Long id);
}
