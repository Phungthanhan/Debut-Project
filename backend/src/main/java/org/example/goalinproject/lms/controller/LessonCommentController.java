package org.example.goalinproject.lms.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.auth.security.SecurityUtils;
import org.example.goalinproject.common.constant.LmsPermissions;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.entity.User;
import org.example.goalinproject.lms.dto.request.CommentRequest;
import org.example.goalinproject.lms.dto.response.CommentResponse;
import org.example.goalinproject.lms.service.LessonCommentService;
import org.example.goalinproject.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController

@RequiredArgsConstructor
public class LessonCommentController {

    private final LessonCommentService commentService;
    private final UserRepository userRepository;

    // Helper: Lấy ID của User đang đăng nhập (Sử dụng SecurityUtils của dự án bạn)
    private Long getCurrentUserId() {
        String email = SecurityUtils.getCurrentUserLogin();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy user đăng nhập"));
        return user.getId();
    }

    // API 1: Frontend gọi để lấy toàn bộ Q&A của 1 bài giảng
    @GetMapping("/lessons/{lessonId}/comments")
    public ResponseEntity<List<CommentResponse>> getComments(@PathVariable Long lessonId) {
        Long currentUserId = getCurrentUserId(); // Lấy ID của học viên đang login
        return ResponseEntity.ok(commentService.getCommentsByLesson(lessonId, currentUserId));
    }

    // API 2: Frontend gọi khi user bấm nút "Gửi câu hỏi" hoặc "Trả lời"
    @PostMapping("/comments")
    public ResponseEntity<CommentResponse> addComment(@RequestBody CommentRequest request) {
        Long userId = getCurrentUserId();
        return ResponseEntity.ok(commentService.addComment(userId, request));
    }

    // =========================================================
    // API 4: Lấy chi tiết luồng hội thoại của 1 câu hỏi (Thread)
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
    // API 5: Sửa nội dung câu trả lời
    // =========================================================
    @PutMapping("/comments/{commentId}")
    @PreAuthorize("hasAuthority('" + LmsPermissions.LMS_QA_MANAGE + "')")
    public ApiResponse<CommentResponse> updateComment(
            @PathVariable Long commentId,
            @RequestBody org.example.goalinproject.lms.dto.request.CommentRequest request) { // Dùng thẳng DTO có sẵn
        return ApiResponse.<CommentResponse>builder()
                .code(1000)
                .message("Cập nhật thành công")
                .result(commentService.updateComment(commentId, request))
                .build();
    }
}