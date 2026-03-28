package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
import org.example.goalinproject.referral.enums.BeneficiaryType; // Import Enum
import org.example.goalinproject.referral.enums.RewardType;      // Import Enum
import java.math.BigDecimal;

@Entity
@Table(name = "referral_reward_rules")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReferralRewardRule {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "campaign_id")
    private Long campaignId;

    // 🔥 REFACTOR: Chuyển sang Enum
    @Enumerated(EnumType.STRING)
    @Column(name = "beneficiary_type")
    private BeneficiaryType beneficiaryType;

    // 🔥 REFACTOR: Chuyển sang Enum
    @Enumerated(EnumType.STRING)
    @Column(name = "reward_type")
    private RewardType rewardType;

    @Column(name = "reward_value")
    private BigDecimal rewardValue;

    @Column(name = "condition_json", columnDefinition = "TEXT")
    private String conditionJson;

    @Column(name = "is_active")
    private Boolean isActive;
}