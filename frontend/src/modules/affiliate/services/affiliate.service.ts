import request from '@/shared/services/request';

// Định nghĩa chuẩn xác kiểu dữ liệu trả về từ API 5.2
export interface AffiliateStatsResponse {
  total_leads: number;
  conversion_rate: number;
  pending_commission: number;
}

export interface ApiResponse<T> {
  code: number;
  message: string;
  result: T;
}

class AffiliateService {
  // API 5.2: Lấy số liệu Dashboard cho CTV
  getDashboardStats() {
    return request.get<any, ApiResponse<AffiliateStatsResponse>>('/dashboard/affiliates/me');
  }
}

export default new AffiliateService();


// ==========================================
// INTERFACES (Map chuẩn 100% với Backend DTO)
// ==========================================

// Thêm các Interface này vào phần đầu file
export interface PathCourseDto {
  courseId: number;
  title: string;
  thumbnailUrl: string;
  orderIndex: number;
  isMandatory: boolean;
  isUnlocked: boolean; // Ổ khóa
  status: string;      // COMPLETED, IN_PROGRESS, NOT_STARTED
}

export interface MyLearningPathResponse {
  pathId: number;
  title: string;
  description: string;
  progressPercent: number;
  courses: PathCourseDto[];
}


// 1. DTO cho Dashboard (Module 5)
export interface AffiliateDashboardResponse {
  totalMandatoryCourses: number;
  completedMandatoryCourses: number;
  overallLearningProgress: string;
  highestQuizScore: number;
  passedQuizzesCount: number;
  currentKpiValue: number;
  currentRank: string;
}

// 2. DTO cho Lộ trình khóa học (Module 4)
export interface AffiliateCourseListResponse {
  id: number;
  title: string;
  progress: string; // VD: "50%"
  isUnlocked: boolean; // Chốt chặn: true/false
}

// 3. DTO cho Tiến trình bài giảng (Module 2)
export interface LessonProgressResponse {
  id: number; // 🔥 ĐỔI lessonId THÀNH id
  status: 'NOT_STARTED' | 'IN_PROGRESS' | 'COMPLETED';
  title?: string; // Khai báo thêm title để lát không bị gạch đỏ
}

// 4. DTO cho Payload Ping 10s (Module 2)
export interface PingProgressRequest {
  totalDurationInSeconds: number;
}

// 5. DTO cho Quiz (Module 7 của Tôn)
export interface QuizStartResponse {
  quizId: number;
  timeLimit: number;
  questions: any[]; 
}

export interface SubmitQuizRequest {
  answers: { questionId: number; selectedOptionId: number }[];
}

export interface SubmitQuizResponse {
  score: number;
  isPassed: boolean;
}

// Thêm 2 Interface này vào phần MODELS
export interface SubmitQuizPayload {
  answers: {
    question_id: number;
    selected_option_id: number;
  }[];
}

export interface SubmitQuizResponse {
  score: number;
  isPassed: boolean;
}

// ==========================================
// API SERVICE CHO CỘNG TÁC VIÊN
// Lưu ý: Base URL ở đây là /lms (Không có /admin)
// ==========================================
const BASE_URL = '/lms';

export const lmsAffiliateService = {
  // --- MODULE 5: DASHBOARD ---
  getDashboard() {
    return request.get<any, any>(`${BASE_URL}/dashboard`);
  },

  // --- MODULE 4: LỘ TRÌNH KHÓA HỌC ---
  getMyCourses() {
    return request.get<any, any>(`${BASE_URL}/courses`);
  },

  // --- MODULE 2: BÀI GIẢNG & TIẾN ĐỘ ---
  getLessonProgress(courseId: number) {
    return request.get<any, any>(`${BASE_URL}/courses/${courseId}/lessons`);
  },

  pingLessonProgress(lessonId: number, payload: PingProgressRequest) {
    return request.post<any, any>(`${BASE_URL}/lessons/${lessonId}/ping`, payload);
  },

  markLessonCompleted(lessonId: number) {
    return request.post<any, any>(`${BASE_URL}/lessons/${lessonId}/complete`);
  },

  // API Lấy đề thi
  startQuiz(courseId: number) {
    return request.get<any, any>(`/lms/courses/${courseId}/quiz/start`);
  },

  // API Nộp bài - Đã thêm chữ 'zes' cho khớp Backend
  submitQuiz(quizId: number, payload: SubmitQuizPayload) {
    return request.post<any, any>(`/lms/quizzes/${quizId}/submit`, payload); 
  },
  // Thêm hàm gọi API vào object service của bạn
  getMyLearningPath() {
    return request.get<any, MyLearningPathResponse>(`/lms/my-path`);
  }

  
};