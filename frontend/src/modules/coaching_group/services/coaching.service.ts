import request from '@/shared/services/request';

// --- Types ---
export interface ConfigItem {
  id: string | number; 
  name: string;
  extraInfo?: string | null;
  depositAmount?: number;
}

export interface SlotConfig {
  code: string;
  label: string;
  hint: string;
}

export interface CoachingConfigResponse {
  topics: ConfigItem[];
  levels: ConfigItem[];
  priorities: ConfigItem[];
  availabilitySlots: SlotConfig[];
}

export interface SubmitRequestDTO {
  serviceId: number | null;
  topicInterest: string;
  painPoints: string;
  currentLevel: string;
  priorityFactor: string;
  availabilitySlots: string[];
}

export interface SubmitResponse {
  requestId: number;
  status: string;
  message: string;
}

export interface ApiResponse<T> {
  code: number;
  message: string;
  result: T;
}

// 🔥 [MỚI] Interface thông tin lớp học đã ghép
export interface MatchedClassInfo {
  classId: number;
  name: string;
  scheduleText: string;
  coachName: string;
  startDate?: string;
}

// 🔥 [MỚI] Interface thông tin thanh toán
export interface PaymentInfo {
  status: string;
  paidAmount: number;
  remainingAmount: number;
}

// 🔥 [UPDATE] Cập nhật Response đầy đủ
export interface MyRequestStatusResponse {
  id: number;
  status: 'PENDING_DEPOSIT' | 'DEPOSITED_WAITING' | 'MATCHED' | 'CONFIRMED' | 'EXPIRED_REFUND' | 'CANCELLED';
  
  topicInterest: string;
  currentLevel: string;
  painPoints: string;
  priorityFactor: string;
  availabilitySlots: string[];
  
  depositAmount: number;
  createdAt: string;
  queuePosition?: string;

  // Thêm 2 trường này để hiện UI khi Matched
  matchedClass?: MatchedClassInfo;
  paymentInfo?: PaymentInfo;
}

export interface SessionDTO {
  id: number;
  sessionNumber: number;
  startTime: string;
  endTime: string;
  status: 'SCHEDULED' | 'IN_PROGRESS' | 'COMPLETED';
  zoomLink: string;
  documentUrl?: string;
  recordingUrl?: string;
}

export interface MyClassResponse {
  classId: number;
  className: string;
  mentorName: string;
  topic: string;
  totalSessions: number;
  finishedSessions: number;
  sessions: SessionDTO[];
}

// --- Service Class ---
class CoachingService {
  getConfigMetadata() {
    return request.get<any, ApiResponse<CoachingConfigResponse>>('/group-coaching/config'); 
  }

  submitRequest(data: SubmitRequestDTO) {
    return request.post<any, ApiResponse<SubmitResponse>>('/group-coaching/requests', data);
  }
  
  getMyRequestStatus() {
    return request.get<any, ApiResponse<MyRequestStatusResponse>>('/group-coaching/requests/me');
  }

  updateRequest(id: number, data: SubmitRequestDTO) {
    return request.put<any, ApiResponse<SubmitResponse>>(`/group-coaching/requests/${id}`, data);
  }

  cancelRequest(id: number, reason: string) {
    return request.post<any, ApiResponse<SubmitResponse>>(`/group-coaching/requests/${id}/cancel`, { reason });
  }

  getDepositPaymentUrl(requestId: number) {
    return request.post<any, string>('/group-coaching/payments/deposit', { requestId });
  }

  getFinalizePaymentUrl(requestId: number) {
    return request.post<any, string>('/group-coaching/payments/finalize', { requestId });
  }

  getMyClassDetails() {
    return request.get<any, ApiResponse<MyClassResponse>>('/group-coaching/my-class');
  }
}

export default new CoachingService();