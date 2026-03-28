import request from '@/shared/services/request';

const BASE_URL = '/crm/leads';

export const crmLeadDetailService = {
  // 1. Thông tin chung
  getLeadDetail(id: number) {
    return request.get<any, any>(`${BASE_URL}/${id}`);
  },
  updateLeadInfo(id: number, payload: any) {
    return request.put<any, any>(`${BASE_URL}/${id}`, payload);
  },

  // 2. Nhật ký & Tương tác
  getActivities(id: number) {
    return request.get<any, any>(`${BASE_URL}/${id}/activities`);
  },
  addActivity(id: number, payload: { actionType: string; description: string }) {
    return request.post<any, any>(`${BASE_URL}/${id}/activities`, payload);
  },

  // 3. Tag
  addTag(id: number, tagId: number) {
    return request.post<any, any>(`${BASE_URL}/${id}/tags`, { tagId });
  },
  removeTag(id: number, tagId: number) {
    return request.delete<any, any>(`${BASE_URL}/${id}/tags/${tagId}`);
  },

  // 4. Trạng thái Chốt
  markAsWon(id: number) {
    return request.patch<any, any>(`${BASE_URL}/${id}/status/won`);
  },
  markAsLost(id: number, payload: { lostReasonId: number; note?: string }) {
    return request.patch<any, any>(`${BASE_URL}/${id}/status/lost`, payload);
  },

  // 5. Nhiệm vụ (Task)
  createTask(payload: any) {
    return request.post<any, any>('/crm/tasks', payload);
  }
};