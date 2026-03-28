import request from '@/shared/services/request';

// Định nghĩa chuẩn xác kiểu dữ liệu trả về từ API 5.2
export interface AffiliateStatsResponse {
  total_leads: number;
  conversion_rate: number;
  pending_commission: number;
}

export interface ApiResponse<T> {
  code: number;
  message: string;
  result: T;
}

class AffiliateService {
  // API 5.2: Lấy số liệu Dashboard cho CTV
  getDashboardStats() {
    return request.get<any, ApiResponse<AffiliateStatsResponse>>('/dashboard/affiliates/me');
  }
}

export default new AffiliateService();