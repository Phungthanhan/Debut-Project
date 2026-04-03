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
                                 Map<String, Object> params) {

        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            log.warn("User ID {} not found, skip notification.", userId);
            return;
        }

        // 1. Kênh WEB (Lưu vào DB để hiện quả chuông)
        if (channel == NotificationChannel.WEB_ONLY || channel == NotificationChannel.WEB_AND_EMAIL) {
            saveWebNotification(user, title, content, targetUrl, type);
        }

        // 2. Kênh EMAIL (Đẩy vào Queue chờ Worker gửi)
        if (channel == NotificationChannel.EMAIL_ONLY || channel == NotificationChannel.WEB_AND_EMAIL) {
            pushToEmailQueue(user, title, content, type, params);
        }
    }

    @Override
    public void sendNotification(Long userId, String title, String content, String targetUrl,
                                 NotificationType type, NotificationChannel channel) {
        Map<String, Object> defaultParams = new HashMap<>();
        defaultParams.put("TITLE", title);
        defaultParams.put("MESSAGE", content);

        sendNotification(userId, title, content, targetUrl, type, channel, defaultParams);
    }

    private void pushToEmailQueue(User user, String title, String content, NotificationType type, Map<String, Object> params) {
        try {
            Map<String, Object> payload = new HashMap<>();

            // Đảm bảo params không bao giờ null
            if (params == null) {
                params = new HashMap<>();
            }

            // Gắn các thông tin cơ bản phòng hờ
            params.putIfAbsent("userName", user.getEmail());
            params.putIfAbsent("email", user.getEmail());
            params.putIfAbsent("TITLE", title);
            params.putIfAbsent("MESSAGE", content);

            // Bắt buộc phải có params trong payload để Router có data build HTML
            payload.put("params", params);

            // Backup subject & content cho trường hợp gửi TEXT thuần
            payload.put("subject", title);
            payload.put("content", content);

            // [QUAN TRỌNG ĐÃ SỬA]: Luôn truyền đúng tên Enum Type (VD: WAITLIST_INVITE) vào payload
            if (type != null) {
                payload.put("type", type.name());

                // Nếu dùng mẫu sẵn trên Brevo Web thì truyền thêm ID
                Long templateId = type.getTemplateId();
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
                    // Lưu lại type để App biết icon/màu sắc trên quả chuông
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



    // Hàm mới DÀNH RIÊNG cho module CRM gửi mail tự động
    @Override
    public void sendCrmEmailNotification(Long userId, Long brevoTemplateId, Map<String, Object> dynamicVariables) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) return;

        try {
            Map<String, Object> payload = new HashMap<>();

            // Đưa các biến động (Tên, Lớp học,...) vào params để Worker gửi sang Brevo
            payload.put("params", dynamicVariables != null ? dynamicVariables : new HashMap<>());

            payload.put("type", "CRM_AUTOMATION");

            // TRUYỀN THẲNG ID TỪ DATABASE VÀO ĐÂY, KHÔNG DÙNG ENUM NỮA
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

    // 🌟 THÊM HÀM NÀY ĐỂ GỬI MAIL CHO LEAD KHÔNG CÓ TÀI KHOẢN (GUEST)
    @Override
    public void sendCrmEmailToGuest(String email, Long brevoTemplateId, Map<String, Object> dynamicVariables) {
        if (email == null || email.trim().isEmpty()) return;

        try {
            Map<String, Object> payload = new HashMap<>();

            // Đảm bảo params không null
            Map<String, Object> params = dynamicVariables != null ? dynamicVariables : new HashMap<>();
            params.put("email", email); // Cực kỳ quan trọng để Worker biết đường gửi

            payload.put("params", params);
            payload.put("type", "CRM_AUTOMATION");
            payload.put("templateId", brevoTemplateId);

            NotificationQueue queueItem = NotificationQueue.builder()
                    .userId(0L) // Gán = 0 hoặc null để ám chỉ đây là Guest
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