package org.example.goalinproject.common.notification.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.notification.dto.request.BatchMarkReadRequest;
import org.example.goalinproject.common.notification.service.NotificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
// SỬA: Bỏ "/api/v1" đi
@RequestMapping("/users/me/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;
    // Bỏ JwtDecoder vì Spring Security đã tự làm việc này ở tầng Filter

    // Helper: Trích xuất UserID từ Jwt Principal an toàn
    // (Tránh lỗi ClassCastException Integer -> Long)
    private Long extractUserId(Jwt jwt) {
        Object userIdClaim = jwt.getClaim("userId"); // Key này phải khớp với key trong Token của bạn (sub, id, userId...)
        if (userIdClaim == null) {
            throw new RuntimeException("Invalid Token: userId claim missing");
        }
        // Chuyển đổi an toàn bất kể JWT lưu là Integer hay Long
        return Long.valueOf(userIdClaim.toString());
    }

    // --- API-053: Lấy danh sách thông báo ---
    @GetMapping
    public ResponseEntity<?> getUserNotifications(
            @AuthenticationPrincipal Jwt jwt, // Spring tự inject Token đã giải mã vào đây
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(name = "is_read", required = false) Boolean isRead // Map param "is_read" -> biến "isRead"
    ) {
        Long userId = extractUserId(jwt);

        var responseData = notificationService.getUserNotifications(userId, page, limit, isRead);

        return buildResponse(200, "Success", responseData);
    }

    // --- API-054: Đánh dấu đã đọc (1 cái) ---
    @PatchMapping("/{id}/read")
    public ResponseEntity<?> markAsRead(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable("id") Long notificationId
    ) {
        Long userId = extractUserId(jwt);

        var responseData = notificationService.markAsRead(userId, notificationId);

        return buildResponse(200, "Marked as read", responseData);
    }

    // --- API-055: Batch Mark Read (Nhiều cái) ---
    @PatchMapping("/read")
    public ResponseEntity<?> batchMarkAsRead(
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody BatchMarkReadRequest request
    ) {
        Long userId = extractUserId(jwt);

        int updatedCount = notificationService.batchMarkRead(userId, request);

        Map<String, Object> data = new HashMap<>();
        data.put("updated_count", updatedCount);

        return buildResponse(200, "Success", data);
    }


    // API-056: DELETE /users/me/notifications/{id}
    // (Spring sẽ tự ghép thành /api/v1/users/me/notifications/{id})
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteNotification(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable("id") Long notificationId
    ) {
        Long userId = extractUserId(jwt); // Hàm helper đã viết ở bài trước

        notificationService.deleteNotification(userId, notificationId);

        return buildResponse(200, "Notification deleted successfully", null);
    }

    // --- Private Helper: Build Response Map chuẩn ---
    // Giúp code gọn hơn, không phải viết lại Map<String, Object> nhiều lần
    private ResponseEntity<Map<String, Object>> buildResponse(int code, String message, Object data) {
        Map<String, Object> response = new HashMap<>();
        response.put("code", code);
        response.put("message", message);
        response.put("data", data);
        return ResponseEntity.ok(response);
    }
}