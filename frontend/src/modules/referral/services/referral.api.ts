import request from '@/modules/auth/utils/request'; // Hoặc đường dẫn request.ts chuẩn của bạn
import type { 
  ApiResponse, 
  ReferralDashboardData, 
  ReferralLead, 
  ReferralCodeMgmt, 
  ReferralConfigDto
} from '../models/referral.model';

export const referralService = {
  getDashboard() {
    return request.get<any, ApiResponse<ReferralDashboardData>>('/referral/dashboard');
  },
  
  getMyLeads() {
    return request.get<any, ApiResponse<ReferralLead[]>>('/referral/my-leads');
  },

  getAllReferrals() {
    return request.get<any, ApiResponse<ReferralCodeMgmt[]>>('/referral/admin/list');
  },

  toggleReferral(id: number) {
    return request.put(`/referral/admin/${id}/toggle`);
  },
  // Thêm hàm validate code
  validateCode(data: { referralCode: string; classId?: number | null }) {
    return request.post<any, ApiResponse<any>>('/referral/validate', data);
  },
  getDefaultConfig() {
    return request.get<any, ApiResponse<ReferralConfigDto>>('/referral/config');
  },
  updateDefaultConfig(payload: ReferralConfigDto) {
    return request.put<any, ApiResponse<any>>('/referral/config', payload);
  },
  fixLegacyCodes() {
    return request.post<any, ApiResponse<number>>('/referral/fix-legacy-codes');
  }

};