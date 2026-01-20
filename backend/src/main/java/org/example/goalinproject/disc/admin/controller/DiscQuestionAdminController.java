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
@RequestMapping("/admin/disc/questions") // Prefix mới
@RequiredArgsConstructor
@Tag(name = "Admin - DISC Questions", description = "Quản lý câu hỏi chi tiết")
public class DiscQuestionAdminController {

    private final DiscTestService discTestService;

    @PutMapping("/{questionId}")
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

    @PatchMapping("/{questionId}/status")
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

    @PostMapping("/{questionId}/options")
    @PreAuthorize("hasAuthority('" + DiscPermissions.DISC_TEMPLATE_UPDATE + "')")
    public ApiResponse<Map<String, Object>> createOption(
            @PathVariable Long questionId,
            @RequestBody @Valid CreateDiscOptionRequest request) {

        Map<String, Object> result = discTestService.createOption(questionId, request);

        return ApiResponse.<Map<String, Object>>builder()
                .code(1000)
                .message("Thêm option thành công")
                .result(result)
                .build();
    }
}
