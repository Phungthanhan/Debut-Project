package org.example.goalinproject.class_service_management.service;

import org.example.goalinproject.class_service_management.dto.response.FeedbackDetailResponse;
import org.example.goalinproject.class_service_management.dto.response.FeedbackResultResponse;
import org.example.goalinproject.class_service_management.dto.response.PageResponse;

import java.util.List;

public interface FeedbackResultService {
    PageResponse<FeedbackResultResponse> getFeedbacksByClass(Long classId, int page, int size, String sortDir, String searchStudent);

    PageResponse<FeedbackResultResponse> getFeedbacksByInstructor(Long instructorId, int page, int size, String sortDir, String searchStudent);

    FeedbackDetailResponse getFeedbackDetail(Long id);
}
