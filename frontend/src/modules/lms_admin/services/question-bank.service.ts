import request from '@/shared/services/request';

// Types
export interface QuizOption {
    id?: number;
    content: string;
    is_correct: boolean;
}

export interface QuestionBank {
    id: number;
    content: string;
    questionType: string;
    level: string;
    options: QuizOption[];
    categoryId: number; // 🌟 THÊM DÒNG NÀY VÀO ĐÂY

}

export interface CreateQuestionPayload {
    content: string;
    questionType: string;
    level: string;
    options: { content: string; isCorrect: boolean }[];
    categoryId: number; // 🌟 THÊM DÒNG NÀY VÀO ĐÂY

}

// Service API
// Service API
export const QuestionBankService = {
    // Lấy danh sách câu hỏi (có filter theo level)
    getQuestions(level?: string) {
        return request.get('/admin/lms/questions', { params: { level: level || undefined } });
    },

    // Thêm câu hỏi mới vào kho
    createQuestion(payload: CreateQuestionPayload) {
        return request.post('/admin/lms/questions', payload);
    },

    updateQuestion(id: number, payload: CreateQuestionPayload) {
        return request.put(`/admin/lms/questions/${id}`, payload);
    },

    // 🌟 THÊM HÀM XÓA NÀY VÀO ĐÂY:
    deleteQuestion(id: number) {
        return request.delete(`/admin/lms/questions/${id}`);
    }
};

