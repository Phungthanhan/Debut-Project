package org.example.goalinproject.referral.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.annotation.CurrentUser;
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
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN') or hasAuthority('VIEW_SALES_LEADS')")
    public ResponseEntity<?> getAllReferrals() {
        return ResponseEntity.ok(ApiResponse.builder()
                .code(1000)
                .result(referralService.getAllReferralCodes())
                .build());
    }

    // 6. ADMIN: Bật/Tắt mã
    @PutMapping("/admin/{id}/toggle")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('ADMIN')")
    public ResponseEntity<?> toggleReferral(@PathVariable Long id) {
        referralService.toggleReferralCode(id);
        return ResponseEntity.ok(ApiResponse.builder().code(1000).message("Thành công").build());
    }
}