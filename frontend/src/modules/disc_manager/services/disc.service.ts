// import request from '@/shared/services/request';
// import { pa } from 'element-plus/es/locale/index.mjs';

// // --- Types ---
// export enum DiscStatus {
//   DRAFT = 'DRAFT',
//   PENDING_REVIEW = 'PENDING_REVIEW',
//   PUBLISHED = 'PUBLISHED',
//   DEPRECATED = 'DEPRECATED'
// }

// export enum DiscAccessLevel {
//   OPEN = 'OPEN',
//   INTERNAL = 'INTERNAL',
//   PRIVATE_LINK = 'PRIVATE_LINK'
// }



// export interface DiscTemplate {
//   id: number;
//   code: string;
//   title: string;
//   description?: string; // [FIX Hình 3] Thêm thuộc tính này
//   targetType: string;   // [FIX Hình 3] Thêm thuộc tính này
//   version: number;
//   status: DiscStatus;
//   accessLevel: DiscAccessLevel;
//   price: number;
//   updatedAt: string;
//   createdBy?: string;
//   hasHollandTest?: boolean; 
//   linkedSurveyId?: number | null;
// }

// // [MỚI] Interface cho Câu hỏi & Đáp án
// export interface QuestionOption {
//   id?: number; // Có thể null nếu là option mới chưa lưu
//   content: string;
//   discFactor: 'D' | 'I' | 'S' | 'C';
//   weight: number;
// }

// export interface Question {
//   id?: number; // Có thể null nếu là question mới
//   code?: string;
//   content: string;
//   orderIndex: number;
//   isRequired: boolean;
//   options: QuestionOption[];
// }

// export interface DiscTemplateFilter {
//   page: number;
//   limit: number;
//   keyword?: string;
//   status?: DiscStatus;
//   accessLevel?: DiscAccessLevel;
// }

// export interface ApiResponse<T> {
//   code: number;
//   message: string;
//   result: T;
// }

// export interface PageResult<T> {
//   content: T[];
//   totalElements: number;
//   totalPages: number;
// }

// export interface DiscScoringRule {
//   id: number;
//   name: string,
//   description: string,
//   version: number;
//   type: string;        // Ví dụ: '28_POINTS'
//   ruleConfig: string;      // Chuỗi JSON cấu hình
//   isActive: boolean;
//   createdAt: string;
// }

// export interface DiscOption {
//   id: number;
//   content: string;
//   discFactor: 'D' | 'I' | 'S' | 'C';
//   weight: number;
// }

// export interface DiscQuestion {
//   id: number;
//   code: string | null;
//   content: string;
//   orderIndex: number;
//   required: boolean;
//   status: string;
//   options: DiscOption[];
// }

// export interface DiscTemplateMetadata {
//   id: number;
//   title: string;
//   description: string;
// }

// // Cấu trúc response trả về từ API Preview
// export interface DiscPreviewResult {
//   template: DiscTemplateMetadata;
//   questions: DiscQuestion[];
// }

// export interface DiscAttemptFilter {
//   page: number;      // Frontend dùng page (thường là 1-based)
//   limit: number;     // Frontend dùng limit
//   userId?: number;
//   templateId?: number;
//   status?: string;   // 'draft' | 'submitted' | 'scored'
//   dateFrom?: string; // YYYY-MM-DD
//   dateTo?: string;   // YYYY-MM-DD
// }

// export interface DiscAttemptResponse {
//   id: number;
//   templateId: number;
//   templateTitle: string;
//   userId: number;
//   email: string;
//   status: string;
//   dominantFactor: string; // 'D', 'I', 'S', 'C'
//   resultLevel: string;    // 'BASIC', 'FULL'
//   createdAt: string;
//   updatedAt: string;
// }

// export interface DiscAnswerDetail {
//   questionId: number;
//   questionContent: string;
//   mostOptionId: number;
//   mostOptionContent: string;
//   mostFactor: string; // [THÊM]
//   leastOptionId: number;
//   leastOptionContent: string;
//   leastFactor: string; // [THÊM]
// }

// export interface DiscAttemptDetail {
//   id: number;
//   userId: number;
//   email: string;
//   user: { // Backend có thể trả về object user lồng nhau hoặc flat, tùy DTO
//     id: number;
//     fullName: string;
//     email: string;
//     avatar: string;
//   };
//   templateId: number;
//   templateTitle: string;
//   status: string;
//   createdAt: string;
//   rawScore: any;       // JSON
//   basicResult: any;    // JSON
//   answers: DiscAnswerDetail[];
//   resultLevel: 'NONE' | 'BASIC' | 'FULL';
//   score: { D: number; I: number; S: number; C: number }; // Mapping từ rawScore để vẽ biểu đồ
// }

// export interface AdminReportItem {
//   report_id: number;       // Sửa từ id -> report_id
//   attempt_id: number;      // Thêm mới
//   user_name: string;
//   target_type: string;     // Thêm mới (student/professional)
//   created_at: string;
//   status: string;
  
//   // Những trường này JSON Backend hiện tại ĐANG THIẾU
//   // Bạn cần báo Backend bổ sung nếu muốn hiển thị
//   email?: string;          
//   dominant_type?: string;  
// }

// export interface AdminReportDetail {
//   id: number;
//   report_id: number; // Mapping ID
//   user_name: string;

//   // --- [THÊM CÁC DÒNG NÀY] ---
//   target_type?: string;        // 'student' | 'professional'
//   dominant_type?: string;      // VD: 'D', 'I'
//   disc_scores?: Record<string, number>; // Điểm { D: 20, I: 10... }
//   holland_code?: string;       // VD: 'R-I-A'
//   survey_answers?: Record<string, any>; // Câu trả lời khảo sát
//   // ---------------------------
//   status: string;
  
//   // Hai trường quan trọng nhất
//   ai_generated_content: Record<string, any>;
//   human_edited_content: Record<string, any>;
  
//   created_at: string;
//   updated_at: string;
// }

// // --- Service Class ---
// class DiscService {
//   // 1.5. Lấy danh sách (Filter)
//   getTemplates(params: DiscTemplateFilter) {
//     return request.get<any, ApiResponse<PageResult<DiscTemplate>>>('/admin/disc/templates', { 
//       params 
//     });
//   }

//   // 1.6. Lấy chi tiết
//   getTemplateDetail(id: number) {
//     return request.get<any, ApiResponse<DiscTemplate>>(`/admin/disc/templates/${id}`);
//   }

//   // [FIX Hình 4] 1.1. Tạo mới Template
//   createTemplate(data: any) {
//     console.log(data)
//     return request.post<any, ApiResponse<DiscTemplate>>('/admin/disc/templates', data);
//   }

//   // [FIX Hình 4] 1.2. Cập nhật Template (Thông tin chung)
//   updateTemplate(id: number, data: any) {
//     return request.put<any, ApiResponse<DiscTemplate>>(`/admin/disc/templates/${id}`, data);
//   }

//   // 1.3. Clone Template
//   cloneTemplate(id: number, newCode?: string) {
//     // Nếu có newCode thì gửi kèm trong body, nếu không thì thôi
//     const payload = newCode ? { newCode } : {}; 
//     return request.post<any, ApiResponse<any>>(`/admin/disc/templates/${id}/clone`, payload);
//   }

//   // 1.4. Cập nhật trạng thái
//   updateStatus(id: number, status: DiscStatus) {
//     return request.patch<any, ApiResponse<any>>(`/admin/disc/templates/${id}/status`, { 
//       status 
//     });
//   }

//   // [MỚI] 1.7. Cập nhật Pricing & Access Level (Dùng cho Tab D)
//   updatePricing(id: number, data: { accessLevel: string; price: number }) {
//     return request.patch<any, ApiResponse<any>>(`/admin/disc/templates/${id}/pricing`, data);
//   }

//   // [MỚI] B.1. Lấy Link Share (Dùng cho Tab D)
//   getShareLink(id: number) {
//     return request.get<any, ApiResponse<{ url: string; token: string; qrCode: string }>>(`/admin/disc/templates/${id}/share-link`);
//   }

//   // [MỚI] B.2. Làm mới Token (Dùng cho Tab D)
//   regenerateToken(id: number) {
//     return request.put<any, ApiResponse<{ url: string; token: string; qrCode: string }>>(`/admin/disc/templates/${id}/regenerate-token`);
//   }

//   // ==========================================
//   // NHÓM 2: QUẢN LÝ CÂU HỎI (QUESTIONS)
//   // ==========================================

//   // 2.1. Lấy danh sách câu hỏi của 1 bài Test
//   getQuestions(templateId: number) {
//     return request.get<any, ApiResponse<Question[]>>(`/admin/disc/templates/${templateId}/questions`);
//   }

//   // 2.2. Thêm câu hỏi mới
//   createQuestion(templateId: number, data: Question) {
//     return request.post<any, ApiResponse<Question>>(`/admin/disc/templates/${templateId}/questions`, data);
//   }

//   // 2.3. Cập nhật câu hỏi
//   updateQuestion( questionId: number, data: Question) {
//     return request.put<any, ApiResponse<Question>>(`/admin/disc/questions/${questionId}`, data);
//   }

//   // 2.4. Xóa câu hỏi
//   deleteQuestion(templateId: number, questionId: number) {
//     return request.delete<any, ApiResponse<any>>(`/admin/disc/templates/${templateId}/questions/${questionId}`);
//   }

//   // 2.5. Import Excel (Nếu có)
//   importQuestions(templateId: number, file: File) {
//     const formData = new FormData();
//     formData.append('file', file);
//     return request.post<any, ApiResponse<any>>(`/admin/disc/templates/${templateId}/questions/import`, formData, {
//       headers: { 'Content-Type': 'multipart/form-data' }
//     });
//   }

//   // --- NHÓM 3: CẤU HÌNH ĐIỂM (SCORING RULES) ---

//   // 3.1. Lấy danh sách rules của template
//   getScoringRules(templateId: number) {
//     return request.get<any, ApiResponse<DiscScoringRule[]>>(`/admin/disc/templates/${templateId}/scoring-rules`);
//   }

// createScoringRule(templateId: number, data: { name: string; type: string; ruleConfig: any }) {
//     return request.post<any, ApiResponse<DiscScoringRule>>(`/admin/disc/templates/${templateId}/scoring-rules`, data);
//   }

//   // 3.3. Kích hoạt rule
//   activateScoringRule(templateId: number, ruleId: number) {
//     return request.patch<any, ApiResponse<any>>(`/admin/disc/templates/${templateId}/scoring-rules/${ruleId}/activate`);
//   }

//   getTemplateStats(templateId: number) {
//     return request.get<any, ApiResponse<any>>(`/admin/disc/templates/${templateId}/attempts/stats`);
//   }

//   // Hàm lấy dữ liệu Preview
//   previewTemplate(templateId: number) {
//     return request.get<any, { code: number; result: DiscPreviewResult }>(
//       `/admin/disc/templates/${templateId}/preview`
//     );
//   }

//   // Hàm lấy dữ liệu Public (Dùng sau này)
//   getPublicTest(code: string) {
//      return request.get<any, { code: number; result: DiscPreviewResult }>(
//       `/public/disc/tests/${code}`
//     );
//   }

//   // ==========================================
//   // NHÓM 4: QUẢN LÝ KẾT QUẢ (RESULTS) - [MỚI]
//   // ==========================================

//   // 4.1. Lọc danh sách kết quả (Global Filter)
//   // 4.1. Lọc danh sách kết quả (Global Filter)
//   filterAttempts(data: DiscAttemptFilter) {
//     // [QUAN TRỌNG] Mapping dữ liệu từ FE sang chuẩn Spring Boot BE
//     const params = {
//       ...data,           // Copy các trường filter (userId, status, date...)
//       size: data.limit,  // Đổi 'limit' thành 'size' cho Pageable
//       page: data.page > 0 ? data.page - 1 : 0 // Đổi page 1-based (UI) sang 0-based (Backend)
//     };

//     // [QUAN TRỌNG] Với method GET, tham số phải để trong object { params: ... }
//     return request.get<any, ApiResponse<PageResult<DiscAttemptResponse>>>(
//       `/admin/disc/attempts`, 
//       { params } 
//     );
//   }

//   // 4.2. Xem chi tiết bài làm
//   getAttemptDetail(attemptId: number) {
//     return request.get<any, ApiResponse<DiscAttemptDetail>>(`/admin/disc/attempts/${attemptId}`);
//   }

//   // 4.3. Mở khóa kết quả (Upgrade Level)
//   unlockResult(attemptId: number, level: string = 'FULL') {
//     // Method POST thì gửi body bình thường
//     return request.post<any, ApiResponse<any>>(`/admin/disc/attempts/${attemptId}/unlock`, { level });
//   }

//   updateScoringRule(templateId: number, ruleId: number, data: any): Promise<ApiResponse<DiscScoringRule>> {
//     return request.put(`/admin/disc/templates/${templateId}/scoring-rules/${ruleId}`, data);
//   }

//   getPendingReports(params: { page?: number; limit?: number; status?: string } = {}) {
//     // Mặc định status là pending_review nếu không truyền
//     const queryParams = { 
//         status: 'PENDING_REVIEW',
//         ...params 
//     };
//     return request.get<any, ApiResponse<AdminReportItem[]>>('/admin/disc/reports', { params: queryParams });
//   }

//   getReportDetail(id: number) {
//     return request.get<any, ApiResponse<AdminReportDetail>>(`/admin/disc/reports/${id}`);
//   }

//   // API 17: Cập nhật nội dung (Lưu nháp hoặc Publish)
//   updateReport(id: number, data: { human_edited_content: any; action: string }) {
//     return request.put<any, ApiResponse<any>>(`/admin/disc/reports/${id}`, data);
//   }

//   // API 18: Yêu cầu AI viết lại (Regenerate)
//   regenerateReport(id: number) {
//     return request.post<any, ApiResponse<any>>(`/admin/disc/reports/${id}/regenerate`);
//   }

//   // API 19: Xin khóa báo cáo (Gọi khi bấm nút Review)
//   acquireLock(id: number) {
//     return request.post<any, ApiResponse<string>>(`/admin/disc/reports/${id}/acquire-lock`);
//   }

//   // API 20: Nhả khóa báo cáo (Gọi khi thoát trang hoặc lưu xong)
//   releaseLock(id: number) {
//     return request.post<any, ApiResponse<string>>(`/admin/disc/reports/${id}/release-lock`);
//   }

//   approveTemplate(id: number, payload: { approved: boolean, rejectReason?: string }) {
//     return request.post(`/admin/disc/templates/${id}/approval`, payload);
//   }

//   // ==========================================
//   // NHÓM 5: ADMIN HOLLAND MATRIX & SURVEY
//   // ==========================================

//   // --- Holland Matrix ---
//   getAssessmentMatrices() {
//     return request.get<any, ApiResponse<any[]>>('/admin/assessment-matrix');
//   }

//   createAssessmentMatrix(data: any) {
//     return request.post<any, ApiResponse<any>>('/admin/assessment-matrix', data);
//   }

//   updateAssessmentMatrix(id: number, data: any) {
//     return request.put<any, ApiResponse<any>>(`/admin/assessment-matrix/${id}`, data);
//   }

//   deleteAssessmentMatrix(id: number) {
//     return request.delete<any, ApiResponse<any>>(`/admin/assessment-matrix/${id}`);
//   }

//   // --- Intake Survey ---
//   getSurveys() {
//     // Tạm thời get tất cả, nếu Backend có phân trang thì truyền params
//     return request.get<any, ApiResponse<any>>('/admin/surveys'); 
//   }

//   createSurvey(data: { title: string, isActive: boolean }) {
//     return request.post<any, ApiResponse<any>>('/admin/surveys', data);
//   }

//   getSurveyQuestions(surveyId: number) {
//     return request.get<any, ApiResponse<any[]>>(`/admin/surveys/${surveyId}/questions`);
//   }

//   addQuestionToSurvey(surveyId: number, data: any) {
//     return request.post<any, ApiResponse<any>>(`/admin/surveys/${surveyId}/questions`, data);
//   }

//   // --- THÊM 2 HÀM NÀY ---
//   updateSurveyQuestion(surveyId: number, questionId: number, data: any) {
//     return request.put<any, ApiResponse<any>>(`/admin/surveys/${surveyId}/questions/${questionId}`, data);
//   }

//   deleteSurveyQuestion(surveyId: number, questionId: number) {
//     return request.delete<any, ApiResponse<any>>(`/admin/surveys/${surveyId}/questions/${questionId}`);
//   }

//   // Cập nhật trạng thái Survey
//   updateSurveyStatus(surveyId: number, isActive: boolean) {
//     return request.patch<any, ApiResponse<any>>(`/admin/surveys/${surveyId}/status`, { isActive });
//   }
// }

// export default new DiscService();
import request from '@/shared/services/request';

// --- Types ---
export enum DiscStatus {
  DRAFT = 'DRAFT',
  PENDING_REVIEW = 'PENDING_REVIEW',
  PUBLISHED = 'PUBLISHED',
  DEPRECATED = 'DEPRECATED'
}

export enum DiscAccessLevel {
  OPEN = 'OPEN',
  INTERNAL = 'INTERNAL',
  PRIVATE_LINK = 'PRIVATE_LINK'
}

export interface DiscTemplate {
  id: number;
  code: string;
  title: string;
  description?: string;
  targetType: string;
  version: number;
  status: DiscStatus;
  accessLevel: DiscAccessLevel;
  price: number;
  updatedAt: string;
  createdBy?: string;
  hasHollandTest?: boolean; 
  linkedSurveyId?: number | null;
}

export interface QuestionOption {
  id?: number;
  content: string;
  discFactor: 'D' | 'I' | 'S' | 'C';
  weight: number;
}

export interface Question {
  id?: number;
  code?: string;
  content: string;
  orderIndex: number;
  isRequired: boolean;
  options: QuestionOption[];
}

export interface DiscTemplateFilter {
  page: number;
  limit: number;
  keyword?: string;
  status?: DiscStatus;
  accessLevel?: DiscAccessLevel;
}

export interface ApiResponse<T> {
  code: number;
  message: string;
  result: T;
}

export interface PageResult<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
}

export interface DiscScoringRule {
  id: number;
  name: string,
  description: string,
  version: number;
  type: string;
  ruleConfig: string;
  isActive: boolean;
  createdAt: string;
}

export interface DiscOption {
  id: number;
  content: string;
  discFactor: 'D' | 'I' | 'S' | 'C';
  weight: number;
}

export interface DiscQuestion {
  id: number;
  code: string | null;
  content: string;
  orderIndex: number;
  required: boolean;
  status: string;
  options: DiscOption[];
}

export interface DiscTemplateMetadata {
  id: number;
  title: string;
  description: string;
}

export interface DiscPreviewResult {
  template: DiscTemplateMetadata;
  questions: DiscQuestion[];
}

export interface DiscAttemptFilter {
  page: number;
  limit: number;
  userId?: number;
  templateId?: number;
  status?: string;
  dateFrom?: string;
  dateTo?: string;
}

export interface DiscAttemptResponse {
  id: number;
  templateId: number;
  templateTitle: string;
  userId: number;
  email: string;
  status: string;
  dominantFactor: string;
  resultLevel: string;
  createdAt: string;
  updatedAt: string;
}

export interface DiscAnswerDetail {
  questionId: number;
  questionContent: string;
  mostOptionId: number;
  mostOptionContent: string;
  mostFactor: string;
  leastOptionId: number;
  leastOptionContent: string;
  leastFactor: string;
}

export interface SurveyDetailItem {
  questionId: number;
  questionText: string;
  answerContent: string | string[];
}

// [UPDATE 1] Cập nhật Chi tiết bài làm (Dùng cho trang Result Detail)
export interface DiscAttemptDetail {
  id: number;
  userId: number;
  email: string;
  user: {
    id: number;
    fullName: string;
    email: string;
    avatar: string;
  };
  templateId: number;
  templateTitle: string;
  status: string;
  createdAt: string;
  rawScore: any;
  basicResult: any;
  answers: DiscAnswerDetail[];
  resultLevel: 'NONE' | 'BASIC' | 'FULL';
  score: { D: number; I: number; S: number; C: number }; 
  
  // --- THÊM MỚI ---
  dominantType?: string;          // VD: "High D"
  hollandCode?: string;           // VD: "RIA"
  surveyDetails?: SurveyDetailItem[];
}

// [UPDATE 2] Cập nhật Item danh sách Report (Dùng cho trang Queue)
export interface AdminReportItem {
  id?: number;            // Có thể backend trả về id hoặc report_id
  report_id: number;
  attempt_id: number;     
  user_name: string;
  email?: string; 
  target_type: string;
  created_at: string;
  status: string;
  dominant_type?: string;  
  
  locked_by?: number;     // ID Admin đang khóa
  locked_by_name?: string; // Tên Admin đang khóa
}

// [UPDATE 3] Cập nhật Chi tiết Report (Dùng cho trang Edit/Review)
export interface AdminReportDetail {
  id: number;
  report_id?: number; 
  attempt_id: number;     // ID bài thi gốc
  user_name: string;

  // --- Context Data (Snake_case khớp với DTO Backend) ---
  target_type?: string;        // 'student' | 'professional'
  dominant_type?: string;      // VD: 'D', 'I'
  disc_scores?: Record<string, number>; // Điểm { D: 20, I: 10... }
  holland_code?: string;       // VD: 'R-I-A'
  survey_answers?: Record<string, any>; // Câu trả lời khảo sát
  // ---------------------------
  
  status: string;
  ai_generated_content: Record<string, any>;
  human_edited_content: Record<string, any>;
  created_at: string;
  updated_at: string;
}

// --- Service Class ---
class DiscService {
  // 1.5. Lấy danh sách Templates
  getTemplates(params: DiscTemplateFilter) {
    return request.get<any, ApiResponse<PageResult<DiscTemplate>>>('/admin/disc/templates', { params });
  }

  // 1.6. Lấy chi tiết Template
  getTemplateDetail(id: number) {
    return request.get<any, ApiResponse<DiscTemplate>>(`/admin/disc/templates/${id}`);
  }

  // 1.1. Tạo mới Template
  createTemplate(data: any) {
    return request.post<any, ApiResponse<DiscTemplate>>('/admin/disc/templates', data);
  }

  // 1.2. Cập nhật Template
  updateTemplate(id: number, data: any) {
    return request.put<any, ApiResponse<DiscTemplate>>(`/admin/disc/templates/${id}`, data);
  }

  // 1.3. Clone Template
  cloneTemplate(id: number, newCode?: string) {
    const payload = newCode ? { newCode } : {}; 
    return request.post<any, ApiResponse<any>>(`/admin/disc/templates/${id}/clone`, payload);
  }

  // 1.4. Cập nhật trạng thái
  updateStatus(id: number, status: DiscStatus) {
    return request.patch<any, ApiResponse<any>>(`/admin/disc/templates/${id}/status`, { status });
  }

  // 1.7. Cập nhật Pricing
  updatePricing(id: number, data: { accessLevel: string; price: number }) {
    return request.patch<any, ApiResponse<any>>(`/admin/disc/templates/${id}/pricing`, data);
  }

  // B.1. Lấy Link Share
  getShareLink(id: number) {
    return request.get<any, ApiResponse<{ url: string; token: string; qrCode: string }>>(`/admin/disc/templates/${id}/share-link`);
  }

  // B.2. Làm mới Token
  regenerateToken(id: number) {
    return request.put<any, ApiResponse<{ url: string; token: string; qrCode: string }>>(`/admin/disc/templates/${id}/regenerate-token`);
  }

  // ==========================================
  // NHÓM 2: QUẢN LÝ CÂU HỎI
  // ==========================================
  getQuestions(templateId: number) {
    return request.get<any, ApiResponse<Question[]>>(`/admin/disc/templates/${templateId}/questions`);
  }

  createQuestion(templateId: number, data: Question) {
    return request.post<any, ApiResponse<Question>>(`/admin/disc/templates/${templateId}/questions`, data);
  }

  updateQuestion( questionId: number, data: Question) {
    return request.put<any, ApiResponse<Question>>(`/admin/disc/questions/${questionId}`, data);
  }

  deleteQuestion(templateId: number, questionId: number) {
    return request.delete<any, ApiResponse<any>>(`/admin/disc/templates/${templateId}/questions/${questionId}`);
  }

  importQuestions(templateId: number, file: File) {
    const formData = new FormData();
    formData.append('file', file);
    return request.post<any, ApiResponse<any>>(`/admin/disc/templates/${templateId}/questions/import`, formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    });
  }

  // ==========================================
  // NHÓM 3: SCORING RULES
  // ==========================================
  getScoringRules(templateId: number) {
    return request.get<any, ApiResponse<DiscScoringRule[]>>(`/admin/disc/templates/${templateId}/scoring-rules`);
  }

  createScoringRule(templateId: number, data: { name: string; type: string; ruleConfig: any }) {
    return request.post<any, ApiResponse<DiscScoringRule>>(`/admin/disc/templates/${templateId}/scoring-rules`, data);
  }

  activateScoringRule(templateId: number, ruleId: number) {
    return request.patch<any, ApiResponse<any>>(`/admin/disc/templates/${templateId}/scoring-rules/${ruleId}/activate`);
  }
  
  updateScoringRule(templateId: number, ruleId: number, data: any): Promise<ApiResponse<DiscScoringRule>> {
    return request.put(`/admin/disc/templates/${templateId}/scoring-rules/${ruleId}`, data);
  }

  getTemplateStats(templateId: number) {
    return request.get<any, ApiResponse<any>>(`/admin/disc/templates/${templateId}/attempts/stats`);
  }

  // ==========================================
  // NHÓM 4: PREVIEW & PUBLIC TEST
  // ==========================================
  previewTemplate(templateId: number) {
    return request.get<any, { code: number; result: DiscPreviewResult }>(`/admin/disc/templates/${templateId}/preview`);
  }

  getPublicTest(code: string) {
     return request.get<any, { code: number; result: DiscPreviewResult }>(`/public/disc/tests/${code}`);
  }

  // ==========================================
  // NHÓM 5: QUẢN LÝ KẾT QUẢ (RESULTS)
  // ==========================================
  filterAttempts(data: DiscAttemptFilter) {
    const params = {
      ...data,
      size: data.limit,
      page: data.page > 0 ? data.page - 1 : 0
    };
    return request.get<any, ApiResponse<PageResult<DiscAttemptResponse>>>(`/admin/disc/attempts`, { params });
  }

  getAttemptDetail(attemptId: number) {
    return request.get<any, ApiResponse<DiscAttemptDetail>>(`/admin/disc/attempts/${attemptId}`);
  }

  unlockResult(attemptId: number, level: string = 'FULL') {
    return request.post<any, ApiResponse<any>>(`/admin/disc/attempts/${attemptId}/unlock`, { level });
  }

  // ==========================================
  // NHÓM 6: QUẢN LÝ REPORT & AI REVIEW
  // ==========================================
  getPendingReports(params: { page?: number; limit?: number; status?: string } = {}) {
    const queryParams = { 
        status: 'PENDING_REVIEW',
        ...params 
    };
    return request.get<any, ApiResponse<AdminReportItem[]>>('/admin/disc/reports', { params: queryParams });
  }

  getReportDetail(id: number) {
    return request.get<any, ApiResponse<AdminReportDetail>>(`/admin/disc/reports/${id}`);
  }

  updateReport(id: number, data: { human_edited_content: any; action: string }) {
    return request.put<any, ApiResponse<any>>(`/admin/disc/reports/${id}`, data);
  }

  regenerateReport(id: number) {
    return request.post<any, ApiResponse<any>>(`/admin/disc/reports/${id}/regenerate`);
  }

  acquireLock(id: number) {
    return request.post<any, ApiResponse<string>>(`/admin/disc/reports/${id}/acquire-lock`);
  }

  releaseLock(id: number) {
    return request.post<any, ApiResponse<string>>(`/admin/disc/reports/${id}/release-lock`);
  }

  approveTemplate(id: number, payload: { approved: boolean, rejectReason?: string }) {
    return request.post(`/admin/disc/templates/${id}/approval`, payload);
  }

  // ==========================================
  // NHÓM 7: HOLLAND MATRIX & SURVEY (ADMIN)
  // ==========================================

  // --- Holland Matrix ---
  getAssessmentMatrices() {
    return request.get<any, ApiResponse<any[]>>('/admin/assessment-matrix');
  }

  createAssessmentMatrix(data: any) {
    return request.post<any, ApiResponse<any>>('/admin/assessment-matrix', data);
  }

  updateAssessmentMatrix(id: number, data: any) {
    return request.put<any, ApiResponse<any>>(`/admin/assessment-matrix/${id}`, data);
  }

  deleteAssessmentMatrix(id: number) {
    return request.delete<any, ApiResponse<any>>(`/admin/assessment-matrix/${id}`);
  }

  // --- Intake Survey ---
  getSurveys() {
    return request.get<any, ApiResponse<any>>('/admin/surveys'); 
  }

  createSurvey(data: { title: string, isActive: boolean }) {
    return request.post<any, ApiResponse<any>>('/admin/surveys', data);
  }

  getSurveyQuestions(surveyId: number) {
    return request.get<any, ApiResponse<any[]>>(`/admin/surveys/${surveyId}/questions`);
  }

  addQuestionToSurvey(surveyId: number, data: any) {
    return request.post<any, ApiResponse<any>>(`/admin/surveys/${surveyId}/questions`, data);
  }

  updateSurveyQuestion(surveyId: number, questionId: number, data: any) {
    return request.put<any, ApiResponse<any>>(`/admin/surveys/${surveyId}/questions/${questionId}`, data);
  }

  deleteSurveyQuestion(surveyId: number, questionId: number) {
    return request.delete<any, ApiResponse<any>>(`/admin/surveys/${surveyId}/questions/${questionId}`);
  }

  updateSurveyStatus(surveyId: number, isActive: boolean) {
    return request.patch<any, ApiResponse<any>>(`/admin/surveys/${surveyId}/status`, { isActive });
  }
}

export default new DiscService();