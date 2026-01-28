package org.example.goalinproject.disc.admin.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.constant.DiscPermissions;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.disc.admin.dto.request.CreateDiscOptionRequest;
import org.example.goalinproject.disc.admin.dto.request.UpdateDiscQuestionRequest;
import org.example.goalinproject.disc.admin.dto.request.UpdateDiscQuestionStatusRequest;
import org.example.goalinproject.disc.admin.service.DiscTestService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/admin/disc") // Prefix mới
@RequiredArgsConstructor
@Tag(name = "Admin - DISC Questions", description = "Quản lý câu hỏi chi tiết")
public class DiscQuestionAdminController {

    private final DiscTestService discTestService;

    @PutMapping("/questions/{questionId}")
    // Vẫn dùng quyền UPDATE template vì sửa câu hỏi là sửa nội dung bài test
    @PreAuthorize("hasAuthority('" + DiscPermissions.DISC_TEMPLATE_UPDATE + "')")
    public ApiResponse<Void> updateQuestion(
            @PathVariable Long questionId,
            @RequestBody @Valid UpdateDiscQuestionRequest request) {

        discTestService.updateQuestion(questionId, request);

        return ApiResponse.<Void>builder()
                .code(1000)
                .message("Cập nhật câu hỏi thành công")
                .build();
    }

    @PatchMapping("/questions/{questionId}/status")
    @PreAuthorize("hasAuthority('" + DiscPermissions.DISC_TEMPLATE_UPDATE + "')")
    public ApiResponse<Void> updateQuestionStatus(
            @PathVariable Long questionId,
            @RequestBody @Valid UpdateDiscQuestionStatusRequest request) {

        discTestService.updateQuestionStatus(questionId, request.getStatus());

        return ApiResponse.<Void>builder()
                .code(1000)
                .message("Đã cập nhật trạng thái câu hỏi")
                .build();
    }

    @DeleteMapping("/templates/{templateId}/questions/{questionId}")
    @PreAuthorize("hasAuthority('" + DiscPermissions.DISC_TEMPLATE_UPDATE + "')")
    public ApiResponse<Void> deleteQuestion(
            @PathVariable Long templateId,
            @PathVariable Long questionId) {

        discTestService.deleteQuestion(templateId, questionId);

        return ApiResponse.<Void>builder()
                .code(1000)
                .message("Xóa câu hỏi thành công")
                .build();
    }
}
