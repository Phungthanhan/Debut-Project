package org.example.goalinproject.promotion.service;

import org.example.goalinproject.promotion.dto.ReferralValidateResult;
import org.example.goalinproject.promotion.dto.VoucherValidateResult;
import org.example.goalinproject.promotion.dto.VoucherResponse; // Import mới
import java.math.BigDecimal;
import java.util.List;

public interface PromotionService {
    VoucherValidateResult validateVoucher(String code, BigDecimal orderAmount);
    ReferralValidateResult validateReferral(String code, Long currentUserId);

    // 🔥 THÊM HÀM NÀY
    List<VoucherResponse> getAvailableVouchers(BigDecimal orderAmount);
}