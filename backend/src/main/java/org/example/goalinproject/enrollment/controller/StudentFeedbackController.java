package org.example.goalinproject.enrollment.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.class_service_management.service.FeedbackService;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.enrollment.dto.request.FeedbackDataResponse;
import org.example.goalinproject.enrollment.service.InteractionService;
import org.example.goalinproject.entity.FeedbackFormQuestion;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/feedback-questions")
@RequiredArgsConstructor
public class StudentFeedbackController {
    private final InteractionService feedbackService;

    @GetMapping("/class/{classId}")
    public ApiResponse<FeedbackDataResponse> getQuestionsByClass(
            @PathVariable Long classId,
            @RequestParam(required = false, defaultValue = "CLASS") String type // 🔥 THÊM DÒNG NÀY
    ) {
        // Truyền type xuống Service
        FeedbackDataResponse data = feedbackService.getFeedbackDataForStudent(classId, type);
        return ApiResponse.<FeedbackDataResponse>builder().result(data).build();
    }
}
