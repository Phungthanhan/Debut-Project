package org.example.goalinproject.coaching_group.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CoachingPaymentResponse {
    private Long transactionId;
    private String status;
    private String message;
}
