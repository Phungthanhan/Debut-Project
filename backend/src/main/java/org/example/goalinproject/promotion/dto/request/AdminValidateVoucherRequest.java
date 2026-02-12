package org.example.goalinproject.promotion.dto.request;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class AdminValidateVoucherRequest {
    private String code;
    private BigDecimal orderAmount;
    private Long studentId; // Optional: Để giả lập check điều kiện user
    private Long classId;   // Optional: Để giả lập check điều kiện gói
}