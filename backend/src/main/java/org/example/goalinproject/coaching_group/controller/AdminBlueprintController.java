package org.example.goalinproject.coaching_group.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.coaching_group.dto.request.CreateBlueprintRequest;
import org.example.goalinproject.coaching_group.dto.response.BlueprintResponse;
import org.example.goalinproject.coaching_group.service.BlueprintManagementService;
import org.example.goalinproject.common.constant.CoachingGroupPermissions; // Import Permission
import org.example.goalinproject.common.response.ApiResponse;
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
    @PreAuthorize("hasAuthority('" + CoachingGroupPermissions.COACHING_BLUEPRINT_CREATE + "')")
    public ApiResponse<BlueprintResponse> createBlueprint(@RequestBody CreateBlueprintRequest request) {

        BlueprintResponse response = blueprintManagementService.createBlueprint(request);

        return ApiResponse.<BlueprintResponse>builder()
                .code(1000)
                .message("Tạo Blueprint thành công")
                .result(response)
                .build();
    }

    // API 4.2.2: Lấy danh sách Blueprint
    @GetMapping
    @PreAuthorize("hasAuthority('" + CoachingGroupPermissions.COACHING_BLUEPRINT_CREATE + "')")
    public ApiResponse<List<BlueprintResponse>> getAllBlueprints() {
        return ApiResponse.<List<BlueprintResponse>>builder()
                .code(1000)
                .message("Success")
                .result(blueprintManagementService.getAllBlueprints())
                .build();
    }
}
