package org.example.goalinproject.affiliate.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.affiliate.dto.request.KycUpdateRequest;
import org.example.goalinproject.affiliate.dto.request.UpdateKycRequest;
import org.example.goalinproject.affiliate.dto.response.AffiliateProfileResponse;
import org.example.goalinproject.affiliate.dto.response.DownlineResponse;
import org.example.goalinproject.affiliate.dto.response.UpdateKycResponse;
import org.example.goalinproject.affiliate.service.AffiliateNetworkService;
import org.example.goalinproject.affiliate.service.AffiliateProfileService;
import org.example.goalinproject.common.annotation.CurrentUser;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.entity.User;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/affiliates")
@RequiredArgsConstructor
public class AffiliateProfileController {

    private final AffiliateProfileService profileService;
    private final AffiliateNetworkService networkService;

    // API 1.2: Lấy thông tin hồ sơ cá nhân
    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<AffiliateProfileResponse> getMyProfile(@CurrentUser User user) {
        return ApiResponse.<AffiliateProfileResponse>builder()
                .code(1000)
                .message("Success")
                .result(profileService.getMyProfile(user.getId()))
                .build();
    }

    // API 1.3: Cập nhật thông tin KYC
    @PutMapping("/me/kyc")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<String> updateKyc(@RequestBody KycUpdateRequest request) {
        Long currentUserId = 1L; // TODO: Lấy từ SecurityContext/JWT thực tế
        profileService.updateKycProfile(currentUserId, request);
        return ApiResponse.success("Đã gửi hồ sơ KYC thành công. Đang chờ Kế toán xét duyệt.");
    }

    // API 1.4: Lấy danh sách tuyến dưới (Downline)
    @GetMapping("/me/downline")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<List<DownlineResponse>> getMyDownline(@CurrentUser User user) {
        return ApiResponse.<List<DownlineResponse>>builder()
                .code(1000)
                .message("Success")
                .result(networkService.getMyDownline(user.getId()))
                .build();
    }
}
