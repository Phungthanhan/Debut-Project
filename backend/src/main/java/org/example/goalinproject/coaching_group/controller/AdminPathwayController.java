package org.example.goalinproject.coaching_group.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.coaching_group.dto.request.CreatePathwayRequest;
import org.example.goalinproject.coaching_group.dto.response.PathwayDetailResponse;
import org.example.goalinproject.coaching_group.service.AdminPathwayService;
import org.example.goalinproject.common.constant.CoachingGroupPermissions;
import org.example.goalinproject.common.response.ApiResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/pathways")
@RequiredArgsConstructor
public class AdminPathwayController {

    private final AdminPathwayService adminPathwayService;

    // API: CMS Tạo Gói Lộ Trình (Coaching Pathway) mới
    @PostMapping
    // Sử dụng quyền ngang với quyền tạo Blueprint hoặc quyền quản lý sản phẩm
    @PreAuthorize("hasAuthority('" + CoachingGroupPermissions.COACHING_BLUEPRINT_CREATE + "')")
    public ApiResponse<PathwayDetailResponse> createPathway(@RequestBody CreatePathwayRequest request) {

        PathwayDetailResponse response = adminPathwayService.createPathway(request);

        return ApiResponse.<PathwayDetailResponse>builder()
                .code(1000)
                .message("Tạo Gói Lộ Trình (Pathway) thành công!")
                .result(response)
                .build();
    }

    // API: CMS Xem danh sách toàn bộ Gói Lộ Trình
    @GetMapping
    @PreAuthorize("hasAuthority('" + CoachingGroupPermissions.COACHING_BLUEPRINT_CREATE + "')")
    public ApiResponse<List<PathwayDetailResponse>> getAllPathways() {

        List<PathwayDetailResponse> response = adminPathwayService.getAllPathways();

        return ApiResponse.<List<PathwayDetailResponse>>builder()
                .code(1000)
                .message("Success")
                .result(response)
                .build();
    }

    // API: CMS Xem chi tiết 1 Gói Lộ Trình (Bao gồm danh sách các buổi học bên trong)
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('" + CoachingGroupPermissions.COACHING_BLUEPRINT_CREATE + "')")
    public ApiResponse<PathwayDetailResponse> getPathwayDetail(@PathVariable("id") Long id) {

        PathwayDetailResponse response = adminPathwayService.getPathwayById(id);

        return ApiResponse.<PathwayDetailResponse>builder()
                .code(1000)
                .message("Success")
                .result(response)
                .build();
    }
}