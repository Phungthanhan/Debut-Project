import request from "@/shared/services/request";

export interface FeedbackQuestion {
  id?: number;
  content: string;
  questionType: string; // 'RATING', 'TEXT', 'MULTIPLE_CHOICE', 'CHECKBOX'
  orderIndex: number;
  
  // [ĐÃ SỬA] Thêm các trường còn thiếu để khớp với Modal
  isRequired: boolean;
  isActive: boolean;
  options?: string; // Lưu chuỗi JSON của các lựa chọn (nếu có)
}

export interface FeedbackForm {
  id?: number;
  code: string;
  name: string;
  appliesTo: string; // 'PUBLIC_CLASS', 'COACHING_1_1', ...
  version: number;
  isActive?: boolean;
  
  // [ĐÃ SỬA] Thêm mảng câu hỏi (optional) để dùng trong trang chi tiết
  questions?: FeedbackQuestion[];
}

export const FeedbackService = {
  // --- FORM (Đổi tên hàm cho ngắn gọn và khớp với component) ---
  getAll(params: any) {
    return request.get("/admin/feedback-forms", { params });
  },
  create(data: any) {
    return request.post("/admin/feedback-forms", data);
  },
  update(id: number, data: FeedbackForm) {
    return request.put(`/admin/feedback-forms/${id}`, data);
  },
  getDetail(id: number) {
    return request.get(`/admin/feedback-forms/${id}`);
  },
  publish(id: number) {
    return request.patch(`/admin/feedback-forms/${id}/publish`);
  },
  archive(id: number) {
    return request.patch(`/admin/feedback-forms/${id}/archive`);
  },

  // --- QUESTIONS (Giữ nguyên hoặc cập nhật đường dẫn API nếu cần) ---
  getQuestions(formId: number) {
    return request.get(`/admin/feedback-forms/${formId}/questions`);
  },
  addQuestion(formId: number, data: FeedbackQuestion) {
    return request.post(`/admin/feedback-forms/${formId}/questions`, data);
  },
  updateQuestion(formId: number, questionId: number, data: FeedbackQuestion) {
    // Lưu ý: API update question thường cần ID của question
    return request.put(`/admin/feedback-questions/${questionId}`, data);
  },
  deleteQuestion(formId: number, questionId: number) {
    return request.delete(`/admin/feedback-questions/${questionId}`);
  },
  cloneForm(formId: number) {
    return request.post(`/admin/feedback-forms/${formId}/clone`);
  },
};