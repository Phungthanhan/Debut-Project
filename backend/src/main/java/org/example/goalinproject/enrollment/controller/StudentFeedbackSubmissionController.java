package org.example.goalinproject.enrollment.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.class_service_management.dto.request.SurveySubmitRequest;
import org.example.goalinproject.class_service_management.dto.response.FeedbackDetailResponse;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.enrollment.service.InteractionService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/feedback-answers") // 👈 Đường dẫn khớp với Frontend
@RequiredArgsConstructor
public class StudentFeedbackSubmissionController {
    private final InteractionService interactionService;

    @PostMapping("/submit")
    public ApiResponse<Void> submitSurvey(@RequestBody SurveySubmitRequest request) {
        // InteractionService đã có logic rẽ nhánh COACHING/CLASS
        interactionService.submitSurvey(request);
        return ApiResponse.<Void>builder().message("Gửi đánh giá thành công").build();
    }

    @GetMapping("/class/{classId}/my-response")
    public ApiResponse<FeedbackDetailResponse> getMyResponse(
            @PathVariable Long classId,
            @RequestParam(required = false, defaultValue = "CLASS") String type
    ) {
        // Dùng InteractionService để lấy dữ liệu format đẹp (DTO) thay vì Entity thô
        return ApiResponse.<FeedbackDetailResponse>builder()
                .result(interactionService.getSavedRating(classId, type))
                .build();
    }
}
