package org.example.goalinproject.lms.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.annotation.CurrentUser;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.entity.User;
import org.example.goalinproject.lms.dto.request.SubmitQuizRequest;
import org.example.goalinproject.lms.dto.response.AffiliateCourseListResponse;
import org.example.goalinproject.lms.dto.response.LessonProgressResponse;
import org.example.goalinproject.lms.dto.response.QuizStartResponse;
import org.example.goalinproject.lms.dto.response.SubmitQuizResponse;
import org.example.goalinproject.lms.service.AffiliateLmsService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/lms") // Đã đổi gốc URL để chứa được cả /courses và /lessons
@RequiredArgsConstructor
public class AffiliateLmsController {

    private final AffiliateLmsService lmsService;

    // =========================================================
    // API 3.6: Danh sách Khóa học & Tiến độ (Code cũ)
    // =========================================================
    @GetMapping("/courses")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<List<AffiliateCourseListResponse>> getMyCourses(@CurrentUser User user) {
        return ApiResponse.<List<AffiliateCourseListResponse>>builder()
                .code(1000)
                .message("Success")
                .result(lmsService.getCoursesForAffiliate(user.getId()))
                .build();
    }

    // =========================================================
    // API 3.7: Xem chi tiết & tiến độ bài giảng
    // =========================================================
    @GetMapping("/courses/{id}/lessons")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<List<LessonProgressResponse>> getLessonProgress(
            @PathVariable("id") Long courseId,
            @CurrentUser User user) {

        return ApiResponse.<List<LessonProgressResponse>>builder()
                .code(1000)
                .message("Success")
                .result(lmsService.getLessonProgressByCourse(courseId, user.getId()))
                .build();
    }

    // =========================================================
    // API 3.8: Đánh dấu hoàn thành bài giảng
    // =========================================================
    @PostMapping("/lessons/{id}/complete")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<Void> markLessonCompleted(
            @PathVariable("id") Long lessonId,
            @CurrentUser User user) {

        lmsService.markLessonCompleted(lessonId, user.getId());

        return ApiResponse.<Void>builder()
                .code(1000)
                .message("Đã lưu tiến độ")
                .build();
    }

    // =========================================================
    // API 3.9: Bắt đầu làm Quiz
    // =========================================================
    @GetMapping("/courses/{id}/quiz/start")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<QuizStartResponse> startQuiz(@PathVariable("id") Long courseId) {
        return ApiResponse.<QuizStartResponse>builder()
                .code(1000)
                .message("Success")
                .result(lmsService.startQuiz(courseId))
                .build();
    }

    // =========================================================
    // API 3.10: Nộp bài Quiz
    // =========================================================
    @PostMapping("/quizzes/{id}/submit")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<SubmitQuizResponse> submitQuiz(
            @PathVariable("id") Long quizId,
            @Valid @RequestBody SubmitQuizRequest request,
            @CurrentUser User user) {

        return ApiResponse.<SubmitQuizResponse>builder()
                .code(1000)
                .message("Đã nộp bài thành công")
                .result(lmsService.submitQuiz(quizId, request, user.getId()))
                .build();
    }
}