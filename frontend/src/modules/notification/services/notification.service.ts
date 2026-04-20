import request from '@/modules/auth/utils/request';
import type { ApiResponse, NotificationFilter, NotificationResponse } from '../types/notification.types';

class NotificationService {
  /**
   * 1. Lấy danh sách thông báo
   * Endpoint: /users/me/notifications
   */
  getAll(params: NotificationFilter) {
    // Lưu ý: Return type là any để Store linh hoạt xử lý cấu trúc wrap của Backend
    return request.get<any, ApiResponse<NotificationResponse>>('/users/me/notifications', { 
      params 
    });
  }

  /**
   * 2. Đánh dấu đã đọc 1 cái
   * Endpoint: /users/me/notifications/{id}/read
   */
  markAsRead(id: number) {
    return request.patch<any, ApiResponse<any>>(`/users/me/notifications/${id}/read`);
  }

/**
   * 3. Đánh dấu đã đọc TẤT CẢ
   * Endpoint: /users/me/notifications/read
   */
  markAllRead() {
    const payload = { 
      markAll: true,
      mark_all: true, // Thêm biến snake_case để tránh lỗi Jackson Spring Boot
      notificationIds: [],
      notification_ids: [] // Thêm biến snake_case
    };
    return request.patch<any, ApiResponse<any>>('/users/me/notifications/read', payload);
  }

  /**
   * 4. Xóa thông báo
   * Endpoint: /users/me/notifications/{id}
   */
  delete(id: number) {
    return request.delete<any, ApiResponse<any>>(`/users/me/notifications/${id}`);
  }
}

export default new NotificationService();