package org.example.goalinproject.promotion.dto.response;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;

@Data
@Builder
public class VoucherStatsResponse {
    private Long totalUsed;           // Tổng số lần đã dùng
    private Integer remainingUsage;   // Số lượt còn lại (null nếu vô hạn)
    private BigDecimal totalDiscountAmount; // Tổng tiền đã "đốt" (giảm giá)
}