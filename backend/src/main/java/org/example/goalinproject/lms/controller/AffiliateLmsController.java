package org.example.goalinproject.lms.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.annotation.CurrentUser;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.entity.User;
import org.example.goalinproject.lms.dto.request.SubmitQuizRequest;
import org.example.goalinproject.lms.dto.response.*;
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
    // 🌟 ĐÃ SỬA: Đổi List<LessonProgressResponse> thành CourseProgressDetailResponse
    public ApiResponse<CourseProgressDetailResponse> getLessonProgress(
            @PathVariable("id") Long courseId,
            @CurrentUser User user) {

        // 🌟 ĐÃ SỬA: Đổi kiểu Generic của ApiResponse cho khớp
        return ApiResponse.<CourseProgressDetailResponse>builder()
                .code(1000)
                .message("Success")
                .result(lmsService.getLessonProgressByCourse(courseId, user.getId()))
                .build();
    }

    @DeleteMapping("/courses/{id}")
    @PreAuthorize("hasAuthority('...')") // Thay bằng quyền của bạn
    public ApiResponse<String> deleteCourse(@PathVariable Long id) {
        lmsService.deleteCourse(id);
        return ApiResponse.<String>builder()
                .code(1000)
                .message("Đã xóa khóa học thành công")
                .result("OK")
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
    public ApiResponse<QuizStartResponse> startQuiz(@PathVariable("id") Long courseId, @CurrentUser User user) { // 🔥 THÊM @CurrentUser
        return ApiResponse.<QuizStartResponse>builder()
                .code(1000)
                .message("Success")
                // 🔥 ĐÃ SỬA: Truyền thêm user.getId() xuống Service
                .result(lmsService.startQuiz(courseId, user.getId()))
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

    // =========================================================
    // API 3.8.1: Ping tiến độ bài giảng (Mỗi 10s)
    // =========================================================
    @PostMapping("/lessons/{id}/ping")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<Void> pingLessonProgress(
            @PathVariable("id") Long lessonId,
            @RequestBody org.example.goalinproject.lms.dto.request.PingProgressRequest request,
            @CurrentUser User user) {

        lmsService.pingLessonProgress(lessonId, request, user.getId());

        return ApiResponse.<Void>builder()
                .code(1000)
                .message("Đã cập nhật thời gian xem")
                .build();
    }

    // =========================================================
    // API 3.11: Dashboard Cá nhân (Gom số liệu)
    // =========================================================
    @GetMapping("/dashboard")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<AffiliateDashboardResponse> getDashboard(@CurrentUser User user) {
        return ApiResponse.<AffiliateDashboardResponse>builder()
                .code(1000)
                .message("Success")
                .result(lmsService.getPersonalDashboard(user.getId()))
                .build();
    }

    @GetMapping("/my-paths") // Đổi URL thành số nhiều cho chuẩn RESTful (tùy chọn)
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<List<MyLearningPathResponse>> getMyLearningPaths(@CurrentUser User user) {

        // Gọi đúng hàm trả về List từ Service
        List<MyLearningPathResponse> response = lmsService.getMyLearningPaths(user.getId());

        return ApiResponse.<List<MyLearningPathResponse>>builder()
                .code(1000)
                .message("Lấy danh sách lộ trình thành công")
                .result(response) // Truyền List vào result
                .build();
    }

    // =========================================================
    // API 3.10.1: Lưu nháp (Auto-save) - Chống rớt mạng
    // =========================================================
    @PostMapping("/quizzes/{id}/draft")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<Void> saveQuizDraft(
            @PathVariable("id") Long quizId,
            @RequestBody Object payload) {
        // Hiện tại chỉ cần trả về HTTP 200 OK để Frontend không báo lỗi 404.
        // Frontend đã tự bảo vệ bằng LocalStorage rất tốt rồi.
        return ApiResponse.<Void>builder().code(1000).message("Đã lưu nháp").build();
    }

    // =========================================================
    // API 3.10.2: Hủy bài thi (Thoát ngang)
    // =========================================================
    @PostMapping("/quizzes/{id}/cancel")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<Void> cancelQuizAttempt(
            @PathVariable("id") Long quizId,
            @CurrentUser User user) {

        lmsService.cancelQuizAttempt(quizId, user.getId());

        return ApiResponse.<Void>builder()
                .code(1000)
                .message("Đã hủy bài thi")
                .build();
    }

    // =========================================================
    // API 3.12: XEM LẠI BÀI THI & FEEDBACK CHUYÊN GIA
    // =========================================================
    @GetMapping("/courses/{id}/quiz/review")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<QuizReviewResponse> getQuizReviewDetail(
            @PathVariable("id") Long courseId,
            @CurrentUser User user) {

        return ApiResponse.<QuizReviewResponse>builder()
                .code(1000)
                .message("Lấy dữ liệu bài thi gốc thành công")
                .result(lmsService.getQuizReviewDetail(courseId, user.getId()))
                .build();
    }
}