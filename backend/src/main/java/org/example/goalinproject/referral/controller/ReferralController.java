package org.example.goalinproject.referral.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.annotation.CurrentUser;
import org.example.goalinproject.common.constant.ReferralPermissions;
import org.example.goalinproject.common.response.ApiResponse; // Hoặc ResponseObject tùy project bạn
import org.example.goalinproject.entity.User;
import org.example.goalinproject.referral.dto.request.ReferralValidateRequest;
import org.example.goalinproject.referral.service.ReferralService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/referral") // Spring Boot sẽ tự ghép với prefix /api/v1 nếu bạn đã config
@RequiredArgsConstructor
public class ReferralController {

    private final ReferralService referralService;

    // 1. Lấy Dashboard (API đang bị lỗi 404 của bạn)
    @GetMapping("/dashboard")
    public ResponseEntity<?> getDashboard(@CurrentUser User currentUser) {
        if (currentUser == null) throw new RuntimeException("Unauthorized");
        return ResponseEntity.ok(ApiResponse.builder()
                .code(1000)
                .result(referralService.getDashboard(currentUser))
                .build());
    }

    // 2. Lấy mã giới thiệu (API cũ)
    @GetMapping("/my-code")
    public ResponseEntity<?> getMyCode(@CurrentUser User currentUser) {
        if (currentUser == null) throw new RuntimeException("Unauthorized");
        return ResponseEntity.ok(ApiResponse.builder()
                .code(1000)
                .result(referralService.getMyCode(currentUser))
                .build());
    }

    // 3. Xem danh sách Leads chi tiết
    @GetMapping("/my-leads")
    public ResponseEntity<?> getMyLeads(@CurrentUser User currentUser) {
        if (currentUser == null) throw new RuntimeException("Unauthorized");
        return ResponseEntity.ok(ApiResponse.builder()
                .code(1000)
                .result(referralService.getMyLeads(currentUser))
                .build());
    }

    // 4. Validate Code (Dùng cho Booking)
    @PostMapping("/validate")
    public ResponseEntity<?> validateCode(
            @RequestBody ReferralValidateRequest request,
            @CurrentUser User currentUser) {
        return ResponseEntity.ok(ApiResponse.builder()
                .code(1000)
                .result(referralService.validateCode(request.getReferralCode(), request.getClassId(), currentUser))
                .build());
    }
    @GetMapping("/admin/list")
    @PreAuthorize("hasAuthority('" + ReferralPermissions.REFERRAL_VIEW_ALL + "')")
    public ResponseEntity<?> getAllReferrals() {
        return ResponseEntity.ok(ApiResponse.builder()
                .code(1000)
                .result(referralService.getAllReferralCodes())
                .build());
    }

    // 2. Bật/Tắt mã (Chỉ dành cho người có quyền update status - VD: OFFICE_ADMIN)
    @PutMapping("/admin/{id}/toggle")
    @PreAuthorize("hasAuthority('" + ReferralPermissions.REFERRAL_UPDATE_STATUS + "')")
    public ResponseEntity<?> toggleReferral(@PathVariable Long id) {
        referralService.toggleReferralCode(id);
        return ResponseEntity.ok(ApiResponse.builder().code(1000).message("Thành công").build());
    }
    @GetMapping("/config")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<?> getDefaultConfig() {
        return ResponseEntity.ok(ApiResponse.builder()
                .code(1000)
                .result(referralService.getDefaultConfig())
                .build());
    }

    @PutMapping("/config")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<?> updateDefaultConfig(
            @RequestBody org.example.goalinproject.referral.dto.request.ReferralConfigDto dto,
            @CurrentUser User currentUser) { // 🔥 Lấy user hiện tại để lưu updatedBy

        referralService.updateDefaultConfig(dto, currentUser.getId());

        return ResponseEntity.ok(ApiResponse.builder().code(1000).message("Cập nhật cấu hình thành công!").build());
    }

    @PostMapping("/fix-legacy-codes")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<?> fixLegacyCodes() {
        int count = referralService.fixLegacyReferralCodes();
        return ResponseEntity.ok(ApiResponse.builder()
                .code(1000)
                .message("Đã chuẩn hóa thành công " + count + " mã giới thiệu cũ!")
                .result(count)
                .build());
    }
}