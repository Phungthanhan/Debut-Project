package org.example.goalinproject.system_governance.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.exception.AppException;
import org.example.goalinproject.common.exception.ErrorCode;
import org.example.goalinproject.common.notification.email.EmailService;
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
public class MasterRecoveryServiceImpl implements MasterRecoveryService {
    private final SASystemConfigRepository configRepository;
    private final UserRepository userRepository;
    private final SARoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    @Value("${app.security.master-admin-email}")
    private String masterAdminEmail;

    private final Map<String, Integer> attemptsCache = new ConcurrentHashMap<>();
    private final int MAX_ATTEMPTS = 3;

    @Transactional
    public String executeForceRecovery(RecoveryRequest request) {
        String newAdminEmail = request.getEmail();
        String rawKey = request.getKey();

        // 1. Rate Limit gắt - Bảo mật tuyệt đối
        if (attemptsCache.getOrDefault(newAdminEmail, 0) >= MAX_ATTEMPTS) {
            emailService.sendCriticalAlert("🚨 PHÁT HIỆN TẤN CÔNG: Email " + newAdminEmail + " bị block do nhập sai Recovery Key quá nhiều lần.");
            throw new AppException(ErrorCode.TOO_MANY_REQUESTS);
        }

        SystemConfig config = configRepository.findByKey("SYSTEM_RECOVERY_KEY")
                .orElseThrow(() -> new AppException(ErrorCode.SYSTEM_ERROR));

        // 2. Kiểm tra mã
        if (!passwordEncoder.matches(rawKey, config.getValue())) {
            int attempts = attemptsCache.getOrDefault(newAdminEmail, 0) + 1;
            attemptsCache.put(newAdminEmail, attempts);

            emailService.sendCriticalAlert("⚠️ CẢNH BÁO: Nhập sai Recovery Key lần thứ " + attempts + " cho tài khoản " + newAdminEmail);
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
        emailService.sendCriticalAlert("✅ THÀNH CÔNG: Hệ thống đã được khôi phục quyền Super Admin bởi " + newAdminEmail);

        return nextRawKey;
    }
}