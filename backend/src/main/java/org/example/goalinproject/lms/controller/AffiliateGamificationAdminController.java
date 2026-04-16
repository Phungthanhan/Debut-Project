package org.example.goalinproject.lms.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.lms.dto.request.BadgeRequest;
import org.example.goalinproject.lms.dto.response.AffiliateDropdownResponse;
import org.example.goalinproject.lms.dto.response.BadgeResponse;
import org.example.goalinproject.lms.service.AffiliateGamificationService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/gamification/badges")
@RequiredArgsConstructor
public class AffiliateGamificationAdminController {

    private final AffiliateGamificationService gamificationService;

    // 1. Lấy danh sách tất cả huy hiệu
    @GetMapping
    @PreAuthorize("isAuthenticated()") // Bạn có thể đổi thành hasAuthority('ADMIN') tùy dự án
    public ApiResponse<List<BadgeResponse>> getAllBadges() {
        return ApiResponse.<List<BadgeResponse>>builder()
                .code(1000)
                .message("Thành công")
                .result(gamificationService.getAllBadges())
                .build();
    }

    // 2. Thêm mới huy hiệu
    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<BadgeResponse> createBadge(@RequestBody BadgeRequest request) {
        return ApiResponse.<BadgeResponse>builder()
                .code(1000)
                .message("Tạo huy hiệu thành công")
                .result(gamificationService.createBadge(request))
                .build();
    }

    // 3. Sửa huy hiệu
    @PutMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<BadgeResponse> updateBadge(
            @PathVariable("id") Integer badgeId,
            @RequestBody BadgeRequest request) {
        return ApiResponse.<BadgeResponse>builder()
                .code(1000)
                .message("Cập nhật huy hiệu thành công")
                .result(gamificationService.updateBadge(badgeId, request))
                .build();
    }

    // 4. Xóa huy hiệu
    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<Void> deleteBadge(@PathVariable("id") Integer badgeId) {
        gamificationService.deleteBadge(badgeId);
        return ApiResponse.<Void>builder()
                .code(1000)
                .message("Xóa huy hiệu thành công")
                .build();
    }

    // 5. Nút trao tay (Manual Award) cho CTV
    @PostMapping("/award")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<Void> manuallyAwardBadge(
            @RequestParam("userId") Long userId,
            @RequestParam("badgeId") Integer badgeId) {
        gamificationService.manuallyAwardBadge(userId, badgeId);
        return ApiResponse.<Void>builder()
                .code(1000)
                .message("Đã trao huy hiệu thành công cho User ID: " + userId)
                .build();
    }
    @GetMapping("/affiliates-dropdown")
    @PreAuthorize("hasAuthority('...')") // Thêm quyền của bạn
    public ApiResponse<List<AffiliateDropdownResponse>> getAffiliateDropdownList() {
        return ApiResponse.<List<AffiliateDropdownResponse>>builder()
                .code(1000)
                .message("Lấy danh sách CTV thành công")
                .result(gamificationService.getAffiliateDropdownList())
                .build();
    }
}