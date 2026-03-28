import request from "@/shared/services/request"; 

const COMMUNITY_API = '/community';      
const INTERACTION_API = '/interaction'; 
const FEEDBACK_API = '/feedbacks';       
const REFUND_API = '/refunds';          

// --- A. COMMUNITY & CLASS ---
export interface Program {
  id: number;
  title: string;
  description: string;
  thumbnail: string;
  startDate: string;
  endDate: string;
  price: number;
  instructorName?: string;
  createdAt?: string;
}

export interface Enrollment {
  id: number;
  feedbackFormId: number;
  classTypeId:number;
  status: "REGISTERED" | "REGISTERED_PENDING" | "COMPLETED" | "CANCELLED" | "RATED";
  enrolledAt: string;
  classId: number;
  classTitle: string;
  classThumbnail: string;
  startDate: string;
  endDate: string;
  classPrice: number;
  rating?: number;
  zaloGroupLink: string;
  instructorName: string;
  instructorEmail: string;
  meetingUrl: string;
}

// --- B. INTERACTION (SURVEY / RATING MỚI) ---
export interface FeedbackQuestion {
  id: number;
  content: string;
  type: "RATING" | "TEXT" | "MULTIPLE_CHOICE";
  isRequired: boolean;
  options?: string; 
}

export interface FeedbackAnswerDTO {
  questionId: number;
  answerRating?: number; 
  answerText?: string;  
}

export interface SurveySubmitDTO {
  classId: number;
  answers: FeedbackAnswerDTO[];
}

export interface SavedFeedbackDetail {
  studentId: number;
  classId: number;
  answers: {
      questionId: number;
      answerRating: number;
      answerText: string;
  }[];
}

// --- C. TRANSACTION (LỊCH SỬ GIAO DỊCH) ---
export interface PaymentTransaction {
  id: number;
  amount: number;
  transactionType: string;
  status: "SUCCESS" | "FAILED" | "PENDING";
  createdAt: string;
  description?: string;
  classEntity?: {
    id: number;
    title: string;
    description?: string;
  };
}

// --- D. COMPLAINT (KHIẾU NẠI) ---
export interface ComplaintRequest {
  title: string;
  description: string;
}

export interface Feedback { 
  id: number;
  title: string;
  description: string;
  status: "PENDING" | "PROCESSED" | "REJECTED";
  created_at: string; 
  createdAt?: string; 
}

// --- E. REFUND (HOÀN TIỀN) ---
export interface RefundRequestDTO {
  paymentTransactionId: number;
  reason: string;
  requestType?: string; 
}

export interface RefundRequest { 
  id: number;
  paymentTransactionId: number;
  amount: number;
  reason: string;
  status: "PENDING" | "APPROVED" | "REJECTED" | "REFUNDED";
  createdAt: string;
}

// =============================================================================
// 3. SERVICE CLASS
// =============================================================================

class InteractionService {

  // ---------------------------------------------------------------------------
  // 1. MODULE COMMUNITY (Lớp học, Đăng ký)
  // ---------------------------------------------------------------------------
  
  // Lấy danh sách Workshop/Program
  getPrograms(): Promise<any> {
    return request.get(`${COMMUNITY_API}/programs`);
  }

  // Lấy chi tiết Workshop
  getProgramDetail(id: number): Promise<any> {
    return request.get(`${COMMUNITY_API}/programs/${id}`);
  }

  // Kiểm tra trạng thái đăng ký của user với lớp này
  checkEnrollmentStatus(id: number): Promise<any> {
    return request.get(`${COMMUNITY_API}/programs/${id}/enrollment-status`);
  }

  // Đăng ký lớp học
  enroll(programId: number): Promise<any> {
    return request.post(`${COMMUNITY_API}/enroll`, { programId });
  }

  // Hủy đăng ký
  cancelEnrollment(enrollmentId: number): Promise<any> {
    return request.post(`${COMMUNITY_API}/enrollments/${enrollmentId}/cancel`);
  }

  // Lấy danh sách lớp tôi đã đăng ký (Tab Workshop của tôi)
  getMyEnrollments(): Promise<any> {
    return request.get(`${COMMUNITY_API}/enrollments/me`);
  }

  // ---------------------------------------------------------------------------
  // 2. MODULE INTERACTION (Đánh giá & Giao dịch - InteractionController)
  // ---------------------------------------------------------------------------

  // [MỚI] Lấy câu hỏi đánh giá (Gọi khi mở Modal đánh giá)
  getFeedbackQuestions(classId: number): Promise<any> {
    return request.get(`${INTERACTION_API}/class/${classId}/questions`);
  }

  // [MỚI] Gửi bài đánh giá (Submit Form)
  submitSurvey(data: SurveySubmitDTO): Promise<any> {
    return request.post(`${INTERACTION_API}/feedback/submit`, data);
  }

  // [MỚI] Xem lại bài đánh giá đã gửi (Chế độ ReadOnly)
  getSavedResponse(classId: number): Promise<any> {
    return request.get(`${INTERACTION_API}/class/${classId}/my-response`);
  }

  // [MỚI] Lấy lịch sử giao dịch (Tab Lịch sử giao dịch)
  getMyTransactions(): Promise<any> {
    return request.get(`${INTERACTION_API}/transactions/me`);
  }

  // ---------------------------------------------------------------------------
  // 3. MODULE COMPLAINTS (Khiếu nại / Góp ý - FeedbackController)
  // ---------------------------------------------------------------------------

  // Tạo khiếu nại mới
  createFeedback(data: ComplaintRequest): Promise<any> {
    return request.post(`${FEEDBACK_API}`, data);
  }

  // Lấy danh sách khiếu nại của tôi
  getMyFeedbacks(): Promise<any> {
    return request.get(`${FEEDBACK_API}/me`);
  }

  // Xem chi tiết khiếu nại
  getFeedbackDetail(id: number): Promise<any> {
    return request.get(`${FEEDBACK_API}/${id}`);
  }

  // ---------------------------------------------------------------------------
  // 4. MODULE REFUNDS (Hoàn tiền - RefundController)
  // ---------------------------------------------------------------------------

  // Tạo yêu cầu hoàn tiền
  createRefund(data: RefundRequestDTO): Promise<any> {
    return request.post(`${REFUND_API}`, data);
  }

  // Lấy danh sách yêu cầu hoàn tiền của tôi
  getMyRefunds(): Promise<any> {
    return request.get(`${REFUND_API}/me`);
  }

  // Xem chi tiết yêu cầu hoàn tiền (Nếu cần)
  getRefundDetail(id: number): Promise<any> {
    return request.get(`${REFUND_API}/${id}`);
  }
}

export default new InteractionService();