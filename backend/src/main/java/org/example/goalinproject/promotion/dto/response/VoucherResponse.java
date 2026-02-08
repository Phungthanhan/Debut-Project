package org.example.goalinproject.promotion.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;

@Data
@Builder
public class VoucherResponse {
    private String code;
    private String description; // VD: "Giảm 10% tối đa 50k"
    private BigDecimal discountValue;
    private String type; // PERCENT / FIXED
    private BigDecimal minOrderAmount;
    @JsonProperty("isEligible")
    private boolean isEligible; // Có đủ điều kiện dùng cho đơn này không?
    private String reason; // Tại sao không dùng được
}