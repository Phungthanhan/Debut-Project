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
  video_url?: string; // Dùng dấu ? vì bài chữ sẽ ko cần gửi cái này
  content_type: string; 
  content?: string; // 🔥 Đã thêm: Gửi HTML/Text bài giảng chữ xuống Backend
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
  },
  // Thêm vào trong hằng số lmsAdminService
  updateLesson(lessonId: number, payload: Omit<CreateLessonRequest, 'course_id'>) {
    return request.put<any, any>(`${BASE_URL}/lessons/${lessonId}`, payload);
  },
  publishCourse(courseId: number) {
    return request.put<any, any>(`${BASE_URL}/${courseId}/publish`);
  },
  //  API ẩn khóa học vừa viết ở Backend
  hideCourse: async (courseId: number) => {
    return request.put(`/admin/lms/courses/${courseId}/hide`);
  },
  // Cập nhật khóa học
  updateCourse(courseId: number, payload: any) {
    return request.put<any, any>(`${BASE_URL}/${courseId}`, payload);
  },
  // Cập nhật vào danh sách lmsAdminService
  deleteLesson(lessonId: number) {
    return request.delete<any, any>(`${BASE_URL}/lessons/${lessonId}`);
  },
  // ==========================================
  // API QUẢN LÝ LỘ TRÌNH (LEARNING PATH)
  // ==========================================
  getAllPaths() {
    return request.get<any, any>(`/admin/lms/paths`);
  },
  createPath(payload: { title: string; description?: string }) {
    return request.post<any, any>(`/admin/lms/paths`, payload);
  },
  getCoursesByPath(pathId: number) {
    return request.get<any, any>(`/admin/lms/paths/${pathId}/courses`);
  },
  addCourseToPath(pathId: number, payload: { courseId: number; isMandatory: boolean }) {
    return request.post<any, any>(`/admin/lms/paths/${pathId}/courses`, payload);
  },
  // 🔥 2 HÀM MỚI: Xóa và Đảo vị trí
  removeCourseFromPath(pathId: number, courseId: number) {
    return request.delete<any, any>(`/admin/lms/paths/${pathId}/courses/${courseId}`);
  },

  swapCourseOrderInPath(pathId: number, courseId: number, direction: 'UP' | 'DOWN') {
    return request.put<any, any>(`/admin/lms/paths/${pathId}/courses/${courseId}/swap?direction=${direction}`);
  },
  // ==========================================
  // API GÁN LỘ TRÌNH CHO CỘNG TÁC VIÊN
  // ==========================================
  getAffiliatesWithPaths() {
    return request.get<any, any>(`/admin/lms/paths/affiliates`);
  },
  
  assignPathToAffiliate(payload: { userId: number; pathId: number | null }) {
    return request.put<any, any>(`/admin/lms/paths/assign`, payload);
  },

  bulkAssignPathToAffiliates(payload: { userIds: number[]; pathId: number | null }) {
    return request.put<any, any>(`/admin/lms/paths/assign/bulk`, payload);
  }
};