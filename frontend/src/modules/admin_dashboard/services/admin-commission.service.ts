import request from '@/shared/services/request';

export interface ApiResponse<T> {
  code: number;
  message: string;
  result: T;
}

export interface PagedResponse<T> {
  content: T[];
  total_elements: number;
}

export interface AdminTransactionResponse {
  id: number;
  order_id: number;
  beneficiary_user_id: number;
  level_from: number;
  gross_amount: number;
  tax_deducted_amount: number;
  net_amount: number;
  status: string; // "PENDING", "SETTLED"
  created_at: string;
}

class AdminCommissionService {
  // 4.5 Sổ cái hệ thống (Có phân trang)
  getTransactions(params: { page: number; size: number; status?: string; startDate?: string; endDate?: string }) {
    return request.get<any, ApiResponse<PagedResponse<AdminTransactionResponse>>>('/admin/commissions/transactions', { params });
  }

  // 4.6 Duyệt trả tiền (Từng ID)
  settleTransaction(id: number) {
    return request.post<any, ApiResponse<any>>(`/admin/commissions/transactions/${id}/settle`);
  }
}

export default new AdminCommissionService();