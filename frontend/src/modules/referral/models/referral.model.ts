// Định nghĩa cấu trúc chung của Response từ Backend (Code 1000)
export interface ApiResponse<T> {
  code: number;
  message?: string;
  result: T;
}
export interface ReferralConfigDto {
  enableStudent: boolean;
  enableInstructor: boolean;
  studentRewardCash: number;
  instructorRewardPoint: number;
}

export interface ReferralLead {
  studentId: number;
  studentName: string;
  classTitle: string;
  leadStatus: string; 
  amount: number;
  createdAt: string;
}

export interface ReferralDashboardData {
  myCode: string;
  totalEarned: number;
  pendingAmount: number;
  totalInvited: number;
  monthlyUsage?: number;
  successCount: number;
  pendingCount: number;
  cancelledCount: number;
  
  recentLeads: ReferralLead[];
}

export interface ReferralCodeMgmt {
  id: number;
  code: string;
  ownerName: string;
  ownerRole: string;
  ownerStatus: string;
  isActive: boolean;
  usageCount: number;
  successCount: number;
  pendingCount: number;
  cancelledCount: number;
}
export interface Campaign {
  id: number;
  name: string;
  isActive: boolean;
  startAt: string;
  endAt: string;
}
export interface RewardRule {
  id: number | null;
  campaignId: number | null;
  beneficiaryType: string;
  rewardType: string;
  rewardValue: number;
  conditionJson: string | null;
  isActive: boolean;
}