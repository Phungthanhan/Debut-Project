import request from '@/shared/services/request';

export const crmIntegrationService = {
  // Lấy cấu hình theo Key (API có sẵn của module Notification)
  getConfig(key: string) {
    return request.get<any, any>(`/internal/notification-configs/${key}`);
  },

  // Cập nhật cấu hình (API có sẵn của module Notification)
  updateConfig(key: string, value: string) {
    return request.put<any, any>(`/internal/notification-configs/${key}`, { value });
  },

  // Test kết nối Brevo (API ta vừa viết ở bài Backend)
  testBrevoConnection(apiKey: string) {
    return request.post<any, string>('/crm/automation/admin/settings/test-brevo-connection', { apiKey });
  }
};