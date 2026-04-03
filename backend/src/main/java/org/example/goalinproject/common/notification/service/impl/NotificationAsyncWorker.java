package org.example.goalinproject.common.notification.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.common.notification.email.EmailService;
import org.example.goalinproject.customer_relationship_management.integration.BrevoApiClient;
import org.example.goalinproject.entity.NotificationConfig;
import org.example.goalinproject.entity.NotificationQueue;
import org.example.goalinproject.entity.User;
import org.example.goalinproject.repository.NotificationConfigRepository;
import org.example.goalinproject.repository.NotificationQueueRepository;
import org.example.goalinproject.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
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
    private final BrevoApiClient brevoApiClient;

    @Value("${brevo.api.key}")
    private String brevoApiKey;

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
        JsonNode root = objectMapper.readTree(item.getPayload());

        // 🌟 FIX LỖI USER 0 (GUEST): Lấy email nhận trực tiếp từ tham số
        String targetEmail;
        if (item.getUserId() == 0L) {
            // Nếu là Guest, lôi email từ params ra
            targetEmail = root.path("params").path("email").asText();
            if (targetEmail == null || targetEmail.isEmpty()) {
                throw new RuntimeException("Guest Email is missing in params");
            }
        } else {
            // Nếu là Học viên/User thì mới Query DB
            User user = userRepository.findById(item.getUserId())
                    .orElseThrow(() -> new RuntimeException("User not found: " + item.getUserId()));
            targetEmail = user.getEmail();
        }

        // =====================================================================
        // TRƯỜNG HỢP 1: GỬI QUA TEMPLATE BREVO
        // =====================================================================
        if (root.has("templateId") && root.get("templateId").asLong() > 0) {
            Long tid = root.get("templateId").asLong();
            Map<String, Object> params = objectMapper.convertValue(root.get("params"), Map.class);

            // 🌟 Gọi thẳng BrevoApiClient
            boolean isSent = brevoApiClient.sendTransactionalEmail(brevoApiKey, targetEmail, tid, params);

            if (!isSent) {
                throw new RuntimeException("Brevo API Error");
            }
            return;
        }

        // =====================================================================
        // TRƯỜNG HỢP 2: GỬI QUA ROUTER (TỰ BUILD LAYOUT HTML TRONG JAVA)
        // =====================================================================
        if (root.has("type") && !root.get("type").asText().equals("TEXT")) {
            String typeStr = root.get("type").asText();
            Map<String, Object> params = objectMapper.convertValue(root.get("params"), Map.class);

            // 🌟 SỬA Ở ĐÂY: Dùng targetEmail thay cho user.getEmail()
            emailService.routeAndSendEmail(targetEmail, typeStr, params);
            return;
        }

        // =====================================================================
        // TRƯỜNG HỢP 3: GỬI DẠNG TEXT CƠ BẢN (BACKWARD COMPATIBILITY)
        // =====================================================================
        String subject = root.path("subject").asText("Thông báo từ GoalIn");
        String content = root.path("content").asText("");

        // 🌟 SỬA Ở ĐÂY: Dùng targetEmail thay cho user.getEmail()
        boolean isSent = emailService.sendEmailSync(targetEmail, subject, content);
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