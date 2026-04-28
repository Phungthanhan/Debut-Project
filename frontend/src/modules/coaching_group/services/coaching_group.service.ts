import request from '@/shared/services/request';

export interface ApiResponse<T> { code: number; message: string; result: T; }

// DTOs
export interface TargetTypeRequest { target_type: 'TARGET_9_11' | 'TARGET_12'; }
export interface TargetTypeResponse { user_id: number; target_type: string; }

// 🔥 ĐÃ GỘP VÀ CHUẨN HÓA DTO LỘ TRÌNH (Khớp với backend trả về)
export interface SuggestedPathwayDto {
  id: number;            // ID chuẩn của Pathway
  blueprintId?: number;  // Tạm giữ lại để tương thích ngược nếu cần
  name: string;             
  defaultPrice: number;    
  price?: number;        // Thêm price phòng hờ
  totalSessions?: number;// Thêm số buổi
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

// Đã cập nhật đủ các trường mới của hệ thống Pathway & AI
export interface JourneyStatusResponse {
  hasPackage: boolean;
  currentStage: string;
  currentTags?: string[];
  rated: boolean;
  pathwayName?: string;     
  pathwayId?: number;     
  targetSessionIndex?: number;  
  totalSessions?: number;
  daysWaiting?: number;         
  selectedSlots?: string[];     
  matchedClassId?: number;
  className?: string;            
  totalPrice?: number;
  depositAmount?: number;   
  discountAmount?: number; 
  finalAmount?: number;      
  blueprintName?: string;
  currentSessionIndex?: number;
  isRated: boolean;
  status?: string; 
}

export interface PayFinalRequest { 
    use_credit: boolean; 
}
export interface WalletBalanceResponse { availableCredit: number; }
export interface PaymentRedirectResponse { status: string; bookingId: number; paymentUrl?: string; }
export interface WalletTransactionResponse { id: number; amount: number; transactionType: string; note: string; date: string; }
export interface WithdrawRequest { amount: number; bankName: string; accountNumber: string; accountName: string; otp : string }
export interface WithdrawResponse { id?: number; status?: string; }
export interface CancelPreviewResponse { totalPaid: number; feeAmount: number; refundAmount: number; appliedRule: string; }
export interface CancelClassResponse { refundedAmount: number; refundTo: string; }
export interface InstructorAvailabilityDto { id?: number; start_time: string; end_time: string; is_locked: boolean; reason?: string; }
export interface RegisterAvailabilityRequest { slots: InstructorAvailabilityDto[]; }

class CoachingGroupService {
  
  selectTargetType(data: TargetTypeRequest) { return request.post<any, ApiResponse<TargetTypeResponse>>('/coaching-journey/target-type', data); }

  // 🔥 SỬA LẠI ĐỂ DÙNG SuggestedPathwayDto
  getSuggestedPathways() { return request.get<any, ApiResponse<SuggestedPathwayDto[]>>('/classes/recommended'); }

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
  
  saveAvailabilities(data: InstructorAvailabilityDto[]) { 
    return request.post<any, ApiResponse<any>>('/coach/availability', data);
  }

  // 🔥 BỔ SUNG: API yêu cầu gửi OTP rút tiền
  sendWithdrawalOtp() { 
    return request.post<any, ApiResponse<any>>('/wallet/send-otp'); 
  }
}

export default new CoachingGroupService();