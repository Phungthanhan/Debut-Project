// frontend/src/modules/system_governance/models/referral.model.ts
export interface ReferralCampaign {
  id: number;
  name: string;
  description?: string;
  startAt: string; // ISO String
  endAt: string;
  isActive: boolean;
}

export interface ReferralCode {
  id: number;
  code: string;
  ownerName: string;
  ownerEmail: string;
  ownerRole: string; // 'INSTRUCTOR' | 'STUDENT'
  usageCount: number;
  isActive: boolean;
}

export interface RewardRule {
  id: number;
  campaignId: number;
  rewardType: 'CASH' | 'VOUCHER' | 'REPUTATION_SCORE';
  rewardValue: number;
  conditionJson: string; // Điều kiện JSON (VD: "{ minOrder: 200000 }")
  isActive: boolean;
  beneficiaryRole: string; // 'REFERRER' | 'REFEREE'
}

export interface RevenueStats {
  totalRevenue: number;
  totalCommission: number;
  conversionRate: number;
}

export interface TopReferrer {
  rank: number;
  fullName: string;
  email: string;
  totalReferred: number;
  totalCommission: number;
}

// DTO cho Form tạo/sửa
export interface CreateCampaignDto {
  name: string;
  description: string;
  startAt: string;
  endAt: string;
  isActive: boolean;
}

export interface UpdateRewardRuleDto {
  rewardValue: number;
  conditionJson: string;
  isActive: boolean;
}