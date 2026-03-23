package org.example.goalinproject.common.notification.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.common.notification.email.EmailService;
import org.example.goalinproject.entity.NotificationConfig;
import org.example.goalinproject.entity.NotificationQueue;
import org.example.goalinproject.entity.User;
import org.example.goalinproject.repository.NotificationConfigRepository;
import org.example.goalinproject.repository.NotificationQueueRepository;
import org.example.goalinproject.repository.UserRepository;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationAsyncWorker {

    private final UserRepository userRepository;
    private final EmailService emailService;
    private final ObjectMapper objectMapper;
    private final NotificationQueueRepository queueRepository;
    private final NotificationConfigRepository configRepository;

    @Async("notificationExecutor")
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void processNotificationItem(NotificationQueue item) {
        int maxRetryAttempts = getConfigIntValue("NOTIFICATION_MAX_RETRY", 3);

        try {
            if (!"PROCESSING".equals(item.getStatus())) {
                item.setStatus("PROCESSING");
            }

            if ("EMAIL".equalsIgnoreCase(item.getChannel())) {
                processSendEmail(item);
                item.setStatus("SENT");
                item.setErrorMessage(null);
            } else {
                item.setStatus("FAILED");
                item.setErrorMessage("Channel not supported");
            }

        } catch (Exception e) {
            log.error("Worker error Queue ID {}: {}", item.getId(), e.getMessage());
            int currentRetry = item.getRetryCount() + 1;
            item.setRetryCount(currentRetry);
            item.setErrorMessage(e.getMessage());

            if (currentRetry >= maxRetryAttempts) {
                item.setStatus("FAILED");
            } else {
                item.setStatus("PENDING");
            }
        }
        queueRepository.save(item);
    }

    private void processSendEmail(NotificationQueue item) throws Exception {
        User user = userRepository.findById(item.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found: " + item.getUserId()));

        JsonNode root = objectMapper.readTree(item.getPayload());

        // =====================================================================
        // TRƯỜNG HỢP 1: GỬI THEO TEMPLATE TRÊN BREVO WEB (CÓ TEMPLATE ID)
        // =====================================================================
        if (root.has("templateId") && root.get("templateId").asLong() > 0) {
            Long tid = root.get("templateId").asLong();
            Map<String, Object> params = objectMapper.convertValue(root.get("params"), Map.class);

            // params lúc này đã chứa đủ buttonText, targetUrl...
            boolean isSent = emailService.sendTemplateEmail(user.getEmail(), tid, params);
            if (!isSent) {
                throw new RuntimeException("Brevo API Error");
            }
            return;
        }
        // =====================================================================
        // TRƯỜNG HỢP 2: GỬI QUA ROUTER (TỰ BUILD LAYOUT HTML TRONG JAVA)
        // =====================================================================
        // Lưu ý: typeStr này sẽ khớp với tên của Enum NotificationType (VD: WAITLIST_INVITE)
        if (root.has("type") && !root.get("type").asText().equals("TEXT")) {
            String typeStr = root.get("type").asText();
            Map<String, Object> params = objectMapper.convertValue(root.get("params"), Map.class);

            // Gọi hàm Router ở EmailServiceImpl để nó tự build khung HTML và gửi
            emailService.routeAndSendEmail(user.getEmail(), typeStr, params);
            return;
        }

        // =====================================================================
        // TRƯỜNG HỢP 3: GỬI DẠNG TEXT CƠ BẢN (BACKWARD COMPATIBILITY)
        // =====================================================================
        String subject = root.path("subject").asText("Thông báo từ GoalIn");
        String content = root.path("content").asText("");

        boolean isSent = emailService.sendEmailSync(user.getEmail(), subject, content);
        if (!isSent) {
            throw new RuntimeException("Brevo API Error: Failed to send Basic Email");
        }
    }

    private int getConfigIntValue(String key, int defaultValue) {
        try {
            Optional<NotificationConfig> configOpt = configRepository.findByConfigKey(key);
            if (configOpt.isPresent()) {
                return Integer.parseInt(configOpt.get().getConfigValue());
            }
        } catch (Exception e) {
            // Ignore
        }
        return defaultValue;
    }
}