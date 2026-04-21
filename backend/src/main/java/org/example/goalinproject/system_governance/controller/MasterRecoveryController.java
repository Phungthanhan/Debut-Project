package org.example.goalinproject.system_governance.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.common.notification.enums.NotificationType;
import org.example.goalinproject.common.notification.payload.NotificationPayloads;
import org.example.goalinproject.common.notification.service.NotificationFacadeService;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.system_governance.dto.request.RecoveryRequest;
import org.example.goalinproject.system_governance.service.MasterRecoveryService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/system-governance/recovery")
@RequiredArgsConstructor
@Slf4j // Thêm annotation này để in log lỗi nếu có
public class MasterRecoveryController {

    private final MasterRecoveryService recoveryService;
    // 🌟 1. THAY THẾ EmailService BẰNG NotificationFacadeService
    private final NotificationFacadeService notificationFacadeService;

    // 🌟 2. Gọi danh sách email nhận cảnh báo từ application.yml
    @Value("${app.security.alert-emails:}")
    private String alertEmails;

    @PostMapping("/execute")
    public ResponseEntity<ApiResponse<String>> recover(
            @RequestBody RecoveryRequest request,
            HttpServletRequest httpServletRequest) { // Inject request để lấy IP

        String clientIp = getClientIp(httpServletRequest);

        // Thực thi cưỡng chế
        String nextKey = recoveryService.executeForceRecovery(request);

        // 🌟 3. Gọi qua hàm Helper để đẩy vào Queue
        sendCriticalAlertToQueue("✅ THÀNH CÔNG: Quyền Super Admin đã được phục hồi từ IP: " + clientIp);

        return ResponseEntity.ok(ApiResponse.success(
                nextKey,
                "Cưỡng chế Super Admin thành công. Vui lòng lưu lại Master Key mới này!"
        ));
    }

    // 🔥 HÀM HELPER: Xử lý đóng gói và đưa email cảnh báo BẢO MẬT vào Queue
    private void sendCriticalAlertToQueue(String message) {
        if (alertEmails == null || alertEmails.trim().isEmpty()) {
            log.warn("Chưa cấu hình app.security.alert-emails, bỏ qua gửi cảnh báo.");
            return;
        }

        String[] recipients = alertEmails.split(",");
        for (String to : recipients) {
            try {
                // 🌟 CHUẨN ENTERPRISE: Dùng Object Payload thay vì Map
                NotificationPayloads.SystemAlertPayload payload = new NotificationPayloads.SystemAlertPayload(
                        "Quản trị viên",
                        "Phát hiện sự kiện bảo mật: " + message,
                        null // Không có actionUrl
                );

                // Dùng hàm sendCrmEmailToGuest vì email nhận cảnh báo (Ops/Dev) có thể không nằm trong Database
                notificationFacadeService.sendCrmEmailToGuest(
                        to.trim(),
                        NotificationType.SYSTEM_SECURITY_ALERT.getFallbackTemplateId(), // 🔥 ĐÃ SỬA THÀNH ENUM MỚI
                        payload // 🔥 ĐÃ SỬA: Truyền payload vào thay vì params
                );
            } catch (Exception e) {
                log.error("Lỗi khi đẩy cảnh báo bảo mật vào Queue cho {}", to, e);
            }
        }
    }

    // 🔥 HÀM HELPER LẤY IP CHUẨN (Hỗ trợ qua Proxy/Cloudflare)
    private String getClientIp(HttpServletRequest request) {
        String remoteAddr = "";
        if (request != null) {
            remoteAddr = request.getHeader("X-Forwarded-For");
            if (remoteAddr == null || "".equals(remoteAddr)) {
                remoteAddr = request.getRemoteAddr();
            }
        }
        return remoteAddr;
    }
}