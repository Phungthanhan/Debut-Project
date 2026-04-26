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

import java.util.HashMap;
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

        String targetEmail;
        if (item.getUserId() == 0L) {
            targetEmail = root.path("params").path("email").asText();
            if (targetEmail == null || targetEmail.isEmpty()) throw new RuntimeException("Guest Email is missing");
        } else {
            User user = userRepository.findById(item.getUserId())
                    .orElseThrow(() -> new RuntimeException("User not found: " + item.getUserId()));
            targetEmail = user.getEmail();
        }

        String typeStr = root.has("type") ? root.get("type").asText() : "TEXT";


        // =====================================================================
// TRƯỜNG HỢP 1: CHỈ ĐI TẮT NẾU LÀ CHIẾN DỊCH CRM (Không có Type cố định trong DB)
// =====================================================================
        if ("CRM_AUTOMATION".equals(typeStr) && root.has("templateId")) {
            Long tid = root.get("templateId").asLong();

            // 🌟 1. BÓC TÁCH THÊM CAMPAIGN ID (Dùng dự phòng null nếu rớt data)
            Long campId = null;
            if (root.has("campaignId") && !root.get("campaignId").isNull()) {
                campId = root.get("campaignId").asLong();
            }

            Map<String, Object> params = objectMapper.convertValue(root.get("params"), Map.class);

            // 🌟 2. TRUYỀN THÊM campId VÀO TRƯỚC tid (Đúng thứ tự hàm vừa sửa)
            boolean isSent = brevoApiClient.sendTransactionalEmail(brevoApiKey, targetEmail, campId, tid, params);

            if (!isSent) throw new RuntimeException("Brevo API Error (CRM Automation)");
            return;
        }

        // =====================================================================
        // TRƯỜNG HỢP 2: TẤT CẢ CÁC TYPE KHÁC PHẢI ĐI QUA ROUTER ĐỂ CHECK DATABASE
        // (Bao gồm Coaching, LMS, System, DISC...)
        // =====================================================================
        if (!"TEXT".equals(typeStr)) {
            Map<String, Object> params = objectMapper.convertValue(root.get("params"), Map.class);

            // Truyền thẳng templateId "cũ" xuống params để Router làm Fallback nếu DB trống
            if (root.has("templateId")) {
                params.put("fallbackTemplateId", root.get("templateId").asLong());
            }

            emailService.routeAndSendEmail(targetEmail, typeStr, params);
            return;
        }

        // =====================================================================
        // TRƯỜNG HỢP 3: FALLBACK BẢO VỆ CHO EMAIL TEXT CŨ (Ép dùng Template 6)
        // =====================================================================
        String subject = root.path("subject").asText("Thông báo từ GoalIn");
        String content = root.path("content").asText("");

        // Tự động bọc TEXT thành biến để ném vào Template thay vì gửi raw HTML
        Map<String, Object> fallbackParams = new HashMap<>();
        fallbackParams.put("subjectTitle", subject);
        fallbackParams.put("mainMessage", content);

        emailService.routeAndSendEmail(targetEmail, "SYSTEM", fallbackParams);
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