package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import org.example.goalinproject.interaction_feedback.enums.RefundType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "refund_requests")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RefundRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "transaction_id")
    private Long transactionId;

    @Column(name = "payment_transaction_id")
    private Long paymentTransactionId;

    @Column(name = "requester_user_id")
    private Long requesterUserId;

    @Enumerated(EnumType.STRING)
    @Column(name = "request_type")
    private RefundType requestType;

    @Column(columnDefinition = "TEXT")
    private String reason;

    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    private RefundStatus status; // PENDING, APPROVED, REJECTED

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (status == null) {
            status = RefundStatus.UNDER_REVIEW;
        }
    }

    public enum RefundStatus {SUBMITTED, UNDER_REVIEW, AWAITING_DECISION, DECIDED, CANCELLED}
}