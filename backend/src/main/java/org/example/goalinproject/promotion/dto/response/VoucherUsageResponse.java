package org.example.goalinproject.promotion.dto.response;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class VoucherUsageResponse {
    private Long id;
    private String studentName;
    private String issuedReason; // Frontend của bạn đang dùng trường này để hiển thị Tên Lớp/Gói
    private LocalDateTime usedAt;
    private BigDecimal orderAmount;
}