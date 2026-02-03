package org.example.goalinproject.promotion.service;

import org.example.goalinproject.promotion.dto.ReferralValidateResult;
import org.example.goalinproject.promotion.dto.VoucherValidateResult;
import java.math.BigDecimal;

public interface PromotionService {
    VoucherValidateResult validateVoucher(String code, BigDecimal orderAmount);
    ReferralValidateResult validateReferral(String code, Long currentUserId);
}