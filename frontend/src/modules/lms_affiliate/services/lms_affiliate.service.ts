// 🌟 ĐÃ SỬA: Import đúng thư viện gọi API của dự án
import request from '@/shared/services/request';

const BASE_URL = '/lms';

export const lmsAffiliateService = {
  // ==========================================
  // 📚 MODULE KHÓA HỌC & LỘ TRÌNH
  // ==========================================

  // Lấy danh sách khóa học của Affiliate
  getMyCourses() {
    return request.get<any, any>(`${BASE_URL}/courses`);
  },

  // Lấy lộ trình học tập cá nhân
  getMyLearningPath() {
    return request.get<any, any>(`${BASE_URL}/my-paths`);
  },

  // Lấy Dashboard thống kê riêng của LMS
  getDashboard() {
    return request.get<any, any>(`${BASE_URL}/dashboard`);
  },

  // ==========================================
  // 🎬 MODULE BÀI GIẢNG & TIẾN ĐỘ
  // ==========================================

  // Lấy tiến độ bài giảng của một khóa học (Trả về danh sách bài và cờ is_passed)
  getLessonProgress(courseId: number) {
    return request.get<any, any>(`${BASE_URL}/courses/${courseId}/lessons`);
  },

  // Đánh dấu hoàn thành bài giảng (Khi xem đủ 80% hoặc bấm nút)
  markLessonCompleted(lessonId: number) {
    return request.post<any, any>(`${BASE_URL}/lessons/${lessonId}/complete`);
  },

  // Ping tiến độ học tập (Gọi ngầm mỗi 10s để lưu thời gian xem)
  pingLessonProgress(lessonId: number, payload: { totalDurationInSeconds: number }) {
    return request.post<any, any>(`${BASE_URL}/lessons/${lessonId}/ping`, payload);
  },

  // ==========================================
  // 🎯 MODULE KIỂM TRA (QUIZ)
  // ==========================================

  // Bắt đầu làm bài kiểm tra
  startQuiz(courseId: number) {
    return request.get<any, any>(`${BASE_URL}/courses/${courseId}/quiz/start`);
  },

  // 🔥 THÊM MỚI: API LƯU NHÁP (Chống rớt mạng)
  saveQuizDraft(quizId: number, payload: any) {
    return request.post<any, any>(`${BASE_URL}/quizzes/${quizId}/draft`, payload);
  },

  // Nộp bài kiểm tra
  submitQuiz(quizId: number, payload: any) {
    return request.post<any, any>(`${BASE_URL}/quizzes/${quizId}/submit`, payload);
  },

  // ==========================================
  // 🏆 MODULE GAMIFICATION (BẢNG XẾP HẠNG)
  // ==========================================

  // Lấy danh sách đua top theo thời gian (DAY, WEEK, MONTH, YEAR, ALL)
  getLeaderboard(period: string = 'MONTH') {
    return request.get<any, any>(`${BASE_URL}/gamification/leaderboard?period=${period}`);
  },
  // 🔥 THÊM MỚI: LẤY DANH SÁCH HUY HIỆU
  getMyBadges() {
    return request.get<any, any>(`${BASE_URL}/gamification/my-badges`);
  },
  // ==========================================
  // 🎓 MODULE CHỨNG CHỈ (CERTIFICATE)
  // ==========================================
  
  // Lấy danh sách chứng chỉ của học viên
  getMyCertificates(userId: number) {
    return request.get<any, any>(`/certificates/my-certificates?userId=${userId}`);
  },

  // Tải file PDF chứng chỉ
  downloadCertificate(code: string) {
    return request.get(`/certificates/download/${code}`, { responseType: 'blob' });
  },
  // 🔥 THÊM MỚI: API Hủy bài thi (Khi bấm quay lại)
  cancelQuizAttempt(quizId: number) {
    return request.post<any, any>(`${BASE_URL}/quizzes/${quizId}/cancel`);
  },
  // 🔥 THÊM MỚI: API Xem lại bài thi (Bao gồm đáp án và nhận xét)
  getQuizReviewDetail(courseId: number) {
    return request.get<any, any>(`${BASE_URL}/courses/${courseId}/quiz/review`);
  },
};