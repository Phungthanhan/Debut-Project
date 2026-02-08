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

    // ========================================================================
    // 1. VALIDATE VOUCHER (Logic User Mới + JSON Condition)
    // ========================================================================
    @Override
    public VoucherValidateResult validateVoucher(String code, BigDecimal orderAmount, Long packageId, User currentUser) {
        // [A] Feature Flag
        if (!systemConfigService.isFeatureEnabled("FEATURE_VOUCHER")) {
            return new VoucherValidateResult(false, BigDecimal.ZERO, "Tính năng voucher đang bảo trì.", null);
        }

        // [B] Find Voucher
        Voucher voucher = voucherRepo.findByCode(code)
                .orElseThrow(() -> new RuntimeException("Mã giảm giá không tồn tại"));

        // [C] Validate Basic Rules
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

        // [D] 🔥 VALIDATE ADVANCED CONDITIONS (JSONB)
        org.example.goalinproject.promotion.dto.request.VoucherCondition conditions = voucher.getConditions();
        if (conditions != null) {
            // Check 1: Gói áp dụng (Allowed Packages)
            if (conditions.getAllowedPackageIds() != null && !conditions.getAllowedPackageIds().isEmpty()) {
                if (packageId == null || !conditions.getAllowedPackageIds().contains(packageId)) {
                    throw new RuntimeException("Mã này không áp dụng cho khóa học/gói dịch vụ bạn chọn.");
                }
            }

            // Check 2: Email Domain (VD: FPT Student)
            if (conditions.getAllowedEmailDomains() != null && !conditions.getAllowedEmailDomains().isEmpty()) {
                if (currentUser == null) throw new RuntimeException("Vui lòng đăng nhập để sử dụng mã này.");
                String email = currentUser.getEmail().toLowerCase();
                boolean isDomainValid = conditions.getAllowedEmailDomains().stream().anyMatch(email::endsWith);
                if (!isDomainValid) {
                    throw new RuntimeException("Mã này chỉ dành riêng cho email thuộc tổ chức: " + conditions.getAllowedEmailDomains());
                }
            }

            // Check 3: New User Only (Khách hàng mới)
            if (Boolean.TRUE.equals(conditions.getIsNewUserOnly())) {
                if (currentUser == null) throw new RuntimeException("Vui lòng đăng nhập.");

                // Check lịch sử mua hàng thành công (PAID)
                boolean hasPaidOrders = paymentRepo.existsByUserIdAndStatus(
                        currentUser.getId(),
                        TransactionStatus.PAID
                );

                if (hasPaidOrders) {
                    throw new RuntimeException("Mã này chỉ dành cho khách hàng lần đầu thanh toán.");
                }
            }
        }

        // [E] Calculate Discount
        BigDecimal discountAmount = BigDecimal.ZERO;
        if (voucher.getDiscountType() == DiscountType.FIXED) {
            discountAmount = voucher.getDiscountValue();
        } else if (voucher.getDiscountType() == DiscountType.PERCENT) {
            discountAmount = orderAmount.multiply(voucher.getDiscountValue()).divide(BigDecimal.valueOf(100));
            // Check Max Discount (Giảm tối đa)
            if (voucher.getMaxDiscountAmount() != null && discountAmount.compareTo(voucher.getMaxDiscountAmount()) > 0) {
                discountAmount = voucher.getMaxDiscountAmount();
            }
        }

        // Không giảm quá giá trị đơn
        if (discountAmount.compareTo(orderAmount) > 0) discountAmount = orderAmount;

        return new VoucherValidateResult(true, discountAmount, "Áp dụng thành công", voucher.getId());
    }

    // ========================================================================
    // 2. VALIDATE REFERRAL (Có logic fallback sang Hidden Voucher)
    // ========================================================================
    @Override
    public ReferralValidateResult validateReferral(String code, Long currentUserId) {
        if (!systemConfigService.isFeatureEnabled("FEATURE_REFERRAL")) {
            return new ReferralValidateResult(false, BigDecimal.ZERO, "Tính năng đang bảo trì.", null, "NONE");
        }

        // --- BƯỚC 1: Tìm trong bảng Referral Code ---
        Optional<ReferralCode> referralOpt = referralRepo.findByCode(code);

        if (referralOpt.isPresent()) {
            ReferralCode referral = referralOpt.get();
            if (!Boolean.TRUE.equals(referral.getIsActive())) {
                throw new RuntimeException("Mã giới thiệu đã bị khóa.");
            }
            if (referral.getOwner() != null && referral.getOwner().getId().equals(currentUserId)) {
                throw new RuntimeException("Bạn không thể nhập mã của chính mình.");
            }

            BigDecimal rewardAmount = new BigDecimal("50000"); // Hardcode hoặc lấy từ Config
            return new ReferralValidateResult(true, rewardAmount, "Mã giới thiệu hợp lệ", referral.getId(), "REFERRAL");
        }

        // --- BƯỚC 2: Nếu không phải Referral -> Check Hidden Voucher ---
        Optional<Voucher> voucherOpt = voucherRepo.findByCode(code);

        if (voucherOpt.isPresent()) {
            Voucher voucher = voucherOpt.get();

            // ⛔️ RULE: Nếu là Voucher CÔNG KHAI (Visible=True) -> CHẶN (Bắt user chọn từ list)
            if (Boolean.TRUE.equals(voucher.getIsVisible())) {
                throw new RuntimeException("Đây là mã công khai, vui lòng chọn trong danh sách ưu đãi phía trên.");
            }

            // ✅ Nếu là Voucher ẨN -> Check hợp lệ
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

            // Trả về type VOUCHER để Frontend xử lý
            return new ReferralValidateResult(true, BigDecimal.ZERO, "Mã ưu đãi đặc biệt hợp lệ", voucher.getId(), "VOUCHER");
        }

        throw new RuntimeException("Mã không tồn tại hoặc không hợp lệ.");
    }

    // ========================================================================
    // 3. GET AVAILABLE VOUCHERS (Cho Dropdown List)
    // ========================================================================
    @Override
    public List<VoucherResponse> getAvailableVouchers(BigDecimal orderAmount) {
        List<Voucher> allVouchers = voucherRepo.findAll();
        LocalDateTime now = LocalDateTime.now();

        return allVouchers.stream()
                .filter(v -> v.getStatus() == VoucherStatus.ACTIVE)
                // 🔥 Chỉ hiện voucher công khai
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
    @Override
    public List<VoucherResponse> getMyVouchers(Long userId) {
        // 1. Lấy Voucher Công khai (Public) còn hạn
        List<Voucher> publicVouchers = voucherRepo.findPublicActiveVouchers(LocalDateTime.now());

        // 2. Lấy Voucher Riêng tư (Private) được cấp cho User này
        List<Voucher> privateVouchers = new ArrayList<>();
        Optional<StudentProfiles> studentOpt = studentRepo.findByUserId(userId);

        if (studentOpt.isPresent()) {
            // Tìm trong bảng issuance xem student này có voucher nào chưa dùng (usedAt == null)
            List<VoucherIssuance> issuances = issuanceRepo.findByStudentId(studentOpt.get().getId());

            privateVouchers = issuances.stream()
                    .filter(i -> i.getUsedAt() == null) // Chỉ lấy cái chưa dùng
                    .map(VoucherIssuance::getVoucher)
                    .collect(Collectors.toList());
        }

        // 3. Gộp lại (Dùng Set để loại trùng lặp nếu có)
        Set<Voucher> allVouchers = new HashSet<>();
        allVouchers.addAll(publicVouchers);
        allVouchers.addAll(privateVouchers);

        // 4. Map sang Response
        return allVouchers.stream()
                .filter(v -> v.getStatus() == VoucherStatus.ACTIVE) // Chỉ lấy voucher còn active
                .sorted(Comparator.comparing(Voucher::getDiscountValue).reversed()) // Sắp xếp giảm giá nhiều nhất lên đầu
                .map(this::mapToVoucherResponse) // 🔥 Gọi hàm Mapper bên dưới
                .collect(Collectors.toList());
    }

    // ========================================================================
    // 🔥 [MỚI] HÀM MAPPER (FIX LỖI CANNOT FIND SYMBOL)
    // ========================================================================
    private VoucherResponse mapToVoucherResponse(Voucher v) {
        boolean isEligible = true; // Mặc định hiển thị là khả dụng trong ví
        String reason = "";

        // Logic mô tả
        String desc = v.getDiscountType() == DiscountType.PERCENT
                ? "Giảm " + v.getDiscountValue() + "%"
                : "Giảm " + String.format("%,.0f", v.getDiscountValue()) + "đ";

        if (v.getMaxDiscountAmount() != null) {
            desc += " (Tối đa " + String.format("%,.0f", v.getMaxDiscountAmount()) + "đ)";
        }

        return VoucherResponse.builder()
                .code(v.getCode())
                .description(desc)
                .discountValue(v.getDiscountValue())
                .type(v.getDiscountType().name())
                .minOrderAmount(v.getMinOrderAmount())
                .isEligible(isEligible)
                .reason(reason)
                // Bạn có thể thêm field validTo vào VoucherResponse để hiển thị HSD
                // .validTo(v.getValidTo())
                .build();
    }
}