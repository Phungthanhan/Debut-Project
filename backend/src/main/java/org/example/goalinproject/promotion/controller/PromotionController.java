package org.example.goalinproject.promotion.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.annotation.CurrentUser;
import org.example.goalinproject.common.exception.AppException;
import org.example.goalinproject.common.exception.ErrorCode;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.entity.ClassEntity;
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
    private final ServiceRepository serviceRepository; // Inject repo này

    // --- 1. VALIDATE VOUCHER TỔNG HỢP ---
    @GetMapping("/validate-voucher")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> validateVoucher(
            @RequestParam String code,
            @RequestParam(required = false) Long classId,
            @RequestParam(required = false) Long serviceId,
            @RequestParam(required = false) BigDecimal amount,
            @CurrentUser User currentUser
    ) {
        BigDecimal orderAmount = BigDecimal.ZERO;
        Long packageId = null;

        // KỊCH BẢN 1: Mua lớp học Public / Workshop
        if (classId != null) {
            ClassEntity clazz = classRepository.findById(classId)
                    .orElseThrow(() -> new AppException(ErrorCode.CLASS_NOT_FOUND));
            orderAmount = clazz.getPrice() != null ? clazz.getPrice() : BigDecimal.ZERO;
            packageId = clazz.getServiceId();
        }
        // KỊCH BẢN 2: Mua Gói Lộ Trình (Coaching Group)
        else if (serviceId != null) {
            orderAmount = amount != null ? amount : BigDecimal.ZERO;
            packageId = serviceId; // Cả Service và Pathway đều share chung bảng hoặc logic PackageId
        } else {
            throw new AppException(ErrorCode.INVALID_REQUEST);
        }

        VoucherValidateResult result = promotionService.validateVoucher(
                code, orderAmount, packageId, currentUser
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
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }

        ReferralValidateResult result = promotionService.validateReferral(code, currentUser.getId());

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
        if (currentUser == null) throw new AppException(ErrorCode.UNAUTHENTICATED);
        return ResponseEntity.ok(ApiResponse.builder()
                .code(1000)
                .result(promotionService.getMyVouchers(currentUser.getId()))
                .build());
    }
}