package org.example.goalinproject.class_service_management.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.class_service_management.dto.response.FeedbackDetailResponse;
import org.example.goalinproject.class_service_management.dto.response.FeedbackResultResponse;
import org.example.goalinproject.class_service_management.dto.response.PageResponse;
import org.example.goalinproject.class_service_management.service.FeedbackResultService;
import org.example.goalinproject.common.constant.CoachingPermissions;
import org.example.goalinproject.common.constant.FeedbackPermissions;
import org.example.goalinproject.common.response.ApiResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;

import java.util.List;

import static java.util.stream.DoubleStream.builder;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminFeedbackResultController {
    private final FeedbackResultService feedbackResultService;

    @GetMapping("/classes/{id}/feedbacks")
    @PreAuthorize("hasAuthority('" + FeedbackPermissions.FEEDBACK_RESULT_VIEW + "')")
    public ApiResponse<PageResponse<FeedbackResultResponse>> getClassFeedbacks(
            @PathVariable Long id,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestParam(required = false) String searchStudent
    ) {
        return ApiResponse.<PageResponse<FeedbackResultResponse>>builder()
                .result(feedbackResultService.getFeedbacksByClass(id, page, size, sortDir, searchStudent))
                .build();
    }

    // 2. Danh sách feedback của giảng viên (Đã cập nhật Phân trang & Bộ lọc)
    @GetMapping("/instructors/{id}/feedbacks")
    @PreAuthorize("hasAuthority('" + FeedbackPermissions.FEEDBACK_RESULT_VIEW + "')")
    public ApiResponse<PageResponse<FeedbackResultResponse>> getInstructorFeedbacks(
            @PathVariable Long id,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestParam(required = false) String searchStudent
    ) {
        return ApiResponse.<PageResponse<FeedbackResultResponse>>builder()
                .result(feedbackResultService.getFeedbacksByInstructor(id, page, size, sortDir, searchStudent))
                .build();
    }

    // 3. Chi tiết 1 bài feedback cụ thể (Giữ nguyên vì không cần phân trang)
    @GetMapping("/feedbacks/{id}")
    @PreAuthorize("hasAuthority('" + FeedbackPermissions.FEEDBACK_RESULT_VIEW + "')")
    public ApiResponse<FeedbackDetailResponse> getFeedbackDetail(@PathVariable Long id) {
        return ApiResponse.<FeedbackDetailResponse>builder()
                .result(feedbackResultService.getFeedbackDetail(id))
                .build();
    }
}
