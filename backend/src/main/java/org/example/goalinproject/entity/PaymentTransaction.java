package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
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

    // QUAN HỆ: Người thanh toán (Học viên)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id")
    private StudentProfiles student;


    // QUAN HỆ: Mã giới thiệu được áp dụng (Thay vì chỉ lưu Long id, nên map Entity để lấy info người sở hữu)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "referral_code_id")
    private ReferralCode referralCode;

    // QUAN HỆ: Voucher sử dụng (nếu có)
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "voucher_issuance_id")
    private VoucherIssuance voucherIssuance;

    @Column(name = "amount")
    private BigDecimal amount;

    // THÊM: Loại giao dịch (Rất quan trọng vì DB có Check constraint)
    // Giá trị: 'CLASS', 'DISC', 'WORKSHOP'
    @Column(name = "transaction_type")
    private String transactionType;

    @Column(name = "status")
    private String status; // 'paid', 'refunded', 'failed'

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    // THÊM: Thời gian cập nhật
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}