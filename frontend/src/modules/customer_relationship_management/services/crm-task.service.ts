// frontend/src/modules/customer_relationship_management/services/crm-task.service.ts
import request from '@/shared/services/request';

export interface TaskResponse {
  id: number;
  leadId: number;
  leadName?: string;
  taskType: string;
  subject: string;
  description: string;
  dueDate: string;
  status: string; 
  createdAt: string;
}

const BASE_URL = '/crm/tasks';

export const crmTaskService = {
  getMyTasks(params: any) {
    return request.get<any, any>(BASE_URL, { params });
  },

  updateTask(id: number, payload: any) {
    return request.put<any, any>(`${BASE_URL}/${id}`, payload);
  },

  completeTask(id: number) {
    return request.patch<any, any>(`${BASE_URL}/${id}/complete`);
  },

  // 🌟 FIX UX 2: BỔ SUNG HÀM GỌI API ĐỔI TRẠNG THÁI
  toggleTaskStatus(id: number, status: string) {
    // Dùng params để gửi lên Query String: /crm/tasks/{id}/status?status=TODO
    return request.patch<any, any>(`${BASE_URL}/${id}/status`, null, { params: { status } });
  },

  countOverdueTasks() {
    return request.get<any, number>(`${BASE_URL}/count-overdue`);
  }
};