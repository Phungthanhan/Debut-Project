package org.example.goalinproject.common.notification.service;

import org.example.goalinproject.common.notification.dto.request.BatchMarkReadRequest;
import org.example.goalinproject.common.notification.dto.response.NotificationListResponse;
import org.example.goalinproject.common.notification.dto.response.NotificationResponse;

public interface NotificationService {

    /**
     * API-053: Get List (Lấy danh sách thông báo, có phân trang & lọc)
     */
    NotificationListResponse getUserNotifications(Long userId, int page, int limit, Boolean isRead);

    /**
     * API-054: Đánh dấu 1 tin là đã đọc
     */
    NotificationResponse markAsRead(Long userId, Long notificationId);

    /**
     * API-055: Đánh dấu nhiều tin đã đọc (Batch)
     */
    int batchMarkRead(Long userId, BatchMarkReadRequest request);

    /**
     * API-056: Xóa mềm thông báo (Soft Delete)
     */
    void deleteNotification(Long userId, Long notificationId);
}