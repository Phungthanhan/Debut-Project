import request from '@/shared/services/request';

// ==========================================
// MODELS (Interface)
// ==========================================
export interface CourseResponse {
  id: number;
  title: string;
  is_mandatory: boolean;
  description?: string; 
  thumbnailUrl?: string; 
}

export interface CreateCourseRequest {
  title: string;
  description?: string;
  is_mandatory: boolean;
}

export interface LessonResponse {
  id: number;
  title: string;
  video_url: string;
  order_index: number;
}

export interface CreateLessonRequest {
  course_id: number;
  title: string;
  video_url: string;
  content_type?: string; 
}

export interface QuizDetailResponse {
  pass_score: number;
  time_limit_minutes: number;
  questions: any[]; 
}

// ==========================================
// SERVICE
// ==========================================
const BASE_URL = '/admin/lms/courses';

export const lmsAdminService = {
  getAllCourses() {
    return request.get<any, any>(BASE_URL);
  },

  createCourse(payload: CreateCourseRequest) {
    return request.post<any, any>(BASE_URL, payload);
  },

  getLessonsByCourse(courseId: number) {
    return request.get<any, any>(`${BASE_URL}/${courseId}/lessons`);
  },

  createLesson(payload: CreateLessonRequest) {
    return request.post<any, any>(`${BASE_URL}/lessons`, payload);
  },

  getQuizByCourse(courseId: number) {
    return request.get<any, any>(`${BASE_URL}/${courseId}/quiz`);
  },

  // 🔥 ĐÃ FIX: Chuyển từ .get sang .post
  saveQuiz(courseId: number, payload: any) {
    return request.post<any, any>(`${BASE_URL}/${courseId}/quiz`, payload);
  }
};