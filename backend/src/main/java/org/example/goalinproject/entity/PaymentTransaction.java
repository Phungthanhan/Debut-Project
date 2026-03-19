package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import org.example.goalinproject.promotion.enums.TransactionStatus; // Enum status
import org.example.goalinproject.enrollment.enums.TransactionType; // Enum type
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "payment_transactions")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class PaymentTransaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 🔥 NO-RELATION FIELDS
    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "student_id")
    private Long studentId;

    @Column(name = "class_id")
    private Long classId;

    @Column(name = "package_id")
    private Long packageId;

    @Column(name = "coaching_session_id")
    private Long coachingSessionId; // 🔥 Thêm dòng này

    @Column(name = "disc_test_attempt_id")
    private Long discTestAttemptId;

    // 🔥 PROMOTION FIELDS
    @Column(name = "voucher_issuance_id")
    private Long voucherIssuanceId;

    // [THÊM MỚI DÒNG NÀY] Dùng cho voucher chung/công khai
    @Column(name = "voucher_id")
    private Long voucherId;

    @Column(name = "referral_code_id")
    private Long referralCodeId;

    // --- PAYMENT INFO ---
    @Column(name = "amount", nullable = false)
    private BigDecimal amount;

    @Column(name = "original_amount")
    private BigDecimal originalAmount;

    @Column(name = "currency")
    @Builder.Default
    private String currency = "VND";

    @Column(name = "provider")
    private String provider; // VNPAY, MOMO...

    @Column(name = "txn_ref", unique = true)
    private String txnRef; // Mã đơn hàng phía mình

    @Column(name = "transaction_no")
    private String transactionNo; // Mã giao dịch phía VNPAY

    @Column(name = "bank_code")
    private String bankCode;

    @Enumerated(EnumType.STRING)
    @Column(name = "transaction_type", nullable = false)
    private TransactionType transactionType;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private TransactionStatus status;

    @Column(name = "payment_time")
    private LocalDateTime paymentTime;

    // --- AUDIT ---
    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
