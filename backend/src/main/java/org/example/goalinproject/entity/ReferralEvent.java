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

    @Column(name = "referral_code_id")
    private Long referralCodeId;

    // 🔥 QUAN TRỌNG: Tên biến là referrerId (khớp với Repo bên dưới)
    @Column(name = "referrer_user_id")
    private Long referrerId;

    // 🔥 QUAN TRỌNG: Tên biến là refereeId
    @Column(name = "referee_user_id")
    private Long refereeId;

    @Column(name = "payment_transaction_id")
    private Long paymentTransactionId;

    @Column(name = "event_type")
    private String eventType;

    @Column(name = "created_at")
    private LocalDateTime createdAt;
}