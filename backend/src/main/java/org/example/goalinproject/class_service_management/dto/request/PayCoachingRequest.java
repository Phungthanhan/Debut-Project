package org.example.goalinproject.class_service_management.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PayCoachingRequest {

    // Phương thức thanh toán: "WALLET" hoặc "VNPAY"
    private String paymentMethod;

    // Mã giới thiệu / Mã giảm giá (nếu học viên có nhập)
    private String referralCode;
}