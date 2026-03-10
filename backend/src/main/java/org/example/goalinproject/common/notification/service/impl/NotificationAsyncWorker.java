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
        boolean isSent;

        // KIỂM TRA LOẠI EMAIL DỰA TRÊN PAYLOAD
        if (root.has("templateId") && root.get("templateId").asLong() > 0) {
            // --- GỬI THEO TEMPLATE ---
            Long tid = root.get("templateId").asLong();
            Map<String, Object> params = objectMapper.convertValue(root.get("params"), Map.class);

            isSent = emailService.sendTemplateEmail(user.getEmail(), tid, params);
        } else {
            // --- GỬI THEO TEXT (CŨ) ---
            String subject = root.path("subject").asText("Thông báo từ GoalIn");
            String content = root.path("content").asText("");

            isSent = emailService.sendEmailSync(user.getEmail(), subject, content);
        }

        if (!isSent) {
            throw new RuntimeException("Email Service returned false (API Error)");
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