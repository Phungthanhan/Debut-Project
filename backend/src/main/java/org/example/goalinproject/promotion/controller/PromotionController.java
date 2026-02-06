package org.example.goalinproject.promotion.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.annotation.CurrentUser; // 🔥 Import này
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.entity.ClassEntity;
import org.example.goalinproject.entity.User; // 🔥 Import này
import org.example.goalinproject.promotion.dto.ReferralValidateResult;
import org.example.goalinproject.promotion.dto.VoucherValidateResult;
import org.example.goalinproject.promotion.service.PromotionService;
import org.example.goalinproject.repository.ClassRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/promotion")
@RequiredArgsConstructor
public class PromotionController {

    private final PromotionService promotionService;
    private final ClassRepository classRepository;

    // --- 1. VALIDATE VOUCHER (Public API - Không cần User) ---
    @GetMapping("/validate-voucher")
    public ResponseEntity<?> validateVoucher(
            @RequestParam String code,
            @RequestParam Long classId
    ) {
        ClassEntity clazz = classRepository.findById(classId)
                .orElseThrow(() -> new RuntimeException("Lớp học không tồn tại"));

        BigDecimal originalPrice = clazz.getPrice() != null ? clazz.getPrice() : BigDecimal.ZERO;

        VoucherValidateResult result = promotionService.validateVoucher(code, originalPrice);

        return ResponseEntity.ok(ApiResponse.builder()
                .code(1000)
                .message("Kiểm tra mã giảm giá thành công")
                .result(result)
                .build());
    }

    // --- 2. VALIDATE REFERRAL (Cần User để check tự giới thiệu) ---
    @GetMapping("/validate-referral")
    public ResponseEntity<?> validateReferral(
            @RequestParam String code,
            @CurrentUser User currentUser // 🔥 Inject User vào đây
    ) {
        if (currentUser == null) {
            throw new RuntimeException("Bạn cần đăng nhập để sử dụng mã giới thiệu");
        }

        // 🔥 Lấy ID từ object User
        Long currentUserId = currentUser.getId();

        ReferralValidateResult result = promotionService.validateReferral(code, currentUserId);

        return ResponseEntity.ok(ApiResponse.builder()
                .code(1000)
                .message("Kiểm tra mã giới thiệu thành công")
                .result(result)
                .build());
    }

    @GetMapping("/available-vouchers")
    public ResponseEntity<?> getAvailableVouchers(@RequestParam(defaultValue = "0") BigDecimal orderAmount) {
        return ResponseEntity.ok(ApiResponse.builder()
                .code(1000)
                .result(promotionService.getAvailableVouchers(orderAmount))
                .build());
    }
}