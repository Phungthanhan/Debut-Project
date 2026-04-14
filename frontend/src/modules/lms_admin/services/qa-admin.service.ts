import request from '@/shared/services/request';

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
  isAnswered: boolean;
}

export const qaAdminService = {
  // Lấy danh sách toàn bộ câu hỏi (kèm ngữ cảnh)
  getAllQuestions() {
    // Vì axios interceptor đã trả về trực tiếp response.data, 
    // chúng ta định nghĩa kiểu trả về là AdminCommentResponse[]
    return request.get<any, AdminCommentResponse[]>('/admin/lms/comments');
  },
  
  // Trả lời câu hỏi của học viên
  replyQuestion(data: { lessonId: number, content: string, parentId: number }) {
    return request.post('/comments', data);
  }
};