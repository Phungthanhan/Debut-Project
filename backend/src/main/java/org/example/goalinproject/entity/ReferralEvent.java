package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import org.example.goalinproject.referral.enums.ReferralEventType; // Import Enum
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

    @Column(name = "referral_code_id")
    private Long referralCodeId;

    @Column(name = "referrer_user_id")
    private Long referrerId;

    @Column(name = "referee_user_id")
    private Long refereeId;

    @Column(name = "payment_transaction_id")
    private Long paymentTransactionId;

    // 🔥 REFACTOR: Chuyển sang Enum
    @Enumerated(EnumType.STRING)
    @Column(name = "event_type")
    private ReferralEventType eventType;

    @Column(name = "created_at")
    private LocalDateTime createdAt;
}