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
  status?: string;        
  totalLessons?: number;
  total_lessons?: number;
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
  // 🔥 THÊM 3 DÒNG NÀY VÀO:
  content_type?: string; 
  content?: string;
  attachmentUrl?: string;
}

export interface CreateLessonRequest {
  course_id: number;
  title: string;
  video_url?: string; // Dùng dấu ? vì bài chữ sẽ ko cần gửi cái này
  content_type: string; 
  content?: string; // Gửi HTML/Text bài giảng chữ xuống Backend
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
  // --- QUẢN LÝ KHÓA HỌC & BÀI GIẢNG ---
  getAllCourses() {
    return request.get<any, any>(BASE_URL);
  },
  createCourse(payload: CreateCourseRequest) {
    return request.post<any, any>(BASE_URL, payload);
  },
  updateCourse(courseId: number, payload: any) {
    return request.put<any, any>(`${BASE_URL}/${courseId}`, payload);
  },
  publishCourse(courseId: number) {
    return request.put<any, any>(`${BASE_URL}/${courseId}/publish`);
  },

  getLessonsByCourse(courseId: number) {
    return request.get<any, any>(`${BASE_URL}/${courseId}/lessons`);
  },
  createLesson(payload: CreateLessonRequest) {
    return request.post<any, any>(`${BASE_URL}/lessons`, payload);
  },
  updateLesson(lessonId: number, payload: Omit<CreateLessonRequest, 'course_id'>) {
    return request.put<any, any>(`${BASE_URL}/lessons/${lessonId}`, payload);
  },
  deleteLesson(lessonId: number) {
    return request.delete<any, any>(`${BASE_URL}/lessons/${lessonId}`);
  },
  deleteCourse(courseId: number) {
    return request.delete<any, any>(`/admin/lms/courses/${courseId}`);
  },
  getQuizByCourse(courseId: number) {
    return request.get<any, any>(`${BASE_URL}/${courseId}/quiz`);
  },
  saveQuiz(courseId: number, payload: any) {
    return request.post<any, any>(`${BASE_URL}/${courseId}/quiz`, payload);
  },
  updateCourseStatus(courseId: number, payload: { status: string }) {
    return request.put<any, any>(`${BASE_URL}/${courseId}/status`, payload);
  },
  // ==========================================
  // API QUẢN LÝ LỘ TRÌNH (LEARNING PATH)
  // ==========================================
  getAllPaths() {
    return request.get<any, any>(`/admin/lms/paths`);
  },
  createPath(payload: { title: string; description?: string; durationDays?: number }) {
    return request.post<any, any>(`/admin/lms/paths`, payload);
  },
  updatePath(pathId: number, payload: any) {
    return request.put(`/admin/lms/paths/${pathId}`, payload);
  },
  reorderCoursesInPath(pathId: number, courseIds: number[]) {
    return request.put(`/admin/lms/paths/${pathId}/courses/reorder`, courseIds);
  },
  deletePath(pathId: number) {
    return request.delete(`/admin/lms/paths/${pathId}`);
  },
  restorePath(pathId: number) {
    return request.put(`/admin/lms/paths/${pathId}/restore`);
  },
  getCoursesByPath(pathId: number) {
    return request.get<any, any>(`/admin/lms/paths/${pathId}/courses`);
  },
  addCourseToPath(pathId: number, payload: { courseId: number; isMandatory: boolean }) {
    return request.post<any, any>(`/admin/lms/paths/${pathId}/courses`, payload);
  },
  removeCourseFromPath(pathId: number, courseId: number) {
    return request.delete<any, any>(`/admin/lms/paths/${pathId}/courses/${courseId}`);
  },
  swapCourseOrderInPath(pathId: number, courseId: number, direction: 'UP' | 'DOWN') {
    return request.put<any, any>(`/admin/lms/paths/${pathId}/courses/${courseId}/swap?direction=${direction}`);
  },

  // ==========================================
  // API GÁN LỘ TRÌNH CHO NHÂN SỰ NỘI BỘ (IN-HOUSE)
  // ==========================================
  getEmployeesWithPaths() {
    return request.get<any, any>(`/admin/lms/paths/employees`);
  },
  getEmployeeTrainingProfile(userId: number) {
    return request.get<any, any>(`/admin/lms/paths/employees/${userId}/training-profile`);
  },
  assignPathToEmployee(payload: { userId: number; pathId: number | null }) {
    return request.put<any, any>(`/admin/lms/paths/assign`, payload);
  },
  bulkAssignPathToEmployees(payload: { userIds: number[]; pathId: number | null }) {
    return request.put<any, any>(`/admin/lms/paths/assign/bulk`, payload);
  },
  unassignPath(userId: number, pathId: number) {
    return request.delete<any, any>(`/admin/lms/paths/employees/${userId}/paths/${pathId}`);
  },
  extendDeadline(userId: number, payload: { pathId: number, newDeadline: string }) {
    return request.put<any, any>(`/admin/lms/paths/employees/${userId}/extend-deadline`, payload);
  },
  getDashboardStats() {
    return request.get<any, any>(`/admin/lms/paths/dashboard/stats`);
  },
  getAdminDashboardStats() {
    return request.get('/admin/lms/dashboard/overview');
  },
  // ==========================================
  // 🎓 API CẤU HÌNH CHỨNG CHỈ (ADMIN)
  // ==========================================
  saveCertificateConfig(courseId: number, file: File | null, configJson: string) {
    const formData = new FormData();
    if (file) {
      formData.append('file', file);
    }
    formData.append('configJson', configJson);
    
    return request.post<any, any>(`/certificates/config/${courseId}`, formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    });
  }
};