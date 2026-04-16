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
    categoryId: number | null; // 🌟 ĐÃ SỬA: Cho phép null khi không chọn danh mục
    explanation?: string;
    gradingMode?: string; // 🌟 ĐÃ THÊM: Chế độ chấm điểm cho câu Tự luận
}

export interface CreateQuestionPayload {
    content: string;
    questionType: string;
    level: string;
    options: { content: string; isCorrect: boolean }[];
    categoryId: number | null; // 🌟 ĐÃ SỬA: Cho phép null
    explanation?: string; 
    gradingMode?: string; // 🌟 ĐÃ THÊM: Chế độ chấm điểm
}

// Service API
export const QuestionBankService = {
    getQuestions(queryString: string = '') {
        const url = queryString ? `/admin/lms/questions?${queryString}` : '/admin/lms/questions';
        return request.get(url);
    },

    createQuestion(payload: CreateQuestionPayload) {
        return request.post('/admin/lms/questions', payload);
    },

    updateQuestion(id: number, payload: CreateQuestionPayload) {
        return request.put(`/admin/lms/questions/${id}`, payload);
    },

    deleteQuestion(id: number) {
        return request.delete(`/admin/lms/questions/${id}`);
    },
    // Bên trong lmsAdminService:
 

    // ==========================================
    // 🌟 P3: API MỚI CHO TÍNH NĂNG ENTERPRISE
    // ==========================================
    deleteQuestionsBulk(ids: number[]) {
        return request.delete('/admin/lms/questions/bulk', { data: ids });
    },

    importExcel(file: File) {
        const formData = new FormData();
        formData.append('file', file);
        return request.post('/admin/lms/questions/import', formData, {
            headers: { 'Content-Type': 'multipart/form-data' }
        });
    },

    exportExcel() {
        return request.get('/admin/lms/questions/export', {
            responseType: 'blob' 
        });
    },
    reorderLessons(courseId: number, lessonIds: number[]) {
    return request.put<any, any>(`/admin/lms/questions/courses/${courseId}/lessons/reorder`, lessonIds);
    },
    getBankQuestionCount(categoryId: number | null) {
    const url = categoryId && categoryId !== -1 
      ? `/admin/lms/questions/count?categoryId=${categoryId}` 
      : `/admin/lms/questions/count`;
    return request.get<any, any>(url);
  },
};