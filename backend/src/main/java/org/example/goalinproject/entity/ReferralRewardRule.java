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

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "campaign_id")
    private ReferralCampaign campaign;

    @Column(name = "beneficiary_type")
    private String beneficiaryType; // referrer (người GT), referee (người đc GT)

    @Column(name = "reward_type")
    private String rewardType; // cash, voucher, point

    @Column(name = "reward_value")
    private BigDecimal rewardValue;

    @Column(name = "condition_json", columnDefinition = "TEXT")
    private String conditionJson; // Điều kiện kích hoạt

    @Column(name = "is_active")
    private Boolean isActive;
}