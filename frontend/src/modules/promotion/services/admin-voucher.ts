// frontend/src/modules/promotion/services/admin-voucher.ts
import request from '@/shared/services/request';
import type { Voucher, VoucherSearchParams, VoucherStats } from '../models/voucher';

// 1. Định nghĩa lại Type Response
interface ApiResponse<T> {
  code: number;
  message: string;
  result: T;
}

interface PageResponse<T> {
  content: T[];
  totalPages: number;
  totalElements: number;
  size: number;
  number: number;
}

export const AdminVoucherAPI = {
  // --- 1. GET LIST ---
  getList(params: VoucherSearchParams) {
    const cleanParams = {
      page: params.page || 1,
      limit: params.limit || 10,
      keyword: params.keyword || undefined,
      status: params.status || undefined
    };
    // 🔥 FIX LỖI: Ép kiểu về Promise<ApiResponse...> thay vì AxiosResponse
    return request.get('/admin/vouchers', { params: cleanParams }) as unknown as Promise<ApiResponse<PageResponse<Voucher>>>;
  },

  // --- 2. CREATE ---
  create(data: Partial<Voucher>) {
    return request.post('/admin/vouchers', data) as unknown as Promise<ApiResponse<Voucher>>;
  },

  // --- 3. UPDATE ---
  update(id: number, data: Partial<Voucher>) {
    return request.put(`/admin/vouchers/${id}`, data) as unknown as Promise<ApiResponse<Voucher>>;
  },

  // --- 4. DETAIL ---
  getDetail(id: number) {
    return request.get(`/admin/vouchers/${id}`) as unknown as Promise<ApiResponse<Voucher>>;
  },

  // --- 5. STATS ---
  getStats(id: number) {
    return request.get(`/admin/vouchers/${id}/stats`) as unknown as Promise<ApiResponse<VoucherStats>>;
  },

  // --- 6. ACTIONS ---
  activate(id: number) { 
    return request.post(`/admin/vouchers/${id}/activate`) as unknown as Promise<ApiResponse<any>>; 
  },
  
  pause(id: number) { 
    return request.post(`/admin/vouchers/${id}/pause`) as unknown as Promise<ApiResponse<any>>; 
  },
  
  disable(id: number) { 
    return request.post(`/admin/vouchers/${id}/disable`) as unknown as Promise<ApiResponse<any>>; 
  }
};