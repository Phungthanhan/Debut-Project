package org.example.goalinproject.system_governance.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.common.exception.AppException;
import org.example.goalinproject.common.exception.ErrorCode;
import org.example.goalinproject.common.notification.enums.NotificationType;
import org.example.goalinproject.common.notification.payload.NotificationPayloads;
import org.example.goalinproject.common.notification.service.NotificationFacadeService;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.repository.UserRepository;
import org.example.goalinproject.system_governance.dto.request.RecoveryRequest;
import org.example.goalinproject.system_governance.repository.SARoleRepository;
import org.example.goalinproject.system_governance.repository.SASystemConfigRepository;
import org.example.goalinproject.system_governance.service.MasterRecoveryService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
@Slf4j // Thêm annotation này để ghi log
public class MasterRecoveryServiceImpl implements MasterRecoveryService {
    private final SASystemConfigRepository configRepository;
    private final UserRepository userRepository;
    private final SARoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    // 🌟 1. THAY THẾ EmailService BẰNG NotificationFacadeService
    private final NotificationFacadeService notificationFacadeService;

    @Value("${app.security.master-admin-email}")
    private String masterAdminEmail;

    // 🌟 2. MANG CẤU HÌNH EMAIL CẢNH BÁO TỪ EMAIL_SERVICE SANG ĐÂY
    @Value("${app.security.alert-emails:}")
    private String alertEmails;

    private final Map<String, Integer> attemptsCache = new ConcurrentHashMap<>();
    private final int MAX_ATTEMPTS = 3;

    @Override
    @Transactional
    public String executeForceRecovery(RecoveryRequest request) {
        String newAdminEmail = request.getEmail();
        String rawKey = request.getKey();

        // 1. Rate Limit gắt - Bảo mật tuyệt đối
        if (attemptsCache.getOrDefault(newAdminEmail, 0) >= MAX_ATTEMPTS) {
            sendCriticalAlertToQueue("🚨 PHÁT HIỆN TẤN CÔNG: Email " + newAdminEmail + " bị block do nhập sai Recovery Key quá nhiều lần.");
            throw new AppException(ErrorCode.TOO_MANY_REQUESTS);
        }

        SystemConfig config = configRepository.findByKey("SYSTEM_RECOVERY_KEY")
                .orElseThrow(() -> new AppException(ErrorCode.SYSTEM_ERROR));

        // 2. Kiểm tra mã
        if (!passwordEncoder.matches(rawKey, config.getValue())) {
            int attempts = attemptsCache.getOrDefault(newAdminEmail, 0) + 1;
            attemptsCache.put(newAdminEmail, attempts);

            sendCriticalAlertToQueue("⚠️ CẢNH BÁO: Nhập sai Recovery Key lần thứ " + attempts + " cho tài khoản " + newAdminEmail);
            throw new AppException(ErrorCode.INVALID_RECOVERY_KEY);
        }

        // 3. Thực thi chiếm quyền
        User newAdmin = userRepository.findByEmail(newAdminEmail)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        Role saRole = roleRepository.findByName("SUPER_ADMIN")
                .orElseThrow(() -> new AppException(ErrorCode.SYSTEM_ERROR));

        // Quét và gỡ sạch Super Admin cũ (Chỉ duy nhất 1 Super Admin tồn tại)
        List<User> oldAdmins = userRepository.findByRoles_Name("SUPER_ADMIN");
        for (User old : oldAdmins) {
            old.getRoles().remove(saRole);
            userRepository.save(old);
        }

        newAdmin.getRoles().add(saRole);
        userRepository.save(newAdmin);

        // 4. ROTATE KEY - Vượt kỳ vọng: Mã cũ chết ngay, sinh mã mới bảo mật hơn
        String nextRawKey = UUID.randomUUID().toString().replace("-", "").toUpperCase().substring(0, 16);
        config.setValue(passwordEncoder.encode(nextRawKey));
        configRepository.save(config);

        // 5. Cleanup & Notify
        attemptsCache.remove(newAdminEmail);
        sendCriticalAlertToQueue("✅ THÀNH CÔNG: Hệ thống đã được khôi phục quyền Super Admin bởi " + newAdminEmail);

        return nextRawKey;
    }

    /**
     * 🌟 HÀM HELPER: Lặp qua danh sách email Ops/Dev để đẩy cảnh báo vào Queue
     */
    private void sendCriticalAlertToQueue(String message) {
        if (alertEmails == null || alertEmails.trim().isEmpty()) {
            log.warn("Chưa cấu hình app.security.alert-emails, bỏ qua gửi cảnh báo.");
            return;
        }

        String[] recipients = alertEmails.split(",");
        for (String to : recipients) {
            try {
                // 🌟 CHUẨN ENTERPRISE: Dùng Object Payload
                // Do hàm này không có nút bấm, targetUrl để null
                NotificationPayloads.SystemAlertPayload payload = new NotificationPayloads.SystemAlertPayload(
                        "Quản trị viên",
                        "Phát hiện sự kiện bảo mật: " + message,
                        null
                );

                notificationFacadeService.sendCrmEmailToGuest(
                        to.trim(),
                        NotificationType.SYSTEM_ERROR_ALERT.getFallbackTemplateId(), // 🔥 Enum mới
                        payload
                );
            } catch (Exception e) {
                log.error("Lỗi khi đẩy cảnh báo bảo mật vào Queue cho {}", to, e);
            }
        }
    }
}