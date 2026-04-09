package org.example.goalinproject.system_governance.dto.request;

import lombok.Data;
import java.math.BigDecimal;
import org.example.goalinproject.referral.enums.BeneficiaryType;
import org.example.goalinproject.referral.enums.RewardType;

@Data
public class RewardRuleRequest {
    private Long campaignId;         // Bắt buộc khi tạo mới
    private BeneficiaryType beneficiaryType; // REFERRER hoặc REFEREE
    private RewardType rewardType;           // CASH, VOUCHER, REPUTATION_SCORE
    private BigDecimal rewardValue;          // 50000 (VNĐ) hoặc 10 (Điểm)
    private String conditionJson;            // Ví dụ: {"owner_role": "INSTRUCTOR"}
    private Boolean isActive;
}