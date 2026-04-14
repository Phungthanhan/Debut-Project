package org.example.goalinproject.lms.controller;

import lombok.RequiredArgsConstructor;

// ⚠️ Nhớ import file Constant và ApiResponse của dự án
import org.example.goalinproject.common.constant.LmsPermissions;
// import org.example.goalinproject.dto.response.ApiResponse;

import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.lms.dto.response.AdminCommentResponse;
import org.example.goalinproject.lms.service.LessonCommentService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/admin/lms")
@RequiredArgsConstructor
public class LessonCommentAdminController {

    private final LessonCommentService commentService;

    // =========================================================
    // API: LẤY DANH SÁCH CÂU HỎI Q&A - DÀNH CHO ADMIN
    // =========================================================
    @GetMapping("/comments")
    @PreAuthorize("hasAuthority('" + LmsPermissions.LMS_QA_MANAGE + "')")
    public ApiResponse<List<AdminCommentResponse>> getAllQuestionsForAdmin() {

        return ApiResponse.<List<AdminCommentResponse>>builder()
                .code(1000)
                .message("Lấy danh sách câu hỏi Hỏi đáp thành công!")
                .result(commentService.getAllQuestionsForAdmin())
                .build();
    }
}