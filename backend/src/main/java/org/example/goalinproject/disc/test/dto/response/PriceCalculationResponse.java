package org.example.goalinproject.disc.test.dto.response;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class PriceCalculationResponse {
    private BigDecimal originalPrice;
    private BigDecimal discountAmount;
    private BigDecimal finalPrice;
    private String voucherCode;
    private Long voucherId;
    private boolean isValid;
    private String message; // VD: "Mã giảm giá hợp lệ", "Mã đã hết hạn"
}
