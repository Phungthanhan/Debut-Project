package org.example.goalinproject.promotion.service;

import org.example.goalinproject.entity.User;
import org.example.goalinproject.promotion.dto.response.ReferralValidateResult;
import org.example.goalinproject.promotion.dto.response.VoucherResponse;
import org.example.goalinproject.promotion.dto.response.VoucherValidateResult;

import java.math.BigDecimal;
import java.util.List;

public interface PromotionService {
    VoucherValidateResult validateVoucher(String code, BigDecimal orderAmount, Long packageId, User currentUser);
    ReferralValidateResult validateReferral(String code, Long currentUserId);
    List<VoucherResponse> getAvailableVouchers(BigDecimal orderAmount);
    List<VoucherResponse> getMyVouchers(Long userId);
    void restoreVoucher(Long issuanceId, Long transactionId);
}