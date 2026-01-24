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

    // SỬA: Đổi thành ManyToOne vì 1 Event có thể tạo ra 2 Reward (cho Referrer và Referee)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "referral_event_id")
    private ReferralEvent referralEvent;

    @Column(name = "reward_type")
    private String rewardType; // 'cash', 'voucher', 'point'

    // THÊM: Liên kết với bảng voucher_issuances (nếu reward_type là 'voucher')
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "voucher_issuance_id")
    private VoucherIssuance voucherIssuance;

    // THÊM: Thời điểm được cấp thưởng (Thay thế cho created_at)
    @Column(name = "granted_at")
    private LocalDateTime grantedAt;

    // THÊM: Người nhận thưởng (beneficiary_user_id)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "beneficiary_user_id")
    private User beneficiary;

    // THÊM: Vai trò người nhận lúc đó (referrer/referee)
    @Column(name = "beneficiary_role")
    private String beneficiaryRole;

    @Column(name = "reward_value")
    private BigDecimal rewardValue;

    @Column(name = "is_settled")
    private Boolean isSettled;

    // THÊM: Thời điểm thanh toán/quy đổi xong (với tiền mặt)
    @Column(name = "settled_at")
    private LocalDateTime settledAt;

    // LƯU Ý: Đã xóa field 'createdAt' vì trong DB không có cột này.
}