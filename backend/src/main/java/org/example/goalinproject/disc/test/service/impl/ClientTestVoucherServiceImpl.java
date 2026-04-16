package org.example.goalinproject.disc.test.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.exception.AppException;
import org.example.goalinproject.common.exception.ErrorCode;
import org.example.goalinproject.disc.test.dto.response.PriceCalculationResponse;
import org.example.goalinproject.disc.test.service.ClientTestVoucherService;
import org.example.goalinproject.enrollment.enums.PaymentStatus;
import org.example.goalinproject.entity.Voucher;
import org.example.goalinproject.promotion.enums.DiscountType;
import org.example.goalinproject.promotion.enums.TransactionStatus;
import org.example.goalinproject.promotion.enums.VoucherStatus;
import org.example.goalinproject.repository.PaymentTransactionRepository;
import org.example.goalinproject.repository.VoucherIssuanceRepository;
import org.example.goalinproject.repository.VoucherRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ClientTestVoucherServiceImpl implements ClientTestVoucherService {

    private final VoucherRepository voucherRepository;
    private final VoucherIssuanceRepository issuanceRepository;
    private final PaymentTransactionRepository transactionRepository;

    @Override
    @Transactional(readOnly = true)
    public PriceCalculationResponse calculatePaymentAmount(Long userId, BigDecimal originalPrice, String code){
        // 1. Mặc định không giảm giá
        if (code == null || code.trim().isEmpty()) {
            return PriceCalculationResponse.builder()
                    .originalPrice(originalPrice)
                    .discountAmount(BigDecimal.ZERO)
                    .finalPrice(originalPrice)
                    .isValid(true)
                    .build();
        }

        // 2. Tìm Voucher
        Voucher voucher = voucherRepository.findByCodeAndStatus(code, VoucherStatus.ACTIVE)
                .orElseThrow(() -> new AppException(ErrorCode.VOUCHER_NOT_FOUND));

        // 3. Validate Điều kiện cơ bản
        LocalDateTime now = LocalDateTime.now();
        if (voucher.getValidFrom().isAfter(now) || voucher.getValidTo().isBefore(now)) {
            throw new AppException(ErrorCode.VOUCHER_EXPIRED);
        }

        if (voucher.getUsageLimit() > 0 && voucher.getUsedCount() >= voucher.getUsageLimit()) {
            throw new AppException(ErrorCode.VOUCHER_OUT_OF_STOCK);
        }

        if (originalPrice.compareTo(voucher.getMinOrderAmount()) < 0) {
            throw new AppException(ErrorCode.ORDER_VALUE_NOT_MET);
        }

        // 4. Validate riêng tư (Nếu voucher chỉ dành cho user cụ thể)
        // Check bảng voucher_issuances nếu cần thiết

        // 5. Kiểm tra user đã dùng mã này chưa (Chống spam mã 1 lần)
//        boolean alreadyUsed = transactionRepository.existsByUserIdAndVoucherIdAndStatus(
//                userId, voucher.getId(), TransactionStatus.PAID
//        );
//        if (alreadyUsed) {
//            throw new AppException(ErrorCode.VOUCHER_ALREADY_USED);
//        }

        // 6. Tính toán tiền giảm
        BigDecimal discount = BigDecimal.ZERO;
        if (voucher.getDiscountType() == DiscountType.FIXED) {
            discount = voucher.getDiscountValue();
        } else {
            // Tính phần trăm
            discount = originalPrice.multiply(voucher.getDiscountValue().divide(BigDecimal.valueOf(100)));
            // Cắt trần (Max discount)
            if (voucher.getMaxDiscountAmount() != null && discount.compareTo(voucher.getMaxDiscountAmount()) > 0) {
                discount = voucher.getMaxDiscountAmount();
            }
        }

        // Đảm bảo không giảm quá giá gốc (Âm tiền)
        if (discount.compareTo(originalPrice) > 0) {
            discount = originalPrice;
        }

        return PriceCalculationResponse.builder()
                .originalPrice(originalPrice)
                .discountAmount(discount)
                .finalPrice(originalPrice.subtract(discount))
                .voucherCode(voucher.getCode())
                .voucherId(voucher.getId())
                .isValid(true)
                .message("Áp dụng mã giảm giá thành công")
                .build();
    }


}
