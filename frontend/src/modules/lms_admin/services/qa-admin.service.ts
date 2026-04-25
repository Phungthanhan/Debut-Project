import request from '@/shared/services/request';

export interface AdminCourseQAResponse {
  courseId: number;
  courseTitle: string;
  totalQuestions: number;
  pendingQuestions: number;
}

export interface AdminCommentResponse {
  commentId: number;
  userFullName: string;
  userAvatar: string;
  content: string;
  createdAt: string;
  lessonId: number;
  lessonTitle: string;
  courseId: number;
  courseTitle: string;
  answered: boolean;
  lockedByUserId?: number; // 🌟 PHASE 2: Nhận cờ khóa từ Backend
}

// 🌟 Bổ sung Interface cho Chat Thread
export interface ThreadReply {
  id: number;
  content: string;
  userFullName: string;
  userAvatar: string;
  createdAt: string;
}

export interface ThreadResponse {
  id: number;
  content: string;
  userFullName: string;
  userAvatar: string;
  createdAt: string;
  replies: ThreadReply[];
}

export const qaAdminService = {
  getCourseSummary: () => request.get('/admin/lms/qa/courses'),
  getQuestionsByCourse: (courseId: number) => request.get(`/admin/lms/qa/courses/${courseId}/comments`),
  replyQuestion: (data: { lessonId: number; content: string; parentId: number }) => request.post('/comments', data),
  deleteQuestion: (commentId: number) => request.delete(`/admin/lms/qa/comments/${commentId}`),

  // ==========================================
  // 🌟 CÁC API MỚI CHO PHASE 1 & 2
  // ==========================================
  getCommentThread: (rootId: number) => request.get(`/admin/lms/qa/comments/${rootId}/thread`),
  updateComment: (commentId: number, content: string) => request.put(`/admin/lms/qa/comments/${commentId}`, { content }),
  lockTicket: (id: number) => request.post(`/admin/lms/qa/comments/${id}/lock`),
  unlockTicket: (id: number) => request.post(`/admin/lms/qa/comments/${id}/unlock`),
};