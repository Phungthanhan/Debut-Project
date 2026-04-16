import request from '@/shared/services/request';

const BASE_URL = '/crm/leads';

export interface LeadInteractionDto {
  id: number;
  interactionType: string;
  interactedAt: string;
  description?: string; // Tùy chọn: "Đã mở mail Báo giá", "Click link Khuyến mãi"
}

export interface LeadEnrollmentDto {
  id: number;
  campaignId: number;
  campaignName: string;
  currentNodeId: string;
  status: 'WAITING' | 'FAILED' | 'COMPLETED' | 'CANCELLED';
  executeAt: string;
  errorMessage?: string;
}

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
  // Tìm hàm markAsWon và sửa lại thành:
  markAsWon(id: number, payload: any) {
    return request.patch<any, any>(`${BASE_URL}/${id}/status/won`, payload);
  },
  markAsLost(id: number, payload: { lostReasonId: number; note?: string }) {
    return request.patch<any, any>(`${BASE_URL}/${id}/status/lost`, payload);
  },

  // 5. Nhiệm vụ (Task)
  createTask(payload: any) {
    return request.post<any, any>('/crm/tasks', payload);
  },
  // Bật/Tắt quyền nhận Email (Công tắc)
  toggleSubscription(leadId: number, isSubscribed: boolean) {
    return request.patch<any, string>(`/crm/leads/${leadId}/subscription`, null, {
      params: { isSubscribed }
    });
  },

  // Lấy danh sách tương tác Marketing (Để vẽ Timeline)
  getLeadInteractions(leadId: number) {
    return request.get<any, LeadInteractionDto[]>(`/crm/leads/${leadId}/interactions`);
  },

  // Lấy các kịch bản khách đang tham gia (Tab Tự động hóa)
  getLeadEnrollments(leadId: number) {
    return request.get<any, LeadEnrollmentDto[]>(`/crm/leads/${leadId}/enrollments`);
  },

  // Rút khẩn cấp khách ra khỏi kịch bản
  cancelEnrollment(enrollmentId: number) {
    return request.delete<any, void>(`/crm/automation/enrollments/${enrollmentId}`);
  },

  // Ép chạy lại nếu khách bị lỗi (FAILED)
  retryEnrollment(enrollmentId: number) {
    return request.post<any, string>(`/crm/automation/enrollments/${enrollmentId}/retry`);
  },
    // --- MODULE TIMELINE & GHI CHÚ ---
  addActivityToLead(leadId: number, payload: any) {
    return request.post<any, void>(`${BASE_URL}/${leadId}/activities`, payload);
  },
  updateActivity(activityId: number, payload: { description?: string; isPinned?: boolean }) {
    return request.put<any, void>(`${BASE_URL}/activities/${activityId}`, payload);
  },
  deleteActivity(activityId: number) {
    return request.delete<any, void>(`${BASE_URL}/activities/${activityId}`);
  },
  getLeadTasks(leadId: number) {
    return request.get<any, any[]>(`/crm/leads/${leadId}/tasks`);
  },
};