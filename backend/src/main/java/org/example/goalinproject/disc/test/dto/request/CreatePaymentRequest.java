package org.example.goalinproject.disc.test.dto.request;

import lombok.Data;

@Data
public class CreatePaymentRequest {
    private Long discAttemptId;  // ID bài thi
    private String voucherCode;  // Mã voucher (Optional)
    private String bankCode;     // Mã ngân hàng (Optional)
}
