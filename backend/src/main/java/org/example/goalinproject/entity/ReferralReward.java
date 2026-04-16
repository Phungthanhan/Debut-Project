package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import org.example.goalinproject.referral.enums.RewardType; // Import Enum
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "referral_rewards")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReferralReward {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "referral_event_id")
    private Long referralEventId;

    // 🔥 REFACTOR: Chuyển sang Enum
    @Enumerated(EnumType.STRING)
    @Column(name = "reward_type")
    private RewardType rewardType;

    @Column(name = "voucher_issuance_id")
    private Long voucherIssuanceId;

    @Column(name = "granted_at")
    private LocalDateTime grantedAt;

    @Column(name = "beneficiary_user_id")
    private Long beneficiaryId;

    @Column(name = "beneficiary_role")
    private String beneficiaryRole;

    @Column(name = "reward_value")
    private BigDecimal rewardValue;

    @Column(name = "is_settled")
    private Boolean isSettled;

    @Column(name = "settled_at")
    private LocalDateTime settledAt;
}