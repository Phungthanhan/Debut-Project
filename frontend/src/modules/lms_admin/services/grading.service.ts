import request from '@/shared/services/request';
import type { GradingDetailResponse, PendingAttempt } from '../types/grading.type';

export const GradingService = {
  getPendingAttempts() {
    return request.get<any, { code: number; result: PendingAttempt[] }>('/admin/lms/grading/pending');
  },

  getAttemptDetail(attemptId: number) {
    return request.get<any, { code: number; result: GradingDetailResponse }>(`/admin/lms/grading/${attemptId}`);
  },

  submitGrade(attemptId: number, payload: { essayScore: number; feedback: string }) {
    return request.post<any, { code: number; message: string }>(`/admin/lms/grading/${attemptId}`, payload);
  }
};