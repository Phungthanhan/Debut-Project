package org.example.goalinproject.common.notification.service;

import org.example.goalinproject.common.notification.enums.NotificationChannel;
import org.example.goalinproject.common.notification.enums.NotificationType;
import org.example.goalinproject.common.notification.payload.NotificationPayload; // 🔥 Import chuẩn

import java.util.Map;

public interface NotificationFacadeService {

    /**
     * Hàm dùng chung để gửi thông báo (Facade Pattern)
     * Hệ thống sẽ tự quyết định gửi Email, lưu DB hoặc cả hai dựa vào tham số channel.
     *
     * @param userId: ID người nhận
     * @param title: Tiêu đề (Hiện đậm trên web, Subject trong email)
     * @param content: Nội dung
     * @param targetUrl: Link điều hướng (lưu vào actionTarget)
     * @param type: Loại thông báo (Lưu vào type)
     * @param channel: Kênh gửi (WEB, EMAIL, ALL)
     */
    // --- Hàm 1: Đầy đủ tham số (Có params để fill vào Template Email) ---
    void sendNotification(Long userId, String title, String content, String targetUrl,
                          NotificationType type, NotificationChannel channel,
                          NotificationPayload payload);

    // --- Hàm 2: Rút gọn (Tương thích ngược với code cũ - không cần params) ---
    void sendNotification(Long userId, String title, String content, String targetUrl,
                          NotificationType type, NotificationChannel channel);

    // Hàm mới DÀNH RIÊNG cho module CRM gửi mail tự động
    void sendCrmEmailNotification(Long userId, Long brevoTemplateId, NotificationPayload payload);

    void sendCrmEmailToGuest(String email, Long brevoTemplateId, NotificationPayload payload);
}