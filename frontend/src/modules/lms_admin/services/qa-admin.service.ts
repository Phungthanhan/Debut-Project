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
}

export const qaAdminService = {
  // 1. Lấy danh sách Khóa học (Màn hình 1)
  getCourseSummary: () => {
    return request.get('/admin/lms/qa/courses');
  },

  // 2. Lấy câu hỏi theo Khóa học (Màn hình 2)
  getQuestionsByCourse: (courseId: number) => {
    return request.get(`/admin/lms/qa/courses/${courseId}/comments`);
  },

  // 3. Trả lời câu hỏi (Dùng API cũ của bạn)
  replyQuestion: (data: { lessonId: number; content: string; parentId: number }) => {
    return request.post('/comments', data);
  },

  // 4. Xóa âm thầm
  deleteQuestion: (commentId: number) => {
    return request.delete(`/admin/lms/qa/comments/${commentId}`);
  }
};