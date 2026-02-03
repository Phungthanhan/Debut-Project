package org.example.goalinproject.promotion.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.response.ApiResponse; // Dùng ApiResponse chung của dự án bạn
import org.example.goalinproject.entity.ClassEntity; // Import đúng Class entity
import org.example.goalinproject.promotion.dto.ReferralValidateResult;
import org.example.goalinproject.promotion.dto.VoucherValidateResult;
import org.example.goalinproject.promotion.service.PromotionService;
import org.example.goalinproject.repository.ClassRepository;
import org.example.goalinproject.utils.SecurityUtil; // Dùng SecurityUtil để lấy User ID
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/promotion") // 🔥 ĐƯỜNG DẪN NÀY PHẢI KHỚP VỚI LỖI 404 CỦA BẠN
@RequiredArgsConstructor
public class PromotionController {

    private final PromotionService promotionService;
    private final ClassRepository classRepository;

    // --- 1. VALIDATE VOUCHER ---
    @GetMapping("/validate-voucher")
    public ResponseEntity<?> validateVoucher(
            @RequestParam String code,
            @RequestParam Long classId
    ) {
        // Lấy giá của lớp học để tính toán discount
        ClassEntity clazz = classRepository.findById(classId)
                .orElseThrow(() -> new RuntimeException("Lớp học không tồn tại"));

        BigDecimal originalPrice = clazz.getPrice() != null ? clazz.getPrice() : BigDecimal.ZERO;

        VoucherValidateResult result = promotionService.validateVoucher(code, originalPrice);

        // Trả về theo chuẩn ApiResponse của dự án
        return ResponseEntity.ok(ApiResponse.builder()
                .code(1000)
                .message("Kiểm tra mã giảm giá thành công")
                .result(result)
                .build());
    }

    // --- 2. VALIDATE REFERRAL ---
    @GetMapping("/validate-referral")
    public ResponseEntity<?> validateReferral(
            @RequestParam String code
    ) {
        // Lấy ID user đang đăng nhập để kiểm tra (tránh tự nhập mã của mình)
        Long currentUserId = SecurityUtil.getCurrentUserId();

        // Lưu ý: Nếu SecurityUtil trả về null (chưa login), cần handle lỗi
        if (currentUserId == null) {
            throw new RuntimeException("Bạn cần đăng nhập để sử dụng mã giới thiệu");
        }

        ReferralValidateResult result = promotionService.validateReferral(code, currentUserId);

        return ResponseEntity.ok(ApiResponse.builder()
                .code(1000)
                .message("Kiểm tra mã giới thiệu thành công")
                .result(result)
                .build());
    }
}