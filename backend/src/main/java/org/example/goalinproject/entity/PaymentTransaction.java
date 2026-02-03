package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import org.example.goalinproject.enrollment.enums.PaymentStatus;
import org.example.goalinproject.enrollment.enums.TransactionType;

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

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id")
    private StudentProfiles student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "class_id")
    private ClassEntity teachingClass;

    @Column(name = "txn_ref", unique = true)
    private String txnRef;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "referral_code_id")
    private ReferralCode referralCode;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "voucher_issuance_id")
    private VoucherIssuance voucherIssuance;

    @Column(name = "amount")
    private BigDecimal amount; // Giá gốc

    // 🔥 [MỚI 1] Giá thực tế phải trả (Sau khi trừ voucher/referral)
    @Column(name = "final_amount")
    private BigDecimal finalAmount;

    // 🔥 [MỚI 2] Phương thức thanh toán (VNPAY, MOMO,...)
    @Column(name = "payment_method")
    private String paymentMethod;

    @Enumerated(EnumType.STRING)
    @Column(name = "transaction_type")
    private TransactionType transactionType;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private PaymentStatus status;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "payment_time")
    private LocalDateTime paymentTime;

    @PrePersist protected void onCreate() { createdAt = LocalDateTime.now(); }
    @PreUpdate protected void onUpdate() { updatedAt = LocalDateTime.now(); }
}