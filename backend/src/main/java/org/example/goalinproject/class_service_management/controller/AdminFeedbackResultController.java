package org.example.goalinproject.class_service_management.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.class_service_management.dto.response.FeedbackDetailResponse;
import org.example.goalinproject.class_service_management.dto.response.FeedbackResultResponse;
import org.example.goalinproject.class_service_management.service.FeedbackResultService;
import org.example.goalinproject.common.constant.CoachingPermissions;
import org.example.goalinproject.common.constant.FeedbackPermissions;
import org.example.goalinproject.common.response.ApiResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

import java.util.List;

import static java.util.stream.DoubleStream.builder;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminFeedbackResultController {
    private final FeedbackResultService feedbackResultService;

    // 1. Danh sách feedback của lớp
    @GetMapping("/classes/{id}/feedbacks")
    @PreAuthorize("hasAuthority('" + FeedbackPermissions.FEEDBACK_RESULT_VIEW + "')")
    public ApiResponse<List<FeedbackResultResponse>> getClassFeedbacks(@PathVariable Long id) {
        return ApiResponse.<List<FeedbackResultResponse>>builder()
                .result(feedbackResultService.getFeedbacksByClass(id))
                .build();
    }

    // 2. Danh sách feedback của giảng viên
    @GetMapping("/instructors/{id}/feedbacks")
    @PreAuthorize("hasAuthority('" + FeedbackPermissions.FEEDBACK_RESULT_VIEW + "')")
    public ApiResponse<List<FeedbackResultResponse>> getInstructorFeedbacks(@PathVariable Long id) {
        return ApiResponse.<List<FeedbackResultResponse>>builder()
                .result(feedbackResultService.getFeedbacksByInstructor(id))
                .build();
    }

    // 3. Chi tiết 1 bài feedback cụ thể
    @GetMapping("/feedbacks/{id}")
    @PreAuthorize("hasAuthority('" + FeedbackPermissions.FEEDBACK_RESULT_VIEW + "')")
    public ApiResponse<FeedbackDetailResponse> getFeedbackDetail(@PathVariable Long id) { // 👈 Đổi kiểu trả về
        return ApiResponse.<FeedbackDetailResponse>builder()
                .result(feedbackResultService.getFeedbackDetail(id))
                .build();
    }
}
