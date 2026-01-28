package org.example.goalinproject.disc.admin.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.annotation.CurrentUser;
import org.example.goalinproject.common.constant.DiscPermissions;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.disc.admin.dto.request.CreateDiscScoringRuleRequest;
import org.example.goalinproject.disc.admin.dto.request.UpdateDiscScoringRuleRequest;
import org.example.goalinproject.disc.admin.dto.response.DiscScoringRuleResponse;
import org.example.goalinproject.disc.admin.service.DiscTestService;
import org.example.goalinproject.entity.User;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/disc") // Prefix theo yêu cầu
@RequiredArgsConstructor
@Tag(name = "Admin - DISC Scoring Rules", description = "Quản lý quy tắc chấm điểm")
public class DiscScoringAdminController {

    private final DiscTestService discTestService;

    @PostMapping("/templates/{templateId}/scoring-rules")
    // Có thể dùng quyền UPDATE TEMPLATE hoặc tạo quyền mới DISC_SCORING_UPDATE
    @PreAuthorize("hasAuthority('" + DiscPermissions.DISC_TEMPLATE_UPDATE + "')")
    public ApiResponse<Map<String, Object>> createScoringRule(
            @CurrentUser User user,
            @PathVariable Long templateId,
            @RequestBody @Valid CreateDiscScoringRuleRequest request) {

        Map<String, Object> result = discTestService.createScoringRule(user, templateId, request);

        return ApiResponse.<Map<String, Object>>builder()
                .code(1000)
                .message("Tạo rule thành công")
                .result(result)
                .build();
    }

    // [SỬA LẠI] Thêm {templateId} vào URL để chuẩn RESTful
    @PatchMapping("/templates/{templateId}/scoring-rules/{ruleId}/activate")
    @PreAuthorize("hasAuthority('" + DiscPermissions.DISC_TEMPLATE_UPDATE + "')")
    public ApiResponse<Void> activateScoringRule(
            @CurrentUser User user,
            @PathVariable Long templateId, // Thêm biến này
            @PathVariable Long ruleId) {

        // Truyền cả 2 ID vào service để xử lý và validate
        discTestService.activateScoringRule(user, templateId, ruleId);

        return ApiResponse.<Void>builder()
                .code(1000)
                .message("Đã kích hoạt rule này và tắt các rule cũ")
                .build();
    }

    // [SỬA LẠI] Tương tự cho Update (nên sửa luôn cho đồng bộ)
    @PutMapping("/templates/{templateId}/scoring-rules/{ruleId}")
    @PreAuthorize("hasAuthority('" + DiscPermissions.DISC_TEMPLATE_UPDATE + "')")
    public ApiResponse<Void> updateScoringRule(
            @CurrentUser User user,
            @PathVariable Long templateId,
            @PathVariable Long ruleId,
            @RequestBody UpdateDiscScoringRuleRequest request) {

        discTestService.updateScoringRule(user, templateId, ruleId, request);

        return ApiResponse.<Void>builder()
                .code(1000)
                .message("Cập nhật rule thành công")
                .build();
    }

    @GetMapping("/templates/{templateId}/scoring-rules")
    @PreAuthorize("hasAuthority('" + DiscPermissions.DISC_TEMPLATE_VIEW + "')")
    public ApiResponse<List<DiscScoringRuleResponse>> getScoringRules(@PathVariable Long templateId) {

        List<DiscScoringRuleResponse> result = discTestService.getScoringRules(templateId);

        return ApiResponse.<List<DiscScoringRuleResponse>>builder()
                .code(1000)
                .message("Lấy danh sách rule thành công")
                .result(result)
                .build();
    }
}
