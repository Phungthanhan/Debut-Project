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
  Voucher,
  WorkshopDetailResponse,
  CoachingSession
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

  // 🔥 API MỚI: Lấy chi tiết Workshop (Flatten Data)
  getWorkshopDetail(packageId: number) {
    return request.get<ApiResponse<WorkshopDetailResponse>>(`/enrollment/workshops/${packageId}/detail`);
  },

  getAvailableVouchers(orderAmount: number) {
    return request.get<ApiResponse<Voucher[]>>('/promotion/available-vouchers', { 
      params: { orderAmount } 
    });
  },

  createBooking(payload: BookingPayload) {
    return request.post<ApiResponse<BookingResponse>>('/enrollment/bookings', payload);
  },

 validateVoucher: (code: string, classId?: number, serviceId?: number, amount?: number) => {
    const params: any = { code };
    if (classId) params.classId = classId;
    if (serviceId) params.serviceId = serviceId;
    if (amount !== undefined) params.amount = amount;

    return request.get('/promotion/validate-voucher', { params });
  },

  validateReferral(code: string) {
    return request.get(`/promotion/validate-referral`, { 
      params: { code } 
    });
  },

  resolveRefund: (participationId: number) => {
    return request.post(`/enrollment/participations/${participationId}/resolve-refund`);
  },

  resolveTransfer: (participationId: number, newClassId: number) => {
    return request.post(`/enrollment/participations/${participationId}/resolve-transfer`, null, {
      params: { newClassId }
    });
  },

  getMyClasses(params: { page?: number; limit?: number } = {}) {
    return request.get<ApiResponse<PageResponse<MyClass>>>('/enrollment/my/classes', { params });
  },

  getJoinInfo(classId: number) {
    // Đổi thành GET và thêm /enrollment/.../join-info cho khớp BE
    return request.get<ApiResponse<JoinInfo>>(`/enrollment/classes/${classId}/join-info`);
  },

  getClassDetail(classId: number) {
    // Thêm /enrollment
    return request.get<ApiResponse<ClassDetail>>(`/enrollment/classes/${classId}`);
  },

  verifyPayment: async (queryParams: any) => {
    return await request.get('/enrollment/vnpay-return', {
      params: queryParams
    });
  },
  // 🔥 [MỚI] API COACHING 1-1
  
  // 1. Lấy danh sách các lớp Coaching chờ thanh toán
  getPendingCoachingPayments() {
    return request.get<ApiResponse<any[]>>('/enrollment/coaching/pending-payments');
  },

  // 2. Thanh toán cho một phiên Coaching cụ thể
  payForCoachingSession(sessionId: number, payload: { paymentMethod?: string, referralCode?: string }) {
    return request.post<ApiResponse<any>>(`/enrollment/coaching/${sessionId}/pay`, payload);
  },

  // 🔥 [THÊM MỚI] 3. Lấy danh sách Lịch học Coaching 1-1 của học viên
  getMyCoachingSchedule() {
    return request.get<ApiResponse<CoachingSession[]>>('/enrollment/coaching/my-schedule');
  },

  getPendingSurvey() {
    // Trả về null nếu không nợ bài nào
    return request.get<ApiResponse<any>>('/coaching-surveys/pending');
  },

  submitCoachingSurvey(surveyId: number, payload: { answers: { questionId: number, selectedOptionId: string }[] }) {
    return request.post<ApiResponse<any>>(`/coaching-surveys/${surveyId}/submit`, payload);
  },
// ==========================================
  // 🔥 API FEEDBACK LỚP HỌC (MỚI CHUYỂN SANG)
  // ==========================================
  
  // 1. Lấy danh sách câu hỏi theo classId
  getFeedbackQuestions(classId: number, params?: { type: string }) {
  return request.get<ApiResponse<any>>(`/feedback-questions/class/${classId}`, { params });
},

  // 2. Gửi form đánh giá
  submitClassFeedback(payload: { 
  classId: number, 
  targetType?: string, 
  classRating?: number,
  classRatingReason?: string,
  answers: { 
    questionId: number, 
    targetId?: number | null,
    answerRating?: number, 
    answerText?: string 
  }[] 
}) {
  return request.post<ApiResponse<any>>('/feedback-answers/submit', payload);
},

  // 3. Xem lại đánh giá đã gửi
  getMyClassFeedback(classId: number, params?: { type: string }) {
  return request.get<ApiResponse<any>>(`/feedback-answers/class/${classId}/my-response`, { params });
},
registerFreeClass(classId: number) {
    // Ép kiểu generic nếu cấu trúc bạn muốn là ApiResponse cơ bản
    return request.post<ApiResponse<any>>(`/enrollment/classes/${classId}/register`);
  },
  // 1. Lấy danh sách lớp có thể đổi (cùng gói, chưa khai giảng, còn chỗ)
  getAvailableClassesForReschedule(participationId: number) {
    return request.get<ApiResponse<any[]>>(`/enrollment/participations/${participationId}/available-classes-for-reschedule`);
  },

  // 2. Thực hiện đổi lịch sang lớp mới
  rescheduleClass(participationId: number, newClassId: number) {
    return request.post<ApiResponse<any>>(`/enrollment/participations/${participationId}/reschedule`, null, {
      params: { newClassId }
    });
  },
  // Thêm hàm này vào trong EnrollmentAPI
getWalletBalance() {
  return request.get<ApiResponse<{ availableCredit: number }>>('/wallet/balance');
},
};