package org.example.goalinproject.coaching_group.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.coaching_group.dto.request.CreatePathwayRequest;
import org.example.goalinproject.coaching_group.dto.response.PathwayDetailResponse;
import org.example.goalinproject.coaching_group.service.AdminPathwayService;
import org.example.goalinproject.common.annotation.CurrentUser;
import org.example.goalinproject.common.constant.CoachingGroupPermissions;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.entity.User;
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
    @PreAuthorize("hasAuthority('" + CoachingGroupPermissions.COACHING_PRODUCT_MANAGE + "')")
    public ApiResponse<PathwayDetailResponse> createPathway(@RequestBody CreatePathwayRequest request, @CurrentUser User currentUser) {
        PathwayDetailResponse response = adminPathwayService.createPathway(request, currentUser.getId()); // Truyền thêm ID
        return ApiResponse.<PathwayDetailResponse>builder()
                .code(1000)
                .message("Tạo Gói Lộ Trình (Pathway) thành công!")
                .result(response)
                .build();
    }

    // API: CMS Xem danh sách toàn bộ Gói Lộ Trình
    @GetMapping
    @PreAuthorize("hasAuthority('" + CoachingGroupPermissions.COACHING_PRODUCT_VIEW + "')")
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
    @PreAuthorize("hasAuthority('" + CoachingGroupPermissions.COACHING_PRODUCT_VIEW + "')")
    public ApiResponse<PathwayDetailResponse> getPathwayDetail(@PathVariable("id") Long id) {

        PathwayDetailResponse response = adminPathwayService.getPathwayById(id);

        return ApiResponse.<PathwayDetailResponse>builder()
                .code(1000)
                .message("Success")
                .result(response)
                .build();
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('" + CoachingGroupPermissions.COACHING_PRODUCT_MANAGE + "')")
    public ApiResponse<PathwayDetailResponse> updatePathway(
            @PathVariable("id") Long id,
            @RequestBody CreatePathwayRequest request,
            @CurrentUser User currentUser) { // Thêm @CurrentUser

        PathwayDetailResponse response = adminPathwayService.updatePathway(id, request, currentUser.getId());
        return ApiResponse.<PathwayDetailResponse>builder()
                .code(1000)
                .message("Cập nhật Gói Lộ Trình thành công!")
                .result(response)
                .build();
    }

    // API: Bật/Tắt Gói lộ trình (Ngừng kinh doanh)
    @PatchMapping("/{id}/toggle-status")
    @PreAuthorize("hasAuthority('" + CoachingGroupPermissions.COACHING_PRODUCT_MANAGE + "')")
    public ApiResponse<Boolean> togglePathwayStatus(@PathVariable("id") Long id, @CurrentUser User currentUser) {
        Boolean isActive = adminPathwayService.togglePathwayStatus(id, currentUser.getId());
        return ApiResponse.<Boolean>builder()
                .code(1000)
                .message(isActive ? "Đã MỞ BÁN lại Gói lộ trình" : "Đã NGỪNG KINH DOANH Gói lộ trình")
                .result(isActive)
                .build();
    }
}