import request from '@/shared/services/request';
import type { ApiResponse } from './affiliate.service';

export interface CourseListResponse {
  id: number;
  title: string;
  progress: string; // "50%"
}

export interface LessonProgressResponse {
  lesson_id: number;
  title: string;       // Bổ sung để hiển thị UI
  video_url: string;   // Bổ sung để hiển thị UI
  status: string;      // "NOT_STARTED", "IN_PROGRESS", "COMPLETED"
}

export interface QuizStartResponse {
  quiz_id: number;
  time_limit: number;
  questions: {
    id: number;
    content: string;
    options: { id: number; content: string; }[];
  }[];
}

class LmsService {
  // 3.6 Danh sách khóa học
  getCourses() {
    return request.get<any, ApiResponse<CourseListResponse[]>>('/lms/courses');
  }
  // 3.7 Tiến độ bài giảng
  getLessonProgress(courseId: number) {
    return request.get<any, ApiResponse<LessonProgressResponse[]>>(`/lms/courses/${courseId}/lessons`);
  }
  // 3.8 Đánh dấu hoàn thành
  markLessonComplete(lessonId: number) {
    return request.post<any, ApiResponse<any>>(`/lms/lessons/${lessonId}/complete`);
  }
  // 3.9 Bắt đầu làm bài
  startQuiz(courseId: number) {
    return request.get<any, ApiResponse<QuizStartResponse>>(`/lms/courses/${courseId}/quiz/start`);
  }
  // 3.10 Nộp bài
  submitQuiz(quizId: number, answers: { question_id: number, selected_option_id: number }[]) {
    return request.post<any, ApiResponse<any>>(`/lms/quizzes/${quizId}/submit`, { answers });
  }
}

export default new LmsService();