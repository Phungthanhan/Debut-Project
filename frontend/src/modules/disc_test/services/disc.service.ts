import request from '@/shared/services/request';

// Interface cho bài test hiển thị ở client
export interface DiscAvailableTemplate {
  id: number;
  code: string;
  title: string;
  description: string;
  price: number;
  coverUrl?: string; 
  // Bổ sung thêm các field chi tiết
  totalQuestions?: number;
  estimatedDuration?: number; // phút
  fullDescription?: string;
}

export interface DiscHistoryItem {
  id: number;
  test_title: string;       // API trả về test_title
  dominant_type: string | null; // API trả về dominant_type
  status: string;
  result_level: string;     // API trả về result_level
  created_at: string;       // API trả về created_at
}

export interface PaymentUrlResponse {
  payment_url: string;
  transactionId: number;
  status: string;
}

// [QUAN TRỌNG] Sửa lại Interface Summary sang snake_case
export interface DiscSummary {
  total_tests: number;      // Sửa từ totalTests -> total_tests
  latest_result?: DiscHistoryItem; // Sửa từ latestResult -> latest_result
}

export interface DiscSessionResponse {
  sessionId: string;
  status: string;
  startedAt: string;
}

export interface ApiResponse<T> {
  code: number;
  message: string;
  result: T;
}

export interface DiscInviteInfo {
  isValid: boolean;
  template: DiscAvailableTemplate;
  inviterName?: string; // Tên người mời (nếu có)
  companyName?: string; // Tên công ty (nếu có)
}

export interface DiscOption {
  id: number;
  content: string;
}

export interface DiscQuestion {
  id: number;
  content: string;
  options: DiscOption[];
}

// DTO cho câu trả lời gửi lên Server
export interface DiscAnswerItem {
  question_id: number;
  most_option_id: number | null;
  least_option_id: number | null;
}

export interface SyncDraftRequest {
  answers: DiscAnswerItem[];
}

export interface SubmitResponse {
  resultId: number;
  message: string;
}

export interface DiscScoreSet {
  D: number;
  I: number;
  S: number;
  C: number;
}

export interface PriceCalculationResult {
  originalPrice: number;
  discountAmount: number;
  finalPrice: number;
  voucherCode: string | null;
  isValid: boolean;
  message: string;
}

export interface DiscResultDetail {
  id: number;
  
  // [SỬA] Cấu trúc mới lồng nhau
  chart_data: Record<string, number>;
  
  scores: {
    most: DiscScoreSet;
    least: DiscScoreSet;
    diff: DiscScoreSet;
  };

  // Các trường UI tự map thêm (Optional)
  chartScores?: Record<string, number>; 
  flatScores?: DiscScoreSet; // Dùng để hiển thị list điểm số

  dominant_type?: string;
  detailed_report?: any;
  created_at: string;

  status?: string;
  // [THÊM 2 DÒNG NÀY VÀO]
  has_holland_test?: boolean; 
  linked_survey_id?: number;
}

export interface DiscEntitlement {
  access_level: 'BASIC' | 'FULL';
  isLocked: boolean;
}

// Response cho Payment
export interface PaymentTransaction {
  transactionId: number;
  status: 'PENDING' | 'PAID';
  mockMessage?: string;
}

class DiscClientService {
  // API 1: Lấy danh sách bài test khả dụng
  getAvailableTemplates() {
    return request.get<any, ApiResponse<DiscAvailableTemplate[]>>('/disc/templates/available', {
      headers: {
        'Skip-Auth-Redirect': 'true' // Báo cho Axios Interceptor biết: Đừng đá văng khách nếu lỡ bị 401
      }
    });
  }

  // 2. [MỚI] Lấy chi tiết bài test
  getTemplateDetail(id: number) {
    return request.get<any, ApiResponse<DiscAvailableTemplate>>(`/disc/templates/${id}`);
  }

  // 4. [MỚI] Lấy tóm tắt Dashboard
  getDashboardSummary() {
    return request.get<any, ApiResponse<DiscSummary>>('/disc/summary');
  }

  // 5. [MỚI] Lấy danh sách lịch sử
  getHistory() {
    return request.get<any, ApiResponse<DiscHistoryItem[]>>('/disc/results');
  }

  // 6. [MỚI] Validate Invite Token
  validateInviteToken(token: string) {
    // API này Backend cần trả về thông tin bài test gắn với token đó
    return request.get<any, ApiResponse<DiscInviteInfo>>(`/public/disc/invite/${token}`);
  }

  // 7. [UPDATE] createSession hỗ trợ thêm inviteToken
  createSession(templateId: number, inviteToken?: string) {
    // Nếu có token thì gửi kèm lên để Backend biết đường free
    return request.post<any, ApiResponse<DiscSessionResponse>>('/disc/sessions', { 
      template_id: templateId, 
      
      // Nếu backend cũng yêu cầu snake_case cho token thì sửa luôn dòng này:
      invite_token: inviteToken
    });
  }

    // Thêm vào class DiscClientService
    getInternalTemplates() {
    return request.get<any, ApiResponse<DiscAvailableTemplate[]>>('/disc/templates/internal');
    }

    // 8. Lấy chi tiết Session (Resume)
  getSessionDetail(sessionId: string) {
    return request.get<any, ApiResponse<DiscSessionResponse>>(`/disc/sessions/${sessionId}`);
  }

  // 9. Lấy bộ câu hỏi
  getSessionQuestions(sessionId: string) {
    return request.get<any, ApiResponse<DiscQuestion[]>>(`/disc/sessions/${sessionId}/questions`);
  }

  // 10. Đồng bộ nháp (Sync Draft)
  syncDraft(sessionId: string, data: SyncDraftRequest) {
    return request.put<any, ApiResponse<any>>(`/disc/sessions/${sessionId}/sync-draft`, data);
  }

  // 11. Nộp bài (Submit)
  submitTest(sessionId: string, data: SyncDraftRequest) {
    return request.post<any, ApiResponse<SubmitResponse>>(`/disc/sessions/${sessionId}/submit`, data);
  }

  // 12. Lấy chi tiết kết quả
  getResultDetail(resultId: number) {
    return request.get<any, ApiResponse<DiscResultDetail>>(`/disc/results/${resultId}`);
  }

  // 13. Check quyền truy cập (Basic/Full)
  checkEntitlement(resultId: number) {
    return request.get<any, ApiResponse<DiscEntitlement>>(`/disc/results/${resultId}/entitlement`);
  }

  // 14. Tải PDF (Trả về Blob)
  downloadReport(resultId: number) {
    return request.get(`/disc/results/${resultId}/pdf?t=${new Date().getTime()}`, { responseType: 'blob' });
  }

  // 15. Gửi Email
  sendReportEmail(resultId: number) {
    return request.post<any, ApiResponse<string>>(`/disc/results/${resultId}/email`);
  }

  // [SỬA] 16. Gọi API tạo URL VNPAY (Thay cho createMockPurchase)
  createVnPayUrl(resultId: number) {
    // Gọi vào endpoint mới của Backend: /disc/payment/create-url
    return request.post<any, ApiResponse<PaymentUrlResponse>>(`/disc/payment/create-url?resultId=${resultId}`);
  }

  // [SỬA] 17. Verify kết quả sau khi VNPAY redirect về
  verifyVnPayReturn(queryString: string) {
    // Gọi vào endpoint mới: /disc/payment/vnpay-return
    return request.get<any, ApiResponse<any>>(`/disc/payment/vnpay-return${queryString}`);
  }

  // ==========================================
  // NHÓM 5: PREMIUM FUNNEL (HOLLAND & SURVEY)
  // ==========================================

  // 5.1 Khởi tạo bài Holland
  startHollandSession(discAttemptId: number) {
    return request.post<any, ApiResponse<any>>(`/holland/start?discAttemptId=${discAttemptId}`);
  }

  // 5.2 Lấy đề Holland
  getHollandQuestions() {
    return request.get<any, ApiResponse<any[]>>('/holland/questions');
  }

  // 5.3 Nộp bài Holland
  submitHollandTest(attemptId: number, data: any[]) {
    // Chú ý: Backend nhận vào object có key là 'answers'
    return request.post<any, ApiResponse<any>>(`/holland/sessions/${attemptId}/submit`, { answers: data });
  }

  // 5.4 Lấy cấu trúc form Survey
  getSurveyDetail(surveyId: number) {
    return request.get<any, ApiResponse<any>>(`/surveys/${surveyId}`);
  }

  // 5.5 Nộp Survey (Kích hoạt AI)
  submitSurvey(surveyId: number, discAttemptId: number, answers: any) {
    return request.post<any, ApiResponse<any>>(
      `/surveys/${surveyId}/submit?discAttemptId=${discAttemptId}`, 
      { answers }
    );
  }

  // [MỚI] 18. Lấy thông tin thanh toán cơ bản (Giá gốc)
  getPaymentInfo(attemptId: number) {
    return request.get<any, ApiResponse<PriceCalculationResult>>(`/disc/payment/info/${attemptId}`);
  }

  // [MỚI] 19. Check Voucher (Preview giá)
  checkVoucher(data: { discAttemptId: number, voucherCode: string }) {
    return request.post<any, ApiResponse<PriceCalculationResult>>('/disc/payment/check-voucher', data);
  }

  // [SỬA] 16. Gọi API tạo URL VNPAY (Gửi cả Voucher Code)
  // SỬA: ApiResponse<string> -> ApiResponse<any>
  createPaymentUrl(data: { discAttemptId: number, voucherCode?: string | null }) {
    return request.post<any, ApiResponse<any>>('/disc/payment/create-url', data);
  }

  // Gọi API lấy số dư ví (Dùng endpoint bạn đã có sẵn ở WalletController)
  getWalletBalance() {
    return request.get<any, ApiResponse<any>>('/wallet/balance');
  }

  // Gọi API thanh toán bằng ví
  payWithWallet(data: { discAttemptId: number, voucherCode?: string | null, referralCode?: string | null }) {
    return request.post<any, ApiResponse<string>>('/disc/payment/pay-with-wallet', data);
  }

  // [MỚI] Thêm hàm này vào disc.service.ts để lấy danh sách Voucher cho Dropdown
  getAvailableVouchers(amount: number) {
    // Thay đổi endpoint này cho khớp với API của bạn (có thể dùng chung với API của Enrollment)
    return request.get<any, ApiResponse<any[]>>(`/vouchers/available?amount=${amount}`);
  }
}

export default new DiscClientService();