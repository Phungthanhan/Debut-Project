package org.example.goalinproject.coaching_group.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.coaching_group.dto.request.UpdateRefundRuleRequest;
import org.example.goalinproject.coaching_group.dto.response.RefundRuleResponse;
import org.example.goalinproject.coaching_group.service.AdminRefundRuleService;
import org.example.goalinproject.common.annotation.CurrentUser;
import org.example.goalinproject.common.constant.CoachingGroupPermissions;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.entity.User;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/refund-rules")
@RequiredArgsConstructor
public class AdminRefundRuleController {

    private final AdminRefundRuleService refundRuleService;

    @GetMapping
    // 🔥 Đã đổi sang quyền xem luật
    @PreAuthorize("hasAuthority('" + CoachingGroupPermissions.COACHING_REFUND_RULE_VIEW + "')")
    public ApiResponse<List<RefundRuleResponse>> getAllRules() {
        return ApiResponse.<List<RefundRuleResponse>>builder()
                .code(1000)
                .message("Success")
                .result(refundRuleService.getAllRules())
                .build();
    }

    @PutMapping("/{id}")
    // 🔥 Đã đổi sang quyền quản lý luật
    @PreAuthorize("hasAuthority('" + CoachingGroupPermissions.COACHING_REFUND_RULE_MANAGE + "')")
    public ApiResponse<RefundRuleResponse> updateRule(
            @PathVariable Long id,
            @RequestBody UpdateRefundRuleRequest request,
            @CurrentUser User currentUser) {
        return ApiResponse.<RefundRuleResponse>builder()
                .code(1000)
                .message("Cập nhật luật hoàn tiền thành công")
                .result(refundRuleService.updateRule(id, request, currentUser.getId()))
                .build();
    }

    @PatchMapping("/{id}/toggle-status")
    // 🔥 Đã đổi sang quyền quản lý luật
    @PreAuthorize("hasAuthority('" + CoachingGroupPermissions.COACHING_REFUND_RULE_MANAGE + "')")
    public ApiResponse<Boolean> toggleStatus(
            @PathVariable Long id,
            @CurrentUser User currentUser) {
        return ApiResponse.<Boolean>builder()
                .code(1000)
                .message("Cập nhật trạng thái thành công")
                .result(refundRuleService.toggleRuleStatus(id, currentUser.getId()))
                .build();
    }
}