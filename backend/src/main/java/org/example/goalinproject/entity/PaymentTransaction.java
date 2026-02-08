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

    // 🔥 QUAN TRỌNG: Link tới User (Tài khoản login) thay vì StudentProfile
    // Lý do: Để check lịch sử mua hàng ngay cả khi chưa cập nhật Profile
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // 🔥 OPTIONAL: Vẫn giữ link tới Student để tiện query cho module LMS (nếu có)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id")
    private StudentProfiles student;

    // --- CÁC LOẠI SẢN PHẨM (POLYMORPHIC) ---
    // Giao dịch này trả tiền cho cái gì? (Chỉ 1 trong các cái này được not null)

    @Column(name = "class_id")
    private Long classId; // Lưu ID lớp nếu mua lớp

    @Column(name = "disc_test_attempt_id")
    private Long discTestAttemptId; // Lưu ID bài test nếu mua bài test

    // --- THÔNG TIN TIỀN TỆ ---

    @Column(name = "amount", nullable = false)
    private BigDecimal amount; // 🔥 Số tiền thực tế user phải trả (Final Amount)

    @Column(name = "original_amount")
    private BigDecimal originalAmount; // Giá gốc trước khi giảm (để hiện report: "Đã tiết kiệm được bao nhiêu")

    @Column(name = "currency")
    private String currency = "VND";

    // --- THÔNG TIN KHUYẾN MÃI ---

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "voucher_issuance_id")
    private VoucherIssuance voucherIssuance; // Voucher đã dùng

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "referral_code_id")
    private ReferralCode referralCode; // Mã giới thiệu đã dùng

    // --- CỔNG THANH TOÁN (VNPAY/MOMO) ---

    @Column(name = "provider")
    private String provider; // VNPAY, MOMO, BANK_TRANSFER

    @Column(name = "txn_ref", unique = true)
    private String txnRef; // Mã đơn hàng nội bộ gửi sang VNPAY (VD: ORD_170238123)

    @Column(name = "transaction_no")
    private String transactionNo; // Mã giao dịch phía VNPAY trả về (VD: 12345678)

    @Column(name = "bank_code")
    private String bankCode; // Ngân hàng thanh toán (VD: NCB, VCB)

    // --- TRẠNG THÁI ---

    @Enumerated(EnumType.STRING)
    @Column(name = "transaction_type", nullable = false)
    private TransactionType transactionType; // CLASS, DISC, WORKSHOP...

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private org.example.goalinproject.promotion.enums.TransactionStatus status; // PENDING, PAID, FAILED...

    @Column(name = "payment_time")
    private LocalDateTime paymentTime; // Thời gian thanh toán thành công

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}