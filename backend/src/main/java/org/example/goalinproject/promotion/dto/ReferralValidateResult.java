// File: ReferralValidateResult.java
package org.example.goalinproject.promotion.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class ReferralValidateResult {
    private boolean valid;
    private BigDecimal discountAmount; // Số tiền người được giới thiệu (người mua) được giảm
    private String message;
    private Long referralCodeId;
}