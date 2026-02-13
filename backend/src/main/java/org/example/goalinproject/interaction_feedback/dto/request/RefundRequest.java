package org.example.goalinproject.interaction_feedback.dto.request;

import lombok.Data;

@Data
public class RefundRequest {
    private Long transactionId; // ID giao dịch muốn hoàn
    private Double amount;
    private String reason;
}
