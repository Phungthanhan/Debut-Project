package org.example.goalinproject.coaching_group.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PaymentRedirectResponse {
    private String status; // "PENDING_DEPOSIT" hoặc "CONFIRMED"

    @JsonProperty("bookingId")
    private Long bookingId;

    @JsonProperty("paymentUrl")
    private String paymentUrl; // Sẽ null nếu trả đủ bằng Ví Refund, có link nếu cần sang VNPAY
}
