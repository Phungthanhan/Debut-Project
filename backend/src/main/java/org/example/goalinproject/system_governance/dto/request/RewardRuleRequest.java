package org.example.goalinproject.system_governance.dto.request;

import lombok.Data;
import org.example.goalinproject.referral.enums.BeneficiaryType;
import org.example.goalinproject.referral.enums.RewardType;
import java.math.BigDecimal;

@Data
public class RewardRuleRequest {
    private Long campaignId; // Bắt buộc khi tạo mới
    private BeneficiaryType beneficiaryType; // REFERRER hoặc REFEREE
    private RewardType rewardType; // CASH, VOUCHER, POINT
    private BigDecimal rewardValue; // Số tiền / Điểm
    private String conditionJson; // Ví dụ: {"major": "IT"}
    private Boolean isActive;
}