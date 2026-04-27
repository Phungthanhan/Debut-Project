package org.example.goalinproject.lms.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.constant.LmsPermissions;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.lms.dto.request.CommentRequest;
import org.example.goalinproject.lms.dto.response.AdminCommentResponse;
import org.example.goalinproject.lms.dto.response.AdminCourseQAResponse;
import org.example.goalinproject.lms.dto.response.CommentResponse;
import org.example.goalinproject.lms.service.LessonCommentService;
import org.example.goalinproject.repository.UserRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/lms/qa") // Đã bỏ /api/v1 vì bác cấu hình context-path rồi
@RequiredArgsConstructor
public class LessonCommentAdminController {

    private final LessonCommentService commentService;
    private final UserRepository userRepository;

    // =========================================================
    // API 1. Lấy danh sách Khóa học & Số câu hỏi chờ (Màn hình 1)
    // =========================================================
    @GetMapping("/courses")
    @PreAuthorize("hasAuthority('" + LmsPermissions.LMS_QA_MANAGE + "')")
    public ApiResponse<List<AdminCourseQAResponse>> getCourseQASummary() {
        return ApiResponse.<List<AdminCourseQAResponse>>builder()
                .code(1000)
                .message("Thành công")
                .result(commentService.getCourseQASummary())
                .build();
    }

    // =========================================================
    // API 2. Lấy câu hỏi gốc chi tiết theo ID Khóa học (Màn hình 2)
    // =========================================================
    @GetMapping("/courses/{courseId}/comments")
    @PreAuthorize("hasAuthority('" + LmsPermissions.LMS_QA_MANAGE + "')")
    public ApiResponse<List<AdminCommentResponse>> getQuestionsByCourse(@PathVariable Long courseId) {
        return ApiResponse.<List<AdminCommentResponse>>builder()
                .code(1000)
                .message("Thành công")
                .result(commentService.getQuestionsByCourseForAdmin(courseId))
                .build();
    }

    // =========================================================
    // API 3: Lấy chi tiết luồng hội thoại (Chat Thread) của 1 câu hỏi gốc
    // =========================================================
    @GetMapping("/comments/{rootId}/thread")
    @PreAuthorize("hasAuthority('" + LmsPermissions.LMS_QA_MANAGE + "')")
    public ApiResponse<List<CommentResponse>> getCommentThread(@PathVariable Long rootId) {
        return ApiResponse.<List<CommentResponse>>builder()
                .code(1000)
                .message("Thành công")
                .result(commentService.getCommentThreadForAdmin(rootId))
                .build();
    }

    // =========================================================
    // API 4: Sửa nội dung câu trả lời (Của admin)
    // =========================================================
    @PutMapping("/comments/{commentId}")
    @PreAuthorize("hasAuthority('" + LmsPermissions.LMS_QA_MANAGE + "')")
    public ApiResponse<CommentResponse> updateComment(
            @PathVariable Long commentId,
            @RequestBody CommentRequest request) {
        return ApiResponse.<CommentResponse>builder()
                .code(1000)
                .message("Cập nhật câu trả lời thành công")
                .result(commentService.updateComment(commentId, request))
                .build();
    }

    // =========================================================
    // API 5. Xóa thông minh (Smart Delete)
    // =========================================================
    @DeleteMapping("/comments/{id}")
    @PreAuthorize("hasAuthority('" + LmsPermissions.LMS_QA_MANAGE + "')")
    public ApiResponse<Void> deleteComment(@PathVariable Long id) {
        commentService.deleteComment(id);
        return ApiResponse.<Void>builder()
                .code(1000)
                .message("Đã xóa câu hỏi thành công")
                .build();
    }

    // =========================================================
    // HELPER: Lấy ID Admin đang thao tác (Từ Token)
    // =========================================================
    private Long getCurrentAdminId() {
        String email = org.example.goalinproject.auth.security.SecurityUtils.getCurrentUserLogin();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Lỗi: Không tìm thấy phiên đăng nhập"))
                .getId();
    }

    // =========================================================
    // API 6: Khóa Ticket (Khi Admin mở form trả lời)
    // =========================================================
    @PostMapping("/comments/{id}/lock")
    @PreAuthorize("hasAuthority('" + LmsPermissions.LMS_QA_MANAGE + "')")
    public ApiResponse<Void> lockTicket(@PathVariable Long id) {
        commentService.lockComment(id, getCurrentAdminId());
        return ApiResponse.<Void>builder()
                .code(1000)
                .message("Đã khóa Ticket thành công")
                .build();
    }

    // =========================================================
    // API 7: Hủy Khóa Ticket (Khi Admin đóng form không trả lời nữa)
    // =========================================================
    @PostMapping("/comments/{id}/unlock")
    @PreAuthorize("hasAuthority('" + LmsPermissions.LMS_QA_MANAGE + "')")
    public ApiResponse<Void> unlockTicket(@PathVariable Long id) {
        commentService.unlockComment(id, getCurrentAdminId());
        return ApiResponse.<Void>builder()
                .code(1000)
                .message("Đã nhả khóa Ticket")
                .build();
    }
}