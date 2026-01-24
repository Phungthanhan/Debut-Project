package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "referral_events")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReferralEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // QUAN HỆ: Mã giới thiệu được sử dụng
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "referral_code_id")
    private ReferralCode referralCode;

    // QUAN HỆ: Người giới thiệu (Referrer) - Link tới bảng Users
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "referrer_user_id")
    private User referrer;

    // QUAN HỆ: Người được giới thiệu (Referee/Người mua) - Link tới bảng Users
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "referee_user_id")
    private User referee;

    // QUAN HỆ: Giao dịch thanh toán kích hoạt sự kiện này
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payment_transaction_id")
    private PaymentTransaction paymentTransaction;

    // Loại sự kiện (Ví dụ: 'purchase', 'register', 'milestone')
    @Column(name = "event_type")
    private String eventType;

    @Column(name = "created_at")
    private LocalDateTime createdAt;
}