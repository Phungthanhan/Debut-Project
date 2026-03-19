import request from '@/shared/services/request';

export interface ApiResponse<T> { code: number; message: string; result: T; }

// DTOs
export interface TargetTypeRequest { target_type: 'TARGET_9_11' | 'TARGET_12'; }
export interface TargetTypeResponse { user_id: number; target_type: string; }

// UPDATE: Đổi tên DTO cho chuẩn nghiệp vụ Mua Gói
export interface SuggestedPathway {
  blueprintId: number; // Tạm giữ key này để FE đỡ lỗi tốn time, nhưng thực chất Backend đang nhét pathwayId vào đây
  name: string;             
  defaultPrice: number;     
  matchScore: number;       
  matchedTags: string[];    
  description?: string;
}

export interface BookingSlotDto { dayOfWeek: string; timeSlot: string; }

export interface DepositRequest {
  amount: number;
  paymentMethod: string;
  availableSlots: BookingSlotDto[]; 
}

export interface DepositResponse { bookingId: number; status: string; paymentUrl?: string; }

// UPDATE: Thêm session index để vẽ Progress Bar
export interface JourneyStatusResponse {
  currentStage: string; 
  blueprintName?: string; // Tên Pathway
  totalPrice?: number;    
  currentSessionIndex?: number; // MỚI: Buổi hiện tại
  totalSessions?: number;       // MỚI: Tổng số buổi
  matchedClassId?: number;
}

export interface PayFinalRequest { useCredit: boolean; }
export interface WalletBalanceResponse { availableCredit: number; }
export interface PaymentRedirectResponse { status: string; bookingId: number; paymentUrl?: string; }
export interface WalletTransactionResponse { id: number; amount: number; transactionType: string; note: string; date: string; }
export interface WithdrawRequest { amount: number; bankName: string; accountNumber: string; accountName: string; }
export interface WithdrawResponse { id?: number; status?: string; }
export interface CancelPreviewResponse { totalPaid: number; feeAmount: number; refundAmount: number; appliedRule: string; }
export interface CancelClassResponse { refundedAmount: number; refundTo: string; }
export interface InstructorAvailabilityDto { id?: number; start_time: string; end_time: string; is_locked: boolean; reason?: string; }
export interface RegisterAvailabilityRequest { slots: InstructorAvailabilityDto[]; }

class CoachingGroupService {
  
  selectTargetType(data: TargetTypeRequest) { return request.post<any, ApiResponse<TargetTypeResponse>>('/coaching-journey/target-type', data); }

  // 2.3 Lấy Lộ trình gợi ý (Pathway)
  getSuggestedPathways() { return request.get<any, ApiResponse<SuggestedPathway[]>>('/classes/recommended'); }

  // 2.4 Đặt cọc (Đổi url từ blueprint_id -> pathway_id theo backend)
  submitDeposit(pathwayId: number, data: DepositRequest) {
    return request.post<any, ApiResponse<DepositResponse>>(`/classes/${pathwayId}/book`, data);
  }

  verifyPaymentResult(queryString: string) { return request.get<any, ApiResponse<any>>(`/coaching-payment/vnpay-return${queryString}`); }
  getJourneyStatus() { return request.get<any, ApiResponse<JourneyStatusResponse>>('/coaching-journey/status'); }
  submitFinalPayment(matchedClassId: number, data: PayFinalRequest) { return request.post<any, ApiResponse<PaymentRedirectResponse>>(`/classes/${matchedClassId}/pay-final`, data); }
  getWalletBalance() { return request.get<any, ApiResponse<WalletBalanceResponse>>('/wallet/balance'); }
  getWalletTransactions() { return request.get<any, ApiResponse<WalletTransactionResponse[]>>('/wallet/transactions'); }
  requestWithdrawal(data: WithdrawRequest) { return request.post<any, ApiResponse<WithdrawResponse>>('/wallet/withdraw', data); }
  previewCancelRefund(classId: number) { return request.get<any, ApiResponse<CancelPreviewResponse>>(`/classes/${classId}/cancel-preview`); }
  submitCancelRefund(classId: number) { return request.post<any, ApiResponse<CancelClassResponse>>(`/classes/${classId}/cancel`, { confirm: true }); }
  
  getAvailabilitiesByDateRange(startDate: string, endDate: string) {
    return request.get<any, ApiResponse<InstructorAvailabilityDto[]>>('/coach/availability', { params: { startDate, endDate } });
  }
  saveAvailabilities(data: InstructorAvailabilityDto[]) { return request.post<any, ApiResponse<any>>('/coach/availability', { slots: data }); }
}

export default new CoachingGroupService();