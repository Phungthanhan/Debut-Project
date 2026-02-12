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

    // 🔥 REFACTOR: Lưu ID thay vì Object
    @Column(name = "referral_code_id")
    private Long referralCodeId;

    @Column(name = "referrer_user_id")
    private Long referrerId;

    @Column(name = "referee_user_id")
    private Long refereeId;

    @Column(name = "payment_transaction_id")
    private Long paymentTransactionId;

    @Column(name = "event_type")
    private String eventType;

    @Column(name = "created_at")
    private LocalDateTime createdAt;
}