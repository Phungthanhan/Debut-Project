package org.example.goalinproject.promotion.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.annotation.CurrentUser;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.entity.ClassEntity;
import org.example.goalinproject.entity.User;
import org.example.goalinproject.promotion.dto.response.ReferralValidateResult;
import org.example.goalinproject.promotion.dto.response.VoucherValidateResult;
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


    // --- 1. VALIDATE VOUCHER ---
    @GetMapping("/validate-voucher")
    public ResponseEntity<?> validateVoucher(
            @RequestParam String code,
            @RequestParam Long classId, // Frontend gửi lên classId
            @CurrentUser User currentUser // 🔥 [FIX 1] Inject User để check điều kiện "User mới" hoặc "Domain Email"
    ) {
        ClassEntity clazz = classRepository.findById(classId)
                .orElseThrow(() -> new RuntimeException("Lớp học không tồn tại"));

        BigDecimal originalPrice = clazz.getPrice() != null ? clazz.getPrice() : BigDecimal.ZERO;

        // 🔥 [FIX 2] Lấy PackageID (Service ID) từ Class để check điều kiện "Áp dụng cho gói nào"
        Long packageId = (clazz.getService() != null) ? clazz.getService().getId() : null;

        // 🔥 [FIX 3] Gọi hàm với đủ 4 tham số
        VoucherValidateResult result = promotionService.validateVoucher(
                code,
                originalPrice,
                packageId,
                currentUser
        );

        return ResponseEntity.ok(ApiResponse.builder()
                .code(1000)
                .message("Kiểm tra mã giảm giá thành công")
                .result(result)
                .build());
    }

    // --- 2. VALIDATE REFERRAL ---
    @GetMapping("/validate-referral")
    public ResponseEntity<?> validateReferral(
            @RequestParam String code,
            @CurrentUser User currentUser
    ) {
        if (currentUser == null) {
            throw new RuntimeException("Bạn cần đăng nhập để sử dụng mã giới thiệu");
        }

        Long currentUserId = currentUser.getId();

        ReferralValidateResult result = promotionService.validateReferral(code, currentUserId);

        return ResponseEntity.ok(ApiResponse.builder()
                .code(1000)
                .message("Kiểm tra mã giới thiệu thành công")
                .result(result)
                .build());
    }

    // --- 3. LẤY LIST VOUCHER KHẢ DỤNG ---
    @GetMapping("/available-vouchers")
    public ResponseEntity<?> getAvailableVouchers(@RequestParam(defaultValue = "0") BigDecimal orderAmount) {
        return ResponseEntity.ok(ApiResponse.builder()
                .code(1000)
                .result(promotionService.getAvailableVouchers(orderAmount))
                .build());
    }
    // API-MỚI: Lấy danh sách voucher của tôi
    @GetMapping("/my-vouchers")
    public ResponseEntity<?> getMyVouchers(@CurrentUser User currentUser) {
        if (currentUser == null) throw new RuntimeException("Vui lòng đăng nhập");
        return ResponseEntity.ok(ApiResponse.builder()
                .code(1000)
                .result(promotionService.getMyVouchers(currentUser.getId()))
                .build());
    }
}