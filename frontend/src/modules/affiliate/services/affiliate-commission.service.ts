import request from '@/shared/services/request';
import type { ApiResponse } from './affiliate.service';

export interface CommissionHistoryResponse {
  order_id: number;
  level_from: number;
  net_amount: number;
  status: string; // "PENDING", "SETTLED"
}

class AffiliateCommissionService {
  // 4.4 Lịch sử hoa hồng cá nhân
  getMyCommissions() {
    return request.get<any, ApiResponse<CommissionHistoryResponse[]>>('/commissions/me');
  }
}

export default new AffiliateCommissionService();