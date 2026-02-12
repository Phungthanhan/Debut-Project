// File: VoucherValidateResult.java
package org.example.goalinproject.promotion.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class VoucherValidateResult {
    private boolean valid;
    private BigDecimal discountAmount;
    private String message;
    private Long voucherId;
}