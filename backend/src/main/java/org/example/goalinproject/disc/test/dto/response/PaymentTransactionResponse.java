package org.example.goalinproject.disc.test.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentTransactionResponse {

    @JsonProperty("transaction_id")
    private Long transactionId;

    private String status; // pending, paid...

    @JsonProperty("mock_message")
    private String mockMessage; // Tin nhắn hướng dẫn (VD: "Đợi 10s...")

    @JsonProperty("payment_url")
    private String paymentUrl; // Dùng cho VNPAY (Frontend sẽ redirect vào link này)
}