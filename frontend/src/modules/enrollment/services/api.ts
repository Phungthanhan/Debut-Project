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
  ClassDetail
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

  createBooking(payload: BookingPayload) {
    // Mapping: Frontend (snake_case) -> Backend Request (camelCase)
    const body = {
      classId: payload.class_id, 
      voucherCode: payload.voucher_code,
      referralCode: payload.referral_code
    };
    return request.post<ApiResponse<BookingResponse>>('/enrollment/bookings', body);
  },

  verifyPayment(params: any) {
    return request.get('/enrollment/vnpay-return', { params });
  },
  validateVoucher(code: string, classId: number) {
    return request.get(`/promotion/validate-voucher`, { 
      params: { code, classId } 
    });
  },
  validateReferral(code: string) {
    return request.get(`/promotion/validate-referral`, { 
      params: { code } 
    });
  },
  getMyClasses() {
    return request.get<ApiResponse<PageResponse<MyClass>>>('/enrollment/my/classes');
  },
  getClassDetail(classId: number) {
    return request.get<ApiResponse<ClassDetail>>(`/classes/${classId}`);
  },
  getJoinInfo(classId: number) {
    return request.get<ApiResponse<JoinInfo>>(`/classes/${classId}/join-info`);
  }
};