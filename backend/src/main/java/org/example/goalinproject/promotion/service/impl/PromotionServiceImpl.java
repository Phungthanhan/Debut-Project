package org.example.goalinproject.promotion.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.promotion.dto.response.ReferralValidateResult;
import org.example.goalinproject.promotion.dto.response.VoucherResponse;
import org.example.goalinproject.promotion.dto.response.VoucherValidateResult;
import org.example.goalinproject.promotion.enums.DiscountType;
import org.example.goalinproject.promotion.enums.TransactionStatus;
import org.example.goalinproject.promotion.enums.VoucherStatus;
import org.example.goalinproject.promotion.service.PromotionService;
import org.example.goalinproject.repository.*;
import org.example.goalinproject.system_governance.service.SystemConfigService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PromotionServiceImpl implements PromotionService {

    private final VoucherRepository voucherRepo;
    private final ReferralCodeRepository referralRepo;
    private final SystemConfigService systemConfigService;
    private final PaymentTransactionRepository paymentRepo;

    private final VoucherIssuanceRepository issuanceRepo;
    private final StudentProfileRepository studentRepo;

    // ... (Giữ nguyên các hàm validateVoucher, validateReferral, getAvailableVouchers) ...
    // Copy lại toàn bộ hàm logic validate từ file cũ, KHÔNG CẦN SỬA vì chúng không dùng relation object nhiều.

    // ========================================================================
    // 1. VALIDATE VOUCHER
    // ========================================================================
    @Override
    public VoucherValidateResult validateVoucher(String code, BigDecimal orderAmount, Long packageId, User currentUser) {
        if (!systemConfigService.isFeatureEnabled("FEATURE_VOUCHER")) {
            return new VoucherValidateResult(false, BigDecimal.ZERO, "Tính năng voucher đang bảo trì.", null);
        }
        Voucher voucher = voucherRepo.findByCode(code).orElseThrow(() -> new RuntimeException("Mã giảm giá không tồn tại"));

        if (voucher.getStatus() != VoucherStatus.ACTIVE) throw new RuntimeException("Mã giảm giá không khả dụng.");
        LocalDateTime now = LocalDateTime.now();
        if (voucher.getValidFrom() != null && now.isBefore(voucher.getValidFrom())) throw new RuntimeException("Mã chưa đến thời gian hiệu lực.");
        if (voucher.getValidTo() != null && now.isAfter(voucher.getValidTo())) throw new RuntimeException("Mã đã hết hạn sử dụng.");
        if (voucher.getUsageLimit() != null && voucher.getUsedCount() >= voucher.getUsageLimit()) throw new RuntimeException("Mã đã hết lượt sử dụng.");
        if (voucher.getMinOrderAmount() != null && orderAmount.compareTo(voucher.getMinOrderAmount()) < 0) {
            throw new RuntimeException("Đơn hàng chưa đủ điều kiện tối thiểu.");
        }

        // Check Conditions (JSON)
        org.example.goalinproject.promotion.dto.request.VoucherCondition conditions = voucher.getConditions();
        if (conditions != null) {
            if (conditions.getAllowedPackageIds() != null && !conditions.getAllowedPackageIds().isEmpty()) {
                if (packageId == null || !conditions.getAllowedPackageIds().contains(packageId)) {
                    throw new RuntimeException("Mã này không áp dụng cho khóa học này.");
                }
            }
            if (conditions.getAllowedEmailDomains() != null && !conditions.getAllowedEmailDomains().isEmpty()) {
                if (currentUser == null) throw new RuntimeException("Vui lòng đăng nhập.");
                String email = currentUser.getEmail().toLowerCase();
                boolean isDomainValid = conditions.getAllowedEmailDomains().stream().anyMatch(email::endsWith);
                if (!isDomainValid) throw new RuntimeException("Mã này chỉ dành riêng cho tổ chức.");
            }
            if (Boolean.TRUE.equals(conditions.getIsNewUserOnly())) {
                if (currentUser == null) throw new RuntimeException("Vui lòng đăng nhập.");
                boolean hasPaidOrders = paymentRepo.existsByUserIdAndStatus(currentUser.getId(), TransactionStatus.PAID);
                if (hasPaidOrders) throw new RuntimeException("Mã này chỉ dành cho khách hàng mới.");
            }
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

    // ========================================================================
    // 2. VALIDATE REFERRAL
    // ========================================================================
    @Override
    public ReferralValidateResult validateReferral(String code, Long currentUserId) {
        if (!systemConfigService.isFeatureEnabled("FEATURE_REFERRAL")) return new ReferralValidateResult(false, BigDecimal.ZERO, "Bảo trì.", null, "NONE");

        Optional<ReferralCode> referralOpt = referralRepo.findByCode(code);
        if (referralOpt.isPresent()) {
            ReferralCode referral = referralOpt.get();
            if (!Boolean.TRUE.equals(referral.getIsActive())) throw new RuntimeException("Mã bị khóa.");
            if (referral.getOwnerId().equals(currentUserId)) throw new RuntimeException("Không thể tự nhập mã.");

            return new ReferralValidateResult(true, new BigDecimal("50000"), "Hợp lệ", referral.getId(), "REFERRAL");
        }

        // Check Hidden Voucher
        Optional<Voucher> voucherOpt = voucherRepo.findByCode(code);
        if (voucherOpt.isPresent()) {
            Voucher voucher = voucherOpt.get();
            if (Boolean.TRUE.equals(voucher.getIsVisible())) throw new RuntimeException("Mã công khai, chọn trong list.");
            if (voucher.getStatus() != VoucherStatus.ACTIVE) throw new RuntimeException("Mã không khả dụng.");
            // Basic Checks...
            return new ReferralValidateResult(true, BigDecimal.ZERO, "Mã ưu đãi hợp lệ", voucher.getId(), "VOUCHER");
        }

        throw new RuntimeException("Mã không tồn tại.");
    }

    // ========================================================================
    // 3. AVAILABLE VOUCHERS
    // ========================================================================
    @Override
    public List<VoucherResponse> getAvailableVouchers(BigDecimal orderAmount) {
        List<Voucher> allVouchers = voucherRepo.findAll();
        LocalDateTime now = LocalDateTime.now();

        return allVouchers.stream()
                .filter(v -> v.getStatus() == VoucherStatus.ACTIVE)
                .filter(v -> Boolean.TRUE.equals(v.getIsVisible()))
                .filter(v -> v.getValidFrom() == null || v.getValidFrom().isBefore(now))
                .filter(v -> v.getValidTo() == null || v.getValidTo().isAfter(now))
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
                    return mapToVoucherResponse(v, isEligible, reason);
                })
                .collect(Collectors.toList());
    }

    // ========================================================================
    // 🔥 4. GET MY VOUCHERS (FIX LOGIC ID REFERENCE)
    // ========================================================================
    @Override
    public List<VoucherResponse> getMyVouchers(Long userId) {
        // 1. Lấy Voucher Công khai
        List<Voucher> publicVouchers = voucherRepo.findPublicActiveVouchers(LocalDateTime.now());

        // 2. Lấy Voucher Riêng tư (Private)
        List<Voucher> privateVouchers = new ArrayList<>();
        Optional<StudentProfiles> studentOpt = studentRepo.findByUserId(userId);

        if (studentOpt.isPresent()) {
            // 🔥 Fix: Lấy list issuance, sau đó lấy list voucherId, rồi query voucher
            List<VoucherIssuance> issuances = issuanceRepo.findByStudentId(studentOpt.get().getId());

            // Lọc issuance chưa dùng
            List<Long> voucherIds = issuances.stream()
                    .filter(i -> i.getUsedAt() == null)
                    .map(VoucherIssuance::getVoucherId)
                    .collect(Collectors.toList());

            if(!voucherIds.isEmpty()) {
                privateVouchers = voucherRepo.findAllById(voucherIds);
            }
        }

        // 3. Gộp
        Set<Voucher> allVouchers = new HashSet<>();
        allVouchers.addAll(publicVouchers);
        allVouchers.addAll(privateVouchers);

        return allVouchers.stream()
                .filter(v -> v.getStatus() == VoucherStatus.ACTIVE)
                .sorted(Comparator.comparing(Voucher::getDiscountValue).reversed())
                .map(v -> mapToVoucherResponse(v, true, ""))
                .collect(Collectors.toList());
    }

    // Helper Mapper
    private VoucherResponse mapToVoucherResponse(Voucher v, boolean isEligible, String reason) {
        String desc = v.getDiscountType() == DiscountType.PERCENT
                ? "Giảm " + v.getDiscountValue() + "%"
                : "Giảm " + String.format("%,.0f", v.getDiscountValue()) + "đ";
        if (v.getMaxDiscountAmount() != null) desc += " (Tối đa " + String.format("%,.0f", v.getMaxDiscountAmount()) + "đ)";

        return VoucherResponse.builder()
                .code(v.getCode())
                .description(desc)
                .discountValue(v.getDiscountValue())
                .type(v.getDiscountType().name())
                .minOrderAmount(v.getMinOrderAmount())
                .isEligible(isEligible)
                .reason(reason)
                .build();
    }
}