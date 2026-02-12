package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import org.example.goalinproject.enrollment.enums.TransactionType;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "payment_transactions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 🔥 REFACTOR: Chỉ lưu userId (Long)
    @Column(name = "user_id", nullable = false)
    private Long userId;

    // 🔥 REFACTOR: Chỉ lưu studentId (Long)
    @Column(name = "student_id")
    private Long studentId;

    @Column(name = "class_id")
    private Long classId;

    @Column(name = "disc_test_attempt_id")
    private Long discTestAttemptId;

    @Column(name = "amount", nullable = false)
    private BigDecimal amount;

    @Column(name = "original_amount")
    private BigDecimal originalAmount;

    @Column(name = "currency")
    private String currency = "VND";

    // 🔥 REFACTOR: Chỉ lưu ID của VoucherIssuance
    @Column(name = "voucher_issuance_id")
    private Long voucherIssuanceId;

    // 🔥 REFACTOR: Chỉ lưu ID của ReferralCode (Bảng referral_codes)
    // Hoặc lưu mã String code (VD: "KHANG123") tùy logic, nhưng ở đây tôi map theo ID bảng referral_codes
    @Column(name = "referral_code_id")
    private Long referralCodeId;

    // Nếu muốn lưu String code trực tiếp để dễ đọc (Denormalization) thì dùng:
    // @Column(name = "referral_code")
    // private String referralCode;

    @Column(name = "provider")
    private String provider;

    @Column(name = "txn_ref", unique = true)
    private String txnRef;

    @Column(name = "transaction_no")
    private String transactionNo;

    @Column(name = "bank_code")
    private String bankCode;

    @Enumerated(EnumType.STRING)
    @Column(name = "transaction_type", nullable = false)
    private TransactionType transactionType;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private org.example.goalinproject.promotion.enums.TransactionStatus status;

    @Column(name = "payment_time")
    private LocalDateTime paymentTime;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}