import request from '@/shared/services/request';

// 1. Định nghĩa cấu trúc chung của Response từ Backend (Code 1000)
export interface ApiResponse<T> {
  code: number;
  message?: string;
  result: T;
}

export interface ReferralLead {
  studentId: number;
  studentName: string;
  classTitle: string;
  leadStatus: 'NEW' | 'PENDING' | 'PAID' | 'CANCELLED';
  amount: number;
  createdAt: string;
}

export interface ReferralDashboardData {
  myCode: string;
  totalEarned: number;
  pendingAmount: number;
  totalInvited: number;
  monthlyUsage?: number; // Optional vì có thể null
  recentLeads: ReferralLead[];
}

export const ReferralAPI = {
  getDashboard() {
    // Vì Interceptor đã bóc data, nên kiểu trả về là Promise<ApiResponse<...>>
    return request.get<any, ApiResponse<ReferralDashboardData>>('/referral/dashboard');
  },
  
  getMyLeads() {
    return request.get<any, ApiResponse<ReferralLead[]>>('/referral/my-leads');
  },
  getAllReferrals() {
  return request.get('/referral/admin/list');
},
toggleReferral(id: number) {
  return request.put(`/referral/admin/${id}/toggle`);
}
};