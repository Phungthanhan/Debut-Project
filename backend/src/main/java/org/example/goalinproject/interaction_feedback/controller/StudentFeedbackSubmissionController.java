package org.example.goalinproject.interaction_feedback.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.class_service_management.dto.request.SurveySubmitRequest;
import org.example.goalinproject.class_service_management.service.FeedbackService;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.entity.FeedbackResponse;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/feedback-answers") // 👈 Đường dẫn khớp với Frontend
@RequiredArgsConstructor
public class StudentFeedbackSubmissionController {
    private final FeedbackService feedbackService;

    // API nhận đánh giá
    @PostMapping("/submit")
    public ApiResponse<Void> submitSurvey(@RequestBody SurveySubmitRequest request) {

        feedbackService.submitSurvey(request);

        return ApiResponse.<Void>builder()
                .message("Gửi đánh giá thành công")
                .build();
    }
    @GetMapping("/class/{classId}/my-response")
    public ApiResponse<FeedbackResponse> getMyResponse(@PathVariable Long classId) {
        // Gọi đến service để lấy dữ liệu
        return ApiResponse.<FeedbackResponse>builder()
                .result(feedbackService.getSavedRating(classId))
                .build();
    }
}
