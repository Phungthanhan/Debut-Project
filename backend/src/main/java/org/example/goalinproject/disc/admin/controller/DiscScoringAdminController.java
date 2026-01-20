package org.example.goalinproject.disc.admin.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.annotation.CurrentUser;
import org.example.goalinproject.common.constant.DiscPermissions;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.disc.admin.dto.request.CreateDiscScoringRuleRequest;
import org.example.goalinproject.disc.admin.service.DiscTestService;
import org.example.goalinproject.entity.User;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/admin/disc/templates") // Prefix theo yêu cầu
@RequiredArgsConstructor
@Tag(name = "Admin - DISC Scoring Rules", description = "Quản lý quy tắc chấm điểm")
public class DiscScoringAdminController {

    private final DiscTestService discTestService;

    @PostMapping("/{templateId}/scoring-rules")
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
}
