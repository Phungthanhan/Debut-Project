package org.example.goalinproject.promotion.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.annotation.CurrentUser;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.entity.ClassEntity;
import org.example.goalinproject.entity.ServiceEntity; // Import thêm
import org.example.goalinproject.entity.User;
import org.example.goalinproject.promotion.dto.response.ReferralValidateResult;
import org.example.goalinproject.promotion.dto.response.VoucherValidateResult;
import org.example.goalinproject.promotion.service.PromotionService;
import org.example.goalinproject.repository.ClassRepository;
import org.example.goalinproject.repository.ServiceRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/promotion")
@RequiredArgsConstructor
public class PromotionController {

    private final PromotionService promotionService;
    private final ClassRepository classRepository;
    private final ServiceRepository serviceRepository; // 🔥 FIX: Inject thêm repo này

    // --- 1. VALIDATE VOUCHER ---
    @GetMapping("/validate-voucher")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> validateVoucher(
            @RequestParam String code,
            @RequestParam Long classId,
            @CurrentUser User currentUser
    ) {
        ClassEntity clazz = classRepository.findById(classId)
                .orElseThrow(() -> new RuntimeException("Lớp học không tồn tại"));

        BigDecimal originalPrice = clazz.getPrice() != null ? clazz.getPrice() : BigDecimal.ZERO;

        // 🔥 [FIX QUAN TRỌNG] Lấy PackageID từ serviceId (Long) thay vì getService().getId()
        Long packageId = clazz.getServiceId();

        if (clazz.getServiceId() != null) {
            // Kiểm tra xem service có tồn tại không (optional, nhưng nên làm để chắc chắn)
            ServiceEntity service = serviceRepository.findById(clazz.getServiceId()).orElse(null);
            if (service != null) {
                packageId = service.getId();
            }
        }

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
    @PreAuthorize("isAuthenticated()")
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
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> getAvailableVouchers(@RequestParam(defaultValue = "0") BigDecimal orderAmount) {
        return ResponseEntity.ok(ApiResponse.builder()
                .code(1000)
                .result(promotionService.getAvailableVouchers(orderAmount))
                .build());
    }

    // --- 4. LẤY DANH SÁCH VOUCHER CỦA TÔI ---
    @GetMapping("/my-vouchers")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> getMyVouchers(@CurrentUser User currentUser) {
        if (currentUser == null) throw new RuntimeException("Vui lòng đăng nhập");
        return ResponseEntity.ok(ApiResponse.builder()
                .code(1000)
                .result(promotionService.getMyVouchers(currentUser.getId()))
                .build());
    }
}