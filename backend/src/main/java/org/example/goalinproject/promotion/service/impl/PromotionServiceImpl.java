package org.example.goalinproject.promotion.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.entity.ReferralCode;
import org.example.goalinproject.entity.Voucher;
import org.example.goalinproject.promotion.dto.ReferralValidateResult;
import org.example.goalinproject.promotion.dto.VoucherResponse;
import org.example.goalinproject.promotion.dto.VoucherValidateResult;
import org.example.goalinproject.promotion.service.PromotionService;
import org.example.goalinproject.repository.ReferralCodeRepository;
import org.example.goalinproject.repository.VoucherRepository;
import org.example.goalinproject.system_governance.service.SystemConfigService;
import org.example.goalinproject.promotion.enums.DiscountType;
import org.example.goalinproject.promotion.enums.VoucherStatus;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PromotionServiceImpl implements PromotionService {

    private final VoucherRepository voucherRepo;
    private final ReferralCodeRepository referralRepo;
    private final SystemConfigService systemConfigService;

    // 1. VALIDATE VOUCHER
    @Override
    public VoucherValidateResult validateVoucher(String code, BigDecimal orderAmount) {
        // [A] Feature Flag
        if (!systemConfigService.isFeatureEnabled("FEATURE_VOUCHER")) {
            return new VoucherValidateResult(false, BigDecimal.ZERO, "Tính năng voucher đang bảo trì.", null);
        }

        // [B] Find Voucher
        Voucher voucher = voucherRepo.findByCode(code)
                .orElseThrow(() -> new RuntimeException("Mã giảm giá không tồn tại"));
        // [C] Validate Rules
        // 1. Status
        if (voucher.getStatus() != VoucherStatus.ACTIVE) {
            throw new RuntimeException("Mã giảm giá không khả dụng.");
        }

        // 2. Time
        LocalDateTime now = LocalDateTime.now();
        if (voucher.getValidFrom() != null && now.isBefore(voucher.getValidFrom())) {
            throw new RuntimeException("Mã chưa đến thời gian hiệu lực.");
        }
        if (voucher.getValidTo() != null && now.isAfter(voucher.getValidTo())) {
            throw new RuntimeException("Mã đã hết hạn sử dụng.");
        }

        // 3. Usage Limit
        if (voucher.getUsageLimit() != null && voucher.getUsedCount() >= voucher.getUsageLimit()) {
            throw new RuntimeException("Mã đã hết lượt sử dụng.");
        }

        // 4. Min Order Amount
        if (voucher.getMinOrderAmount() != null && orderAmount.compareTo(voucher.getMinOrderAmount()) < 0) {
            throw new RuntimeException("Đơn hàng chưa đủ điều kiện tối thiểu (" +
                    String.format("%,.0f", voucher.getMinOrderAmount()) + "đ).");
        }

        BigDecimal discountAmount = BigDecimal.ZERO;
        if (voucher.getDiscountType() == DiscountType.FIXED) {
            discountAmount = voucher.getDiscountValue();
        } else if (voucher.getDiscountType() == DiscountType.PERCENT) {
            discountAmount = orderAmount.multiply(voucher.getDiscountValue()).divide(BigDecimal.valueOf(100));
            if (voucher.getMaxDiscountAmount() != null && discountAmount.compareTo(voucher.getMaxDiscountAmount()) > 0) {
                discountAmount = voucher.getMaxDiscountAmount();
            }
        }
        if (discountAmount.compareTo(orderAmount) > 0) discountAmount = orderAmount;

        return new VoucherValidateResult(true, discountAmount, "Áp dụng thành công", voucher.getId());
    }

    @Override
    public ReferralValidateResult validateReferral(String code, Long currentUserId) {
        if (!systemConfigService.isFeatureEnabled("FEATURE_REFERRAL")) {
            return new ReferralValidateResult(false, BigDecimal.ZERO, "Tính năng đang bảo trì.", null, "NONE");
        }

        // ---------------------------------------------------------
        // BƯỚC 1: Ưu tiên tìm trong bảng Referral Code (Mã giới thiệu)
        // ---------------------------------------------------------
        Optional<ReferralCode> referralOpt = referralRepo.findByCode(code);

        if (referralOpt.isPresent()) {
            ReferralCode referral = referralOpt.get();
            if (!Boolean.TRUE.equals(referral.getIsActive())) {
                throw new RuntimeException("Mã giới thiệu đã bị khóa.");
            }
            if (referral.getOwner() != null && referral.getOwner().getId().equals(currentUserId)) {
                throw new RuntimeException("Bạn không thể nhập mã của chính mình.");
            }

            BigDecimal rewardAmount = new BigDecimal("50000");
            return new ReferralValidateResult(true, rewardAmount, "Mã giới thiệu hợp lệ", referral.getId(), "REFERRAL");
        }

        // ---------------------------------------------------------
        // BƯỚC 2: Nếu không phải Referral -> Check xem có phải Voucher không
        // ---------------------------------------------------------
        Optional<Voucher> voucherOpt = voucherRepo.findByCode(code);

        if (voucherOpt.isPresent()) {
            Voucher voucher = voucherOpt.get();

            // ⛔️ RULE QUAN TRỌNG: Nếu là Voucher CÔNG KHAI (Visible=True) -> CHẶN
            if (Boolean.TRUE.equals(voucher.getIsVisible())) {
                throw new RuntimeException("Đây là mã công khai, vui lòng chọn trong danh sách ưu đãi phía trên.");
            }

            // ✅ Nếu là Voucher ẨN (Visible=False) -> Kiểm tra tính hợp lệ cơ bản
            if (voucher.getStatus() != VoucherStatus.ACTIVE) throw new RuntimeException("Mã ưu đãi không khả dụng.");

            LocalDateTime now = LocalDateTime.now();
            if (voucher.getValidFrom() != null && now.isBefore(voucher.getValidFrom())) {
                throw new RuntimeException("Mã chưa đến thời gian hiệu lực.");
            }
            if (voucher.getValidTo() != null && now.isAfter(voucher.getValidTo())) {
                throw new RuntimeException("Mã ưu đãi đã hết hạn.");
            }
            if (voucher.getUsageLimit() != null && voucher.getUsedCount() >= voucher.getUsageLimit()) {
                throw new RuntimeException("Mã đã hết lượt sử dụng.");
            }

            // Trả về type VOUCHER để Frontend tự động điền vào ô Voucher
            return new ReferralValidateResult(true, BigDecimal.ZERO, "Mã ưu đãi đặc biệt hợp lệ", voucher.getId(), "VOUCHER");
        }

        throw new RuntimeException("Mã không tồn tại hoặc không hợp lệ.");
    }
    @Override
    public List<VoucherResponse> getAvailableVouchers(BigDecimal orderAmount) {
        List<Voucher> allVouchers = voucherRepo.findAll();
        LocalDateTime now = LocalDateTime.now();

        return allVouchers.stream()
                .filter(v -> v.getStatus() == VoucherStatus.ACTIVE)
                // 🔥 Đảm bảo Dropdown chỉ hiện mã công khai
                .filter(v -> Boolean.TRUE.equals(v.getIsVisible()))
                .filter(v -> v.getValidFrom().isBefore(now) && v.getValidTo().isAfter(now))
                .map(v -> {
                    boolean isEligible = true;
                    String reason = "";

                    if (v.getMinOrderAmount() != null && orderAmount.compareTo(v.getMinOrderAmount()) < 0) {
                        isEligible = false;
                        reason = "Đơn tối thiểu " + String.format("%,.0f", v.getMinOrderAmount());
                    }

                    if (v.getUsageLimit() != null && v.getUsedCount() >= v.getUsageLimit()) {
                        isEligible = false;
                        reason = "Đã hết lượt";
                    }

                    return VoucherResponse.builder()
                            .code(v.getCode())
                            .description(v.getDiscountType() == DiscountType.PERCENT
                                    ? "Giảm " + v.getDiscountValue() + "%"
                                    : "Giảm " + String.format("%,.0f", v.getDiscountValue()) + "đ")
                            .discountValue(v.getDiscountValue())
                            .type(v.getDiscountType().name())
                            .minOrderAmount(v.getMinOrderAmount())
                            .isEligible(isEligible)
                            .reason(reason)
                            .build();
                })
                .collect(Collectors.toList());
    }
}