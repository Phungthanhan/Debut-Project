package org.example.goalinproject.affiliate.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.affiliate.dto.request.CreateRootAffiliateRequest;
import org.example.goalinproject.affiliate.dto.request.SuspendAffiliateRequest;
import org.example.goalinproject.affiliate.dto.request.UpdateKycStatusRequest;
import org.example.goalinproject.affiliate.dto.response.AdminAffiliateDetailResponse;
import org.example.goalinproject.affiliate.dto.response.AdminAffiliateResponse;
import org.example.goalinproject.affiliate.service.AffiliateNetworkService;
import org.example.goalinproject.affiliate.service.AffiliateOnboardingService;
import org.example.goalinproject.common.annotation.CurrentUser;
import org.example.goalinproject.common.constant.AffiliatePermissions;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.common.response.PagedResponse;
import org.example.goalinproject.entity.User;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/affiliates")
@RequiredArgsConstructor
public class AffiliateAdminController {

    private final AffiliateOnboardingService onboardingService;
    private final AffiliateNetworkService networkService;

    @PostMapping("/root")
    @PreAuthorize("hasAuthority('" + AffiliatePermissions.AFFILIATE_CREATE + "')")
    public ApiResponse<?> createRootAffiliate(@RequestBody @Valid CreateRootAffiliateRequest request) {
        return ApiResponse.builder()
                .code(1000)
                .message("Khởi tạo Tổng đại lý (F0) thành công")
                .result(onboardingService.createRootAffiliate(request))
                .build();
    }

    @GetMapping
    @PreAuthorize("hasAuthority('" + AffiliatePermissions.AFFILIATE_VIEW + "')")
    public ApiResponse<PagedResponse<AdminAffiliateResponse>> getAllAffiliates(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status) {

        return ApiResponse.<PagedResponse<AdminAffiliateResponse>>builder()
                .code(1000)
                .message("Success")
                .result(networkService.getAffiliatesForAdmin(page, size, status))
                .build();
    }

    // =========================================================
    // API 1.6: Xem chi tiết 1 CTV
    // =========================================================
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('" + AffiliatePermissions.AFFILIATE_VIEW + "')")
    public ApiResponse<AdminAffiliateDetailResponse> getAffiliateDetail(@PathVariable Long id) {
        return ApiResponse.<AdminAffiliateDetailResponse>builder()
                .code(1000)
                .message("Success")
                .result(networkService.getAffiliateDetailForAdmin(id))
                .build();
    }

    // =========================================================
    // API 1.7: Phê duyệt / Từ chối KYC
    // =========================================================
    @PutMapping("/{id}/kyc-status")
    @PreAuthorize("hasAuthority('" + AffiliatePermissions.AFFILIATE_UPDATE + "')")
    public ApiResponse<Void> updateKycStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateKycStatusRequest request,
            @CurrentUser User admin) { // Lấy ID của Admin đang thao tác

        networkService.updateKycStatus(id, request, admin.getId());

        return ApiResponse.<Void>builder()
                .code(1000)
                .message("Cập nhật trạng thái pháp lý thành công")
                .build();
    }

    // =========================================================
    // API 1.8: Khóa / Mở khóa CTV
    // =========================================================
    @PutMapping("/{id}/suspend")
    @PreAuthorize("hasAuthority('" + AffiliatePermissions.AFFILIATE_UPDATE + "')")
    public ApiResponse<Void> suspendAffiliate(
            @PathVariable Long id,
            @Valid @RequestBody SuspendAffiliateRequest request,
            @CurrentUser User admin) {

        networkService.suspendAffiliate(id, request, admin.getId());

        String message = request.getIsSuspended() ? "Đã khóa tài khoản thành công" : "Đã mở khóa tài khoản thành công";

        return ApiResponse.<Void>builder()
                .code(1000)
                .message(message)
                .build();
    }
}
