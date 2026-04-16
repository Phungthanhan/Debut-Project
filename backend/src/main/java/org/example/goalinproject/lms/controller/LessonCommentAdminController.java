package org.example.goalinproject.lms.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.constant.LmsPermissions;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.lms.dto.response.AdminCommentResponse;
import org.example.goalinproject.lms.dto.response.AdminCourseQAResponse;
import org.example.goalinproject.lms.service.LessonCommentService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/lms/qa")
@RequiredArgsConstructor
public class LessonCommentAdminController {

    private final LessonCommentService commentService;

    // 1. Lấy danh sách Khóa học & Số câu hỏi chờ (Màn hình 1)
    @GetMapping("/courses")
    @PreAuthorize("hasAuthority('" + LmsPermissions.LMS_QA_MANAGE + "')")
    public ApiResponse<List<AdminCourseQAResponse>> getCourseQASummary() {
        return ApiResponse.<List<AdminCourseQAResponse>>builder()
                .code(1000)
                .message("Thành công")
                .result(commentService.getCourseQASummary())
                .build();
    }

    // 2. Lấy câu hỏi chi tiết theo ID Khóa học (Màn hình 2)
    @GetMapping("/courses/{courseId}/comments")
    @PreAuthorize("hasAuthority('" + LmsPermissions.LMS_QA_MANAGE + "')")
    public ApiResponse<List<AdminCommentResponse>> getQuestionsByCourse(@PathVariable Long courseId) {
        return ApiResponse.<List<AdminCommentResponse>>builder()
                .code(1000)
                .message("Thành công")
                .result(commentService.getQuestionsByCourseForAdmin(courseId))
                .build();
    }

    // 3. Xóa âm thầm câu hỏi rác
    @DeleteMapping("/comments/{id}")
    @PreAuthorize("hasAuthority('" + LmsPermissions.LMS_QA_MANAGE + "')")
    public ApiResponse<Void> deleteComment(@PathVariable Long id) {
        commentService.deleteComment(id);
        return ApiResponse.<Void>builder()
                .code(1000)
                .message("Đã xóa câu hỏi thành công")
                .build();
    }
}