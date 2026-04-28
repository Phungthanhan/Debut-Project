import request from '@/shared/services/request';

// 1. Định nghĩa lại DTO (Thêm thumbnail vào để hết lỗi ở Form)
export interface CreateClassDTO {
    title: string;
    // 👇 SỬA: Thêm "| null" vào đây
    serviceId: number | null; 
    price: number;
    targetStudentCount: number;
    // 👇 SỬA: Thêm "| null" vào đây luôn (vì giảng viên cũng có thể chưa chọn)
    instructorId: number | null; 
    description: string;
    registrationDeadline: string;
    requiresPaymentBeforeConfirm: boolean;
    thumbnail: string;
}

// 2. Định nghĩa cấu trúc phản hồi từ Backend (ApiResponse)
// Giúp TypeScript hiểu được response.code, response.result...
export interface ApiResponse<T = any> {
    code: number;
    message: string;
    result: T;
}

export const ClassService = {
    // 9. Lấy danh sách gói dịch vụ (Dynamic từ DB)
    getServices(): Promise<ApiResponse> {
        return request.get('/admin/classes/services');
    },
    // 1. Lấy danh sách lớp (Search & Filter)
    getClasses(params?: any): Promise<ApiResponse> {
        // Clone params để xử lý
        const requestParams = { ...params };

        // Xóa các param rỗng để tránh lỗi backend (400 Bad Request)
        if (!requestParams.status) delete requestParams.status;
        if (!requestParams.keyword) delete requestParams.keyword;

        return request.get('/admin/classes', { params: requestParams });
    },

    // 2. Tạo lớp mới
    createClass(data: CreateClassDTO): Promise<ApiResponse> {
        return request.post('/admin/classes', data);
    },

    // 3. Publish lớp
    publishClass(id: number): Promise<ApiResponse> {
        return request.post(`/admin/classes/${id}/publish`);
    },

    // 4. Check lịch GV
    checkAvailability(instructorId: number, start: string, end: string): Promise<ApiResponse> {
        return request.get('/admin/classes/availability/check', {
            params: { 
                instructor_id: instructorId, 
                start, 
                end 
            }
        });
    },

    changeOperator(id: number, operatorId: number) {
    return request.patch(`/admin/classes/${id}/operator`, { operatorId });
    },
    
    // 5. Lấy chi tiết 1 lớp (Dùng cho trang Edit)
    getClassDetail(id: number): Promise<ApiResponse> {
        return request.get(`/admin/classes/${id}`);
    },

    // 6. Cập nhật thông tin lớp (Dùng cho trang Edit)
    updateClass(id: number, data: CreateClassDTO): Promise<ApiResponse> {
        return request.put(`/admin/classes/${id}`, data);
    },
    // Xóa lớp (Chỉ Draft)
  deleteClass(id: number) {
    return request.delete(`/admin/classes/${id}`);
  },

  // Hủy lớp (Open/Confirmed) - Có lý do
  // Truyền nguyên cục payload vào luôn
  cancelClass(id: number, payload: any) {
    return request.post(`/admin/classes/${id}/cancel`, payload);
  },

    closeClass(id: number): Promise<ApiResponse> {
        return request.post(`/admin/classes/${id}/close`);
    },

    completeClass: (id: number) => {
    return request.post(`/admin/classes/${id}/complete`);
    },

    scanClass(id: number): Promise<ApiResponse> {
        return request.post(`/admin/classes/${id}/scan`);
    },

    // 🌟 THÊM MỚI: API Dừng tìm kiếm SOS
    stopSOS(id: number): Promise<ApiResponse> {
        return request.post(`/admin/classes/${id}/stop-sos`);
    },

    // 10. Lấy danh sách học viên
    getClassRegistrations(classId: number) {
        // Cũ: return request.get(`/api/v1/admin/classes/${classId}/registrations`);
        // Mới: 👇 (Bỏ /api/v1 đi)
        return request.get(`/admin/classes/${classId}/registrations`);
    },

    // 11. Thêm học viên
   // API Thêm học viên
    addStudentToClass(classId: number, studentId: number) {
        // 👇 QUAN TRỌNG: Phải viết đúng { studentId: ... }
        return request.post(`/admin/classes/${classId}/registrations`, { 
            studentId: studentId 
        });
    },
    
    // 12. (Tùy chọn) Xem thống kê chỗ trống
    getClassCapacity(classId: number) {
        return request.get(`/api/v1/admin/classes/${classId}/capacity`);
    },
    // 13. Confirm lớp
    confirmClass(id: number) {
        return request.post(`/admin/classes/${id}/confirm`);
    },
    removeStudent(classId: number, studentId: number) {
        return request.delete(`/admin/classes/${classId}/registrations/${studentId}`);
    },
    updateDeadline(id: number, deadline: string) {
        return request.patch(`/admin/classes/${id}/registration-deadline`, { deadline });
    },
    // 🔥 XỬ LÝ LỚP CHỜ DUYỆT (PENDING DECISION)
    handlePendingDecision(id: number, payload: any): Promise<ApiResponse> {
        return request.put(`/admin/classes/${id}/handle-pending`, payload);
    },
    // 1. API Tìm Operator/Admin (Dùng cho Modal Transfer)
  searchOperators(keyword: string) {
    return request.get(`/admin/classes/search-operators`, {
      params: { keyword, page: 1, limit: 20 }
    });
  },

  // 2. API Chuyển quyền sở hữu
  transferOwner(id: number, newOwnerId: number) {
    return request.put(`/admin/classes/${id}/transfer-owner`, { newOwnerId });
  },
  // 🔥 TẠO LINK GOOGLE MEET TỰ ĐỘNG
    generateMeetLink(payload: any): Promise<ApiResponse> {
        return request.post('/admin/classes/generate-meet-link', payload);
    }
};