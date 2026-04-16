// Đường dẫn import này tùy thuộc vào vị trí file của bạn
import request from '@/shared/services/request'; 

export const getCommentsByLesson = (lessonId: number) => {
  // Không cần /api/v1 nữa vì request.ts đã lo
  return request.get(`/lessons/${lessonId}/comments`); 
};

export const postComment = (data: { lessonId: number, content: string, parentId?: number | null }) => {
  return request.post('/comments', data);
};