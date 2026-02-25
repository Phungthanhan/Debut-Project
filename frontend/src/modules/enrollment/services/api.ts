// FILE: src/modules/enrollment/services/api.ts
import request from '@/shared/services/request';
import type { 
  ApiResponse, 
  BookingPayload, 
  BookingResponse, 
  Package, 
  PackageDetail, 
  MyClass, 
  PageResponse,
  PackageSearchParams, 
  JoinInfo,
  ClassDetail,
  Voucher
} from '../models';

export const EnrollmentAPI = {
  getPackages(params: PackageSearchParams) {
    const cleanParams = {
      page: params.page || 1,
      limit: params.limit || 10,
      type_code: params.type_code || undefined,
      search: params.search || undefined
    };
    return request.get<ApiResponse<PageResponse<Package>>>('/enrollment/packages', { params: cleanParams });
  },

  getPackageDetail(id: number) {
    return request.get<ApiResponse<PackageDetail>>(`/enrollment/packages/${id}`);
  },

  // 🔥 THÊM HÀM NÀY CHO BOOKING WIZARD
  getAvailableVouchers(orderAmount: number) {
    return request.get<ApiResponse<Voucher[]>>('/promotion/available-vouchers', { 
      params: { orderAmount } 
    });
  },

  createBooking(payload: BookingPayload) {
    return request.post<ApiResponse<BookingResponse>>('/enrollment/bookings', payload);
  },
  validateVoucher(code: string, classId: number) {
    return request.get(`/promotion/validate-voucher`, { 
      params: { code, classId } // Lưu ý: Backend có thể cần check theo amount chứ không phải classId, tùy logic PromotionService
    });
  },

  validateReferral(code: string) {
    return request.get(`/promotion/validate-referral`, { 
      params: { code } 
    });
  },

  // 🔥 FIX LỖI TẠI ĐÂY: Thêm params vào hàm này
  getMyClasses(params: { page?: number; limit?: number } = {}) {
    return request.get<ApiResponse<PageResponse<MyClass>>>('/enrollment/my/classes', { params });
  },

  getJoinInfo(classId: number) {
    return request.post<ApiResponse<JoinInfo>>(`/classes/${classId}/join`);
  },

  getClassDetail(classId: number) {
    return request.get<ApiResponse<ClassDetail>>(`/classes/${classId}`);
  },
  verifyPayment: async (queryParams: any) => {
    return await request.get('/enrollment/vnpay-return', {
      params: queryParams
    });
  }
};