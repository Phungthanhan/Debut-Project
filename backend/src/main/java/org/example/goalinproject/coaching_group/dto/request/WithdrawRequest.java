package org.example.goalinproject.coaching_group.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class WithdrawRequest {
    private BigDecimal amount;

    @JsonProperty("bankName")
    private String bankName; // Ánh xạ vào cột bank_code trong DB

    @JsonProperty("accountNumber")
    private String accountNumber;

    @JsonProperty("accountName")
    private String accountName;

    @JsonProperty("otp") // 🔥 Thêm trường nhận OTP từ Frontend
    private String otp;
}
