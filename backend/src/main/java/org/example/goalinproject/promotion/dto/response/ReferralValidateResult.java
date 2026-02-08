package org.example.goalinproject.promotion.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ReferralValidateResult {
    private boolean valid;
    private BigDecimal discountAmount;
    private String message;
    private Long id;

    // 🔥 [MỚI] Để phân biệt Referral thật hay Hidden Voucher
    // Values: "REFERRAL", "VOUCHER"
    private String type;
}