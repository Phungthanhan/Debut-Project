package org.example.goalinproject.system_governance.controller;

import jakarta.servlet.http.HttpServletRequest; // Thêm import này
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.notification.email.EmailService;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.system_governance.dto.request.RecoveryRequest;
import org.example.goalinproject.system_governance.service.MasterRecoveryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/system-governance/recovery")
@RequiredArgsConstructor
public class MasterRecoveryController {

    private final MasterRecoveryService recoveryService;
    private final EmailService emailService;

    @PostMapping("/execute")
    public ResponseEntity<ApiResponse<String>> recover(
            @RequestBody RecoveryRequest request,
            HttpServletRequest httpServletRequest) { // Inject request để lấy IP

        String clientIp = getClientIp(httpServletRequest);

        // Thực thi cưỡng chế
        String nextKey = recoveryService.executeForceRecovery(request);

        // Log hành động thành công kèm IP
        emailService.sendCriticalAlert("✅ THÀNH CÔNG: Quyền Super Admin đã được phục hồi từ IP: " + clientIp);

        return ResponseEntity.ok(ApiResponse.success(
                nextKey,
                "Cưỡng chế Super Admin thành công. Vui lòng lưu lại Master Key mới này!"
        ));
    }

    @GetMapping("/access-alert")
    public ResponseEntity<ApiResponse<String>> accessAlert(HttpServletRequest request) {
        // Gọi hàm helper để lấy IP
        String clientIp = getClientIp(request);

        emailService.sendCriticalAlert("🚨 CẢNH BÁO: Trang Phục hồi Hệ thống bí mật vừa được truy cập từ IP: " + clientIp);

        return ResponseEntity.ok(ApiResponse.success("Access logged"));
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