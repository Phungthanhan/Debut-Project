package org.example.goalinproject.promotion.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.entity.ReferralCode;
import org.example.goalinproject.entity.Voucher;
import org.example.goalinproject.promotion.dto.ReferralValidateResult;
import org.example.goalinproject.promotion.dto.VoucherValidateResult;
import org.example.goalinproject.promotion.service.PromotionService;
import org.example.goalinproject.repository.ReferralCodeRepository;
import org.example.goalinproject.repository.VoucherRepository;
import org.example.goalinproject.system_governance.service.SystemConfigService;

// 🔥 IMPORT ENUMS (QUAN TRỌNG)
import org.example.goalinproject.promotion.enums.DiscountType;
import org.example.goalinproject.promotion.enums.VoucherStatus;

import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class PromotionServiceImpl implements PromotionService {

    private final VoucherRepository voucherRepo;
    private final ReferralCodeRepository referralRepo;
    private final SystemConfigService systemConfigService;

    // ========================================================================
    // 1. XỬ LÝ VOUCHER (MÃ GIẢM GIÁ)
    // ========================================================================
    @Override
    public VoucherValidateResult validateVoucher(String code, BigDecimal orderAmount) {
        // [A] CHECK TOGGLE
        if (!systemConfigService.isFeatureEnabled("FEATURE_VOUCHER")) {
            return new VoucherValidateResult(false, BigDecimal.ZERO, "Hệ thống Voucher đang bảo trì.", null);
        }

        // [B] TÌM TRONG DB
        Voucher voucher = voucherRepo.findByCode(code)
                .orElseThrow(() -> new RuntimeException("Mã giảm giá không tồn tại"));

        // [C] VALIDATE CHI TIẾT

        // 1. Check Trạng thái (SỬA LỖI ENUM TẠI ĐÂY)
        // Dùng so sánh Enum '!=' thay vì String.equals
        if (voucher.getStatus() != VoucherStatus.ACTIVE) {
            throw new RuntimeException("Mã giảm giá không khả dụng (Trạng thái: " + voucher.getStatus() + ")");
        }

        // 2. Check Thời gian
        LocalDateTime now = LocalDateTime.now();
        if (voucher.getValidFrom() != null && now.isBefore(voucher.getValidFrom())) {
            throw new RuntimeException("Mã giảm giá chưa đến đợt áp dụng.");
        }
        if (voucher.getValidTo() != null && now.isAfter(voucher.getValidTo())) {
            throw new RuntimeException("Mã giảm giá đã hết hạn.");
        }

        // 3. Check Số lượng
        if (voucher.getUsageLimit() != null && voucher.getUsedCount() >= voucher.getUsageLimit()) {
            throw new RuntimeException("Mã giảm giá đã hết lượt sử dụng.");
        }

        // 4. Check Đơn tối thiểu
        if (voucher.getMinOrderAmount() != null && orderAmount.compareTo(voucher.getMinOrderAmount()) < 0) {
            throw new RuntimeException("Đơn hàng phải từ " +
                    String.format("%,.0f", voucher.getMinOrderAmount()) + "đ mới được áp dụng.");
        }

        // [D] TÍNH TOÁN TIỀN GIẢM (SỬA LỖI ENUM TẠI ĐÂY)
        BigDecimal discountAmount = BigDecimal.ZERO;

        if (voucher.getDiscountType() == DiscountType.FIXED) {
            // Giảm cố định
            discountAmount = voucher.getDiscountValue();
        }
        else if (voucher.getDiscountType() == DiscountType.PERCENT) {
            // Giảm theo %
            discountAmount = orderAmount.multiply(voucher.getDiscountValue()).divide(BigDecimal.valueOf(100));

            // Check Giảm tối đa
            if (voucher.getMaxDiscountAmount() != null &&
                    discountAmount.compareTo(voucher.getMaxDiscountAmount()) > 0) {
                discountAmount = voucher.getMaxDiscountAmount();
            }
        }

        // Chặn âm tiền
        if (discountAmount.compareTo(orderAmount) > 0) {
            discountAmount = orderAmount;
        }

        return new VoucherValidateResult(true, discountAmount, "Áp dụng mã thành công", voucher.getId());
    }

    // ========================================================================
    // 2. XỬ LÝ REFERRAL (MÃ GIỚI THIỆU)
    // ========================================================================
    @Override
    public ReferralValidateResult validateReferral(String code, Long currentUserId) {
        if (!systemConfigService.isFeatureEnabled("FEATURE_REFERRAL")) {
            return new ReferralValidateResult(false, BigDecimal.ZERO, "Chương trình giới thiệu đang tạm dừng.", null);
        }

        ReferralCode referral = referralRepo.findByCode(code)
                .orElseThrow(() -> new RuntimeException("Mã giới thiệu không hợp lệ"));

        // Check active (ReferralCode dùng Boolean isActive chứ không phải Enum Status)
        if (!Boolean.TRUE.equals(referral.getIsActive())) {
            throw new RuntimeException("Mã giới thiệu này đã bị khóa.");
        }

        // Check tự nhập mã của mình
        if (referral.getOwner() != null && referral.getOwner().getId().equals(currentUserId)) {
            throw new RuntimeException("Bạn không thể nhập mã giới thiệu của chính mình.");
        }

        // Tạm thời fix cứng, sau này lấy từ Rule
        BigDecimal rewardAmount = new BigDecimal("50000");

        return new ReferralValidateResult(true, rewardAmount, "Mã giới thiệu hợp lệ. Giảm 50.000đ", referral.getId());
    }
}