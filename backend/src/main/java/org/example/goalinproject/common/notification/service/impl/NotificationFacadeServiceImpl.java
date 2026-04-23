package org.example.goalinproject.common.notification.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.common.notification.enums.NotificationChannel;
import org.example.goalinproject.common.notification.enums.NotificationType;
import org.example.goalinproject.common.notification.service.NotificationFacadeService;
import org.example.goalinproject.entity.Notification;
import org.example.goalinproject.entity.NotificationQueue;
import org.example.goalinproject.entity.User;
import org.example.goalinproject.repository.NotificationQueueRepository;
import org.example.goalinproject.repository.NotificationRepository;
import org.example.goalinproject.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.fasterxml.jackson.core.type.TypeReference;
import org.example.goalinproject.common.notification.payload.NotificationPayload;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationFacadeServiceImpl implements NotificationFacadeService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final NotificationQueueRepository queueRepository;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public void sendNotification(Long userId, String title, String content, String targetUrl,
                                 NotificationType type, NotificationChannel channel,
                                 NotificationPayload payload) {

        // 🔥 THÊM DÒNG LOG NÀY VÀO ĐẦU HÀM
        log.warn("🚨 [DEBUG GỬI THÔNG BÁO] - Đang xử lý Type: {}, Channel yêu cầu: {}", type, channel);

        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            log.warn("User ID {} not found, skip notification.", userId);
            return;
        }

        // 🔥 CHUYỂN ĐỔI PAYLOAD THÀNH MAP ĐỂ XỬ LÝ
        Map<String, Object> params = new HashMap<>();
        if (payload != null) {
            params = objectMapper.convertValue(payload, new TypeReference<Map<String, Object>>() {});
        }

        // 1. Kênh WEB (Lưu vào DB để hiện quả chuông)
        if (channel == NotificationChannel.WEB_ONLY || channel == NotificationChannel.WEB_AND_EMAIL) {
            saveWebNotification(user, title, content, targetUrl, type);
        }

        // 2. Kênh EMAIL (Đẩy vào Queue chờ Worker gửi)
        if (channel == NotificationChannel.EMAIL_ONLY || channel == NotificationChannel.WEB_AND_EMAIL) {
            pushToEmailQueue(user, title, content, targetUrl, type, params);
        }
    }

    @Override
    public void sendNotification(Long userId, String title, String content, String targetUrl,
                                 NotificationType type, NotificationChannel channel) {
        sendNotification(userId, title, content, targetUrl, type, channel, (NotificationPayload) null);
    }

    // [ĐÃ SỬA]: Thêm String targetUrl vào tham số của hàm và fix getFallbackTemplateId
    private void pushToEmailQueue(User user, String title, String content, String targetUrl, NotificationType type, Map<String, Object> params) {
        try {
            Map<String, Object> payload = new HashMap<>();

            // Đảm bảo params không bao giờ null
            if (params == null) {
                params = new HashMap<>();
            }

            // ====================================================================
            // CHUẨN HÓA DATA CONTRACT THEO TEMPLATE KÉO THẢ BREVO
            // ====================================================================

            // 1. Các biến chuẩn (Bắt buộc cho Template 6)
            String displayName = (user.getEmail() != null) ? user.getEmail() : "bạn";

            params.putIfAbsent("recipientName", displayName);
            params.putIfAbsent("subjectTitle", title);
            params.putIfAbsent("mainMessage", content);

            // 2. Nút bấm (Sử dụng targetUrl vừa được truyền xuống)
            if (targetUrl != null && !targetUrl.isEmpty() && !params.containsKey("buttonUrl")) {
                params.put("buttonUrl", targetUrl);
                params.putIfAbsent("buttonText", "Xem chi tiết");
            }

            // 3. Vẫn giữ các biến cũ (email) để EmailServiceImpl biết đường gửi tới ai
            params.putIfAbsent("email", user.getEmail());

            // Bắt buộc phải có params trong payload để Router có data
            payload.put("params", params);

            // Backup subject & content cho trường hợp gửi TEXT thuần (Dự phòng)
            payload.put("subject", title);
            payload.put("content", content);

            // Luôn truyền đúng tên Enum Type (VD: WAITLIST_INVITE) vào payload
            if (type != null) {
                payload.put("type", type.name());

                // 🔥 ĐÃ SỬA: Dùng getFallbackTemplateId() thay vì getTemplateId()
                Long templateId = type.getFallbackTemplateId();
                if (templateId != null && templateId > 0) {
                    payload.put("templateId", templateId);
                }
            } else {
                payload.put("type", "TEXT");
            }

            NotificationQueue queueItem = NotificationQueue.builder()
                    .userId(user.getId())
                    .channel("EMAIL")
                    .status("PENDING")
                    .payload(objectMapper.writeValueAsString(payload))
                    .retryCount(0)
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            queueRepository.save(queueItem);
            log.info("Queue email saved for User {}", user.getId());

        } catch (Exception e) {
            log.error("Error pushing email to queue", e);
        }
    }

    private void saveWebNotification(User user, String title, String content, String targetUrl, NotificationType type) {
        try {
            Notification notification = Notification.builder()
                    .userId(user.getId())
                    .title(title)
                    .content(content)
                    .type(type != null ? type.name() : "SYSTEM")
                    .actionTarget(targetUrl)
                    .isRead(false)
                    .deletedAt(null)
                    .build();
            notificationRepository.save(notification);
        } catch (Exception e) {
            log.error("Failed to save web notification", e);
        }
    }

    @Override
    public void sendCrmEmailNotification(Long userId, Long brevoTemplateId, NotificationPayload payloadObj) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) return;

        try {
            Map<String, Object> payload = new HashMap<>();

            // 🔥 CHUYỂN ĐỔI PAYLOAD
            Map<String, Object> params = new HashMap<>();
            if (payloadObj != null) {
                params = objectMapper.convertValue(payloadObj, new TypeReference<Map<String, Object>>() {});
            }
            params.putIfAbsent("email", user.getEmail());

            payload.put("params", params);
            payload.put("type", NotificationType.CRM_AUTOMATION.name()); // ✅ Chuẩn liên kết Enum
            payload.put("templateId", brevoTemplateId);

            NotificationQueue queueItem = NotificationQueue.builder()
                    .userId(user.getId())
                    .channel("EMAIL")
                    .status("PENDING")
                    .payload(objectMapper.writeValueAsString(payload))
                    .retryCount(0)
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            queueRepository.save(queueItem);
            log.info("Đã đẩy CRM Email vào Queue cho User {} với Brevo Template ID {}", user.getId(), brevoTemplateId);

        } catch (Exception e) {
            log.error("Lỗi đẩy CRM email vào queue", e);
        }
    }

    @Override
    public void sendCrmEmailToGuest(String email, Long brevoTemplateId, NotificationPayload payloadObj) {
        if (email == null || email.trim().isEmpty()) return;

        try {
            Map<String, Object> payload = new HashMap<>();

            // 🔥 CHUYỂN ĐỔI PAYLOAD
            Map<String, Object> params = new HashMap<>();
            if (payloadObj != null) {
                params = objectMapper.convertValue(payloadObj, new TypeReference<Map<String, Object>>() {});
            }
            params.put("email", email);

            payload.put("params", params);
            payload.put("type", NotificationType.CRM_AUTOMATION.name()); // ✅ Chuẩn liên kết Enum
            payload.put("templateId", brevoTemplateId);

            NotificationQueue queueItem = NotificationQueue.builder()
                    .userId(0L)
                    .channel("EMAIL")
                    .status("PENDING")
                    .payload(objectMapper.writeValueAsString(payload))
                    .retryCount(0)
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            queueRepository.save(queueItem);
            log.info("Đã đẩy CRM Email vào Queue cho Khách lạ [{}] với Template ID {}", email, brevoTemplateId);

        } catch (Exception e) {
            log.error("Lỗi đẩy CRM email của Guest vào queue", e);
        }
    }
}