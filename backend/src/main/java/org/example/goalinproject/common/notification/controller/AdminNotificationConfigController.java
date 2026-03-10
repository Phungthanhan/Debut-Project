package org.example.goalinproject.common.notification.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.notification.dto.response.NotificationConfigResponse;
import org.example.goalinproject.common.notification.service.NotificationConfigService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/internal/notification-configs")
@RequiredArgsConstructor
public class AdminNotificationConfigController {

    private final NotificationConfigService configService;

    @Value("${app.internal.secret-key:MySuperSecretKey123}")
    private String internalSecretKey;

    /**
     * API ĐA NĂNG: Cập nhật bất kỳ cấu hình nào theo Key
     * URL: PUT /internal/notification-configs/{key}
     * Ví dụ 1: PUT .../CLASS_SCAN_WINDOW_MINUTES  body: {"value": "60"}
     * Ví dụ 2: PUT .../NOTIFICATION_MAX_RETRY      body: {"value": "5"}
     * Ví dụ 3: PUT .../NOTIFICATION_CLEANUP_DAYS   body: {"value": "30"}
     */
    @PutMapping("/{key}")
    public ResponseEntity<?> updateGenericConfig(
            @PathVariable String key,
            @RequestHeader(value = "X-Internal-Secret", required = false) String secret,
            @RequestBody Map<String, String> body
    ) {
        // 1. Bảo mật (Security Check)
        if (secret == null || !internalSecretKey.equals(secret)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("code", 401, "message", "Unauthorized Access: Invalid Secret Key"));
        }

        // 2. Validate dữ liệu đầu vào
        String value = body.get("value");
        // Hỗ trợ cả trường hợp cũ là "minutes" để tương thích ngược nếu cần
        if (value == null) {
            value = body.get("minutes");
        }

        if (value == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("code", 400, "message", "Missing 'value' parameter in body"));
        }

        try {
            // 3. Gọi Service cập nhật
            NotificationConfigResponse result = configService.updateConfig(key, value);

            return ResponseEntity.ok(Map.of(
                    "code", 200,
                    "message", "Configuration updated successfully",
                    "data", result
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("code", 500, "message", "Error updating config: " + e.getMessage()));
        }
    }

    /**
     * API Lấy giá trị cấu hình hiện tại (Để hiển thị lên Form Admin)
     * URL: GET /internal/notification-configs/{key}
     */
    @GetMapping("/{key}")
    public ResponseEntity<?> getConfig(
            @PathVariable String key,
            @RequestHeader(value = "X-Internal-Secret", required = false) String secret
    ) {
        if (secret == null || !internalSecretKey.equals(secret)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return ResponseEntity.ok(configService.getConfig(key));
    }
}