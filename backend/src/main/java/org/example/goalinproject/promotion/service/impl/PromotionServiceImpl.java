package org.example.goalinproject.promotion.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.common.exception.AppException;
import org.example.goalinproject.common.exception.ErrorCode;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.promotion.dto.request.VoucherCondition;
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
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class PromotionServiceImpl implements PromotionService {

    private final VoucherRepository voucherRepo;
    private final ReferralCodeRepository referralRepo;
    private final SystemConfigService systemConfigService;
    private final PaymentTransactionRepository paymentRepo;

    private final VoucherIssuanceRepository issuanceRepo;
    private final StudentProfileRepository studentRepo;
    private final VoucherHistoryLogRepository voucherHistoryLogRepository;
    private final StudentProfileRepository studentProfileRepository;


    // ========================================================================
    // 1. VALIDATE VOUCHER
    // ========================================================================
    @Override
    public VoucherValidateResult validateVoucher(String code, BigDecimal orderAmount, Long packageId, User currentUser) {
        if (code == null || code.trim().isEmpty()) {
            return new VoucherValidateResult(false, BigDecimal.ZERO, "Không có mã giảm giá", null);
        }

        if (!systemConfigService.isFeatureEnabled("FEATURE_VOUCHER")) {
            return new VoucherValidateResult(false, BigDecimal.ZERO, "Tính năng voucher đang bảo trì.", null);
        }

        Voucher voucher = voucherRepo.findByCode(code)
                .orElseThrow(() -> new AppException(ErrorCode.VOUCHER_NOT_FOUND));

        if (voucher.getStatus() != VoucherStatus.ACTIVE) throw new AppException(ErrorCode.VOUCHER_NOT_FOUND);

        LocalDateTime now = LocalDateTime.now();
        if (voucher.getValidFrom() != null && now.isBefore(voucher.getValidFrom())) throw new AppException(ErrorCode.INVALID_VOUCHER);
        if (voucher.getValidTo() != null && now.isAfter(voucher.getValidTo())) throw new AppException(ErrorCode.VOUCHER_EXPIRED);
        if (voucher.getUsageLimit() != null && voucher.getUsedCount() >= voucher.getUsageLimit()) throw new AppException(ErrorCode.VOUCHER_OUT_OF_STOCK);

        if (voucher.getMinOrderAmount() != null && orderAmount.compareTo(voucher.getMinOrderAmount()) < 0) {
            throw new AppException(ErrorCode.ORDER_VALUE_NOT_MET);
        }

        // ==========================================================
        // 🔥 BỔ SUNG LỚP BẢO VỆ 1: CHỐNG XÀI CHÙA MÃ ẨN (PRIVATE VOUCHER)
        // ==========================================================
        // Lấy thông tin Student để check (Bắt buộc phải có để đối chiếu)
        Long studentId = null;
        if (currentUser != null) {
            studentId = studentProfileRepository.findByUserId(currentUser.getId())
                    .map(StudentProfiles::getId).orElse(null);
        }

        if (Boolean.FALSE.equals(voucher.getIsVisible())) {
            if (studentId == null) throw new AppException(ErrorCode.UNAUTHENTICATED);

            // Nếu là voucher ẩn, chỉ những người có tên trong bảng Issuance (Được CSKH cấp) mới được xài
            boolean isIssuedToMe = issuanceRepo.existsByVoucherIdAndStudentId(voucher.getId(), studentId);
            if (!isIssuedToMe) {
                throw new AppException(ErrorCode.VOUCHER_NOT_APPLICABLE);
            }
        }

        // Kiểm tra các Conditions nâng cao
        VoucherCondition conditions = voucher.getConditions();
        if (conditions != null) {
            if (conditions.getAllowedPackageIds() != null && !conditions.getAllowedPackageIds().isEmpty()) {
                if (packageId == null || !conditions.getAllowedPackageIds().contains(packageId)) {
                    throw new AppException(ErrorCode.VOUCHER_NOT_APPLICABLE);
                }
            }
            if (conditions.getAllowedEmailDomains() != null && !conditions.getAllowedEmailDomains().isEmpty()) {
                if (currentUser == null) throw new AppException(ErrorCode.UNAUTHENTICATED);
                String email = currentUser.getEmail().toLowerCase();
                boolean isDomainValid = conditions.getAllowedEmailDomains().stream().anyMatch(email::endsWith);
                if (!isDomainValid) throw new AppException(ErrorCode.VOUCHER_NOT_APPLICABLE);
            }
            if (Boolean.TRUE.equals(conditions.getIsNewUserOnly())) {
                if (currentUser == null) throw new AppException(ErrorCode.UNAUTHENTICATED);
                boolean hasPaidOrders = paymentRepo.existsByUserIdAndStatus(currentUser.getId(), TransactionStatus.PAID);
                if (hasPaidOrders) throw new AppException(ErrorCode.VOUCHER_NOT_APPLICABLE);
            }

            // ==========================================================
            // 🔥 BỔ SUNG LỚP BẢO VỆ 2: CHỐNG SPAM MÃ (MAX USAGE PER USER)
            // ==========================================================
            // Cần thêm trường Integer maxUsagePerUser vào class VoucherCondition của bạn
            /* if (conditions.getMaxUsagePerUser() != null && conditions.getMaxUsagePerUser() > 0) {
                if (studentId == null) throw new AppException(ErrorCode.UNAUTHENTICATED);
                long timesUsed = issuanceRepo.countByVoucherIdAndStudentIdAndUsedAtIsNotNull(voucher.getId(), studentId);
                if (timesUsed >= conditions.getMaxUsagePerUser()) {
                    throw new AppException(ErrorCode.VOUCHER_OUT_OF_STOCK, "Bạn đã hết lượt sử dụng mã này");
                }
            }
            */
        }

        // Tính toán số tiền được giảm
        BigDecimal discountAmount = BigDecimal.ZERO;
        if (voucher.getDiscountType() == DiscountType.FIXED) {
            discountAmount = voucher.getDiscountValue();
        } else if (voucher.getDiscountType() == DiscountType.PERCENT) {
            discountAmount = orderAmount.multiply(voucher.getDiscountValue()).divide(BigDecimal.valueOf(100));
            if (voucher.getMaxDiscountAmount() != null && discountAmount.compareTo(voucher.getMaxDiscountAmount()) > 0) {
                discountAmount = voucher.getMaxDiscountAmount();
            }
        }

        // Đảm bảo không giảm lố giá trị đơn hàng
        if (discountAmount.compareTo(orderAmount) > 0) discountAmount = orderAmount;

        return new VoucherValidateResult(true, discountAmount, "Áp dụng thành công", voucher.getId());
    }
    // 2. VALIDATE REFERRAL
    @Override
    public ReferralValidateResult validateReferral(String code, Long currentUserId) {
        if (code == null || code.trim().isEmpty()) {
            return new ReferralValidateResult(false, BigDecimal.ZERO, "Không có mã giới thiệu", null, "NONE");
        }

        if (!systemConfigService.isFeatureEnabled("FEATURE_REFERRAL")) return new ReferralValidateResult(false, BigDecimal.ZERO, "Bảo trì.", null, "NONE");

        Optional<ReferralCode> referralOpt = referralRepo.findByCode(code);
        if (referralOpt.isPresent()) {
            ReferralCode referral = referralOpt.get();
            if (!Boolean.TRUE.equals(referral.getIsActive())) throw new AppException(ErrorCode.INVALID_VOUCHER);
            if (referral.getOwnerId().equals(currentUserId)) throw new AppException(ErrorCode.SELF_ACTION_NOT_ALLOWED);

            return new ReferralValidateResult(true, BigDecimal.ZERO, "Hợp lệ", referral.getId(), "REFERRAL");
        }

        Optional<Voucher> voucherOpt = voucherRepo.findByCode(code);
        if (voucherOpt.isPresent()) {
            Voucher voucher = voucherOpt.get();
            if (Boolean.TRUE.equals(voucher.getIsVisible())) throw new AppException(ErrorCode.INVALID_VOUCHER); // Bắt lỗi mã public không được nhập tại đây
            if (voucher.getStatus() != VoucherStatus.ACTIVE) throw new AppException(ErrorCode.VOUCHER_NOT_FOUND);

            return new ReferralValidateResult(true, BigDecimal.ZERO, "Mã ưu đãi hợp lệ", voucher.getId(), "VOUCHER");
        }

        throw new AppException(ErrorCode.VOUCHER_NOT_FOUND);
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
    @Transactional
    public void restoreVoucher(Long issuanceId, Long transactionId) {
        if (issuanceId == null) return;

        issuanceRepo.findById(issuanceId).ifPresent(issuance -> {
            issuance.setUsedAt(null); // Mở khóa Issuance
            issuanceRepo.save(issuance);

            voucherRepo.findById(issuance.getVoucherId()).ifPresent(voucher -> {
                // Trừ đi 1 lượt đã dùng
                int newCount = (voucher.getUsedCount() == null || voucher.getUsedCount() <= 0) ? 0 : voucher.getUsedCount() - 1;
                voucher.setUsedCount(newCount);

                // Mở lại ACTIVE nếu voucher từng bị khóa vì hết lượt
                if (voucher.getStatus() == org.example.goalinproject.promotion.enums.VoucherStatus.DISABLED
                        && voucher.getUsageLimit() != null
                        && newCount < voucher.getUsageLimit()) {
                    voucher.setStatus(org.example.goalinproject.promotion.enums.VoucherStatus.ACTIVE);
                }
                voucherRepo.save(voucher);

                // 🔥 ĐÃ FIX: Đổi tên biến thành 'historyLog' để không đụng hàng với Slf4j
                VoucherHistoryLog historyLog = new VoucherHistoryLog();
                historyLog.setVoucherId(voucher.getId());
                historyLog.setVoucherIssuanceId(issuance.getId());
                historyLog.setStudentId(issuance.getStudentId());
                historyLog.setAction("RESTORED");
                historyLog.setReferenceTxnId(transactionId);
                historyLog.setNote("Phục hồi lượt dùng do Giao dịch #" + transactionId + " bị hủy/hoàn tiền.");
                voucherHistoryLogRepository.save(historyLog); // Sửa gọi lưu đúng tên biến

                // Lúc này Java sẽ hiểu 'log' dưới đây là của hệ thống
                log.info("Đã phục hồi và ghi log cho Voucher ID: {}", voucher.getId());
            });
        });
    }
}