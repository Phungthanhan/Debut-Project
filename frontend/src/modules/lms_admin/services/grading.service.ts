import request from '@/shared/services/request';

export const GradingService = {
  // Lấy danh sách bài chờ chấm
  getPendingAttempts() {
    return request.get('/admin/lms/grading/pending');
  },

  // Lấy chi tiết bài làm của 1 attempt
  getAttemptDetail(attemptId: number) {
    return request.get(`/admin/lms/grading/${attemptId}`);
  },

  // Nộp điểm và nhận xét
  submitGrade(attemptId: number, payload: { essayScore: number; feedback: string }) {
    return request.post(`/admin/lms/grading/${attemptId}`, payload);
  }
};