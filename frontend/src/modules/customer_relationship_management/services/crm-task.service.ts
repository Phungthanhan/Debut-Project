import request from '@/shared/services/request';

export interface TaskResponse {
  id: number;
  leadId: number;
  leadName?: string;
  taskType: string; // CALL, EMAIL, MEETING, CHAT
  subject: string;
  description: string;
  dueDate: string;
  status: string; // TODO, IN_PROGRESS, COMPLETED, CANCELLED
  createdAt: string;
}

const BASE_URL = '/crm/tasks';

export const crmTaskService = {
  // Lấy danh sách việc (Có phân trang & Lọc)
  getMyTasks(params: any) {
    return request.get<any, any>(BASE_URL, { params });
  },

  // Sửa nội dung nhắc hẹn
  updateTask(id: number, payload: any) {
    return request.put<any, any>(`${BASE_URL}/${id}`, payload);
  },

  // Đánh dấu hoàn thành
  completeTask(id: number) {
    return request.patch<any, any>(`${BASE_URL}/${id}/complete`);
  },

  // (Optional) Đếm số lượng trễ hạn để làm Badge trên Menu
  countOverdueTasks() {
    return request.get<any, number>(`${BASE_URL}/count-overdue`);
  }
};