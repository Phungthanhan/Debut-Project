import request from "@/shared/services/request";

export interface FeedbackResult {
  id: number;
  studentName: string;
  className: string;
  formName: string;
  submittedAt: string;
}

export interface FeedbackDetail extends FeedbackResult {
  answers: {
    questionContent: string;
    answerValue?: string;    
    answerRating?: number;   
    targetId?: number;      
    targetName?: string;     
    note?: string;
  }[];
}

export const FeedbackResultService = {
  // 🌟 THÊM params ĐỂ HỖ TRỢ PHÂN TRANG VÀ LỌC
  getByClass(classId: number, params?: any) {
    return request.get(`/admin/classes/${classId}/feedbacks`, { params });
  },
  getByInstructor(instructorId: number, params?: any) {
    return request.get(`/admin/instructors/${instructorId}/feedbacks`, { params });
  },
  getDetail(id: number) {
    return request.get(`/admin/feedbacks/${id}`);
  },
  getDashboardStats() {
    return request.get('/admin/feedback-dashboard');
  },
  getAppliesToOptions() {
    return request.get('/admin/classes/applies-to-options'); 
  }
};