package org.example.goalinproject.coaching_group.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.coaching_group.dto.request.CreateBlueprintRequest;
import org.example.goalinproject.coaching_group.dto.response.BlueprintResponse;
import org.example.goalinproject.coaching_group.service.BlueprintManagementService;
import org.example.goalinproject.common.annotation.CurrentUser;
import org.example.goalinproject.common.constant.CoachingGroupPermissions; // Import Permission
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.entity.User;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/blueprints")
@RequiredArgsConstructor
public class AdminBlueprintController {

    private final BlueprintManagementService blueprintManagementService;

    // API 4.2: CMS Tạo Mẫu buổi học (Blueprint)
    @PostMapping
    // Kiểm tra quyền: Admin phải có quyền tạo Blueprint
    @PreAuthorize("hasAuthority('" + CoachingGroupPermissions.COACHING_PRODUCT_MANAGE + "')")
    public ApiResponse<BlueprintResponse> createBlueprint(@RequestBody CreateBlueprintRequest request, @CurrentUser User user) {

        BlueprintResponse response = blueprintManagementService.createBlueprint(request, user.getId());

        return ApiResponse.<BlueprintResponse>builder()
                .code(1000)
                .message("Tạo Blueprint thành công")
                .result(response)
                .build();
    }

    // API 4.2.2: Lấy danh sách Blueprint
    @GetMapping
    @PreAuthorize("hasAuthority('" + CoachingGroupPermissions.COACHING_PRODUCT_VIEW + "')")
    public ApiResponse<List<BlueprintResponse>> getAllBlueprints() {
        return ApiResponse.<List<BlueprintResponse>>builder()
                .code(1000)
                .message("Success")
                .result(blueprintManagementService.getAllBlueprints())
                .build();
    }

    // API 4.2.3: Sửa Blueprint
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('" + CoachingGroupPermissions.COACHING_PRODUCT_MANAGE + "')")
    public ApiResponse<BlueprintResponse> updateBlueprint(@PathVariable("id") Long id, @RequestBody CreateBlueprintRequest request, @CurrentUser User user) {
        BlueprintResponse response = blueprintManagementService.updateBlueprint(id, request, user.getId());
        return ApiResponse.<BlueprintResponse>builder()
                .code(1000)
                .message("Cập nhật Blueprint thành công")
                .result(response)
                .build();
    }

    // API 4.2.4: Tắt/Bật Blueprint (Thay thế cho Xóa)
    @PatchMapping("/{id}/toggle-status")
    @PreAuthorize("hasAuthority('" + CoachingGroupPermissions.COACHING_PRODUCT_MANAGE + "')")
    public ApiResponse<Boolean> toggleBlueprintStatus(@PathVariable("id") Long id, @CurrentUser User user) {
        Boolean isActive = blueprintManagementService.toggleBlueprintStatus(id, user.getId());
        return ApiResponse.<Boolean>builder()
                .code(1000)
                .message(isActive ? "Đã MỞ LẠI Blueprint" : "Đã ĐÓNG BĂNG Blueprint")
                .result(isActive)
                .build();
    }
}
