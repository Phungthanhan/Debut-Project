package org.example.goalinproject.entity;

import jakarta.persistence.*;
import lombok.*;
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

    // 🔥 REFACTOR
    @Column(name = "campaign_id")
    private Long campaignId;

    @Column(name = "beneficiary_type")
    private String beneficiaryType;

    @Column(name = "reward_type")
    private String rewardType;

    @Column(name = "reward_value")
    private BigDecimal rewardValue;

    @Column(name = "condition_json", columnDefinition = "TEXT")
    private String conditionJson;

    @Column(name = "is_active")
    private Boolean isActive;
}