package org.example.goalinproject.lms.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.constant.LmsPermissions;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.entity.AffiliateQuizAttempt;
import org.example.goalinproject.lms.dto.request.SubmitGradeRequest;
import org.example.goalinproject.lms.dto.response.GradingDetailResponse;
import org.example.goalinproject.lms.service.AffiliateGradingService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/lms/grading")
@RequiredArgsConstructor
public class AffiliateGradingAdminController {

    private final AffiliateGradingService gradingService;

    // API 1: Lấy danh sách các bài đang chờ chấm
    @GetMapping("/pending")
    @PreAuthorize("hasAuthority('" + LmsPermissions.LMS_COURSE_VIEW + "')") // Điều chỉnh quyền phù hợp
    public ApiResponse<List<AffiliateQuizAttempt>> getPendingAttempts() {
        return ApiResponse.<List<AffiliateQuizAttempt>>builder()
                .code(1000)
                .message("Thành công")
                .result(gradingService.getPendingAttempts())
                .build();
    }

    // API 2: Xem chi tiết bài làm để chấm
    @GetMapping("/{attemptId}")
    @PreAuthorize("hasAuthority('" + LmsPermissions.LMS_COURSE_VIEW + "')")
    public ApiResponse<GradingDetailResponse> getAttemptDetail(@PathVariable Long attemptId) {
        return ApiResponse.<GradingDetailResponse>builder()
                .code(1000)
                .message("Thành công")
                .result(gradingService.getAttemptDetailForGrading(attemptId))
                .build();
    }

    // API 3: Nộp điểm và chốt kết quả
    @PostMapping("/{attemptId}")
    @PreAuthorize("hasAuthority('" + LmsPermissions.LMS_COURSE_UPDATE + "')")
    public ApiResponse<Void> submitGrade(@PathVariable Long attemptId, @RequestBody SubmitGradeRequest request) {
        gradingService.submitGrade(attemptId, request);
        return ApiResponse.<Void>builder()
                .code(1000)
                .message("Chấm điểm thành công")
                .build();
    }
}