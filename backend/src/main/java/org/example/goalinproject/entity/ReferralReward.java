package org.example.goalinproject.entity;


import jakarta.persistence.*;

import lombok.*;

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


// 🔥 REFACTOR: Lưu ID thay vì Object

    @Column(name = "referral_event_id")
    private Long referralEventId;


    @Column(name = "reward_type")
    private String rewardType;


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
