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

        // 1. Kênh WEB
        if (channel == NotificationChannel.WEB_ONLY || channel == NotificationChannel.WEB_AND_EMAIL) {
            saveWebNotification(user, title, content, targetUrl, type);
        }

        // 2. Kênh EMAIL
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

            Long templateId = type.getTemplateId();

            if (templateId != null && templateId > 0) {
                payload.put("type", "TEMPLATE");
                payload.put("templateId", templateId);

                if (params == null) params = new HashMap<>();
                if (!params.containsKey("userName")) params.put("userName", user.getEmail()); // Sửa vì User không còn getFullName()
                if (!params.containsKey("email")) params.put("email", user.getEmail());

                payload.put("params", params);
            } else {
                payload.put("type", "TEXT");
                payload.put("subject", title);
                payload.put("content", content);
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
            // SỬA: Thay .user(user) thành .userId(user.getId())
            Notification notification = Notification.builder()
                    .userId(user.getId())
                    .title(title)
                    .content(content)
                    .type(type.name())
                    .actionTarget(targetUrl)
                    .isRead(false)
                    .deletedAt(null)
                    .build();
            notificationRepository.save(notification);
        } catch (Exception e) {
            log.error("Failed to save web notification", e);
        }
    }
}