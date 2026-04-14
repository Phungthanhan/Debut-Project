package org.example.goalinproject.system_governance.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.exception.AppException;
import org.example.goalinproject.common.exception.ErrorCode;
import org.example.goalinproject.common.notification.email.EmailService;
import org.example.goalinproject.disc.enums.VerificationChannel;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.common.response.ResponseObject;
import org.example.goalinproject.repository.VerificationCodeRepository;
import org.example.goalinproject.system_governance.dto.request.UpdateSystemRuleRequest;
import org.example.goalinproject.system_governance.repository.*;
import org.example.goalinproject.system_governance.service.AuditLogService;
import org.example.goalinproject.system_governance.service.SystemSettingService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class SystemSettingServiceImpl implements SystemSettingService {

    private final SAFeatureFlagRepository featureFlagRepository;
    private final SASystemConfigRepository systemConfigRepository;
    private final VerificationCodeRepository verificationCodeRepository;
    private final EmailService emailService;
    private final AuditLogService auditLogService;

    @Override
    public ResponseObject<?> getFeatureFlags(String environment) {
        return new ResponseObject<>(featureFlagRepository.findAll(), HttpStatus.OK, "Success");
    }

    @Override
    @Transactional
    public void sendOtpToEmail(String email) {
        String otp = String.valueOf(new Random().nextInt(900000) + 100000);
        VerificationCode vc = VerificationCode.builder()
                .identifier(email)
                .channel(VerificationChannel.EMAIL)
                .code(otp)
                .isUsed(false)
                // TODO: Cập nhật lại Database để dùng SYSTEM_ADMIN_ACTION
                .purpose(VerificationCode.VerificationPurpose.VERIFY_ACCOUNT)
                .expiryTime(LocalDateTime.now().plusMinutes(5))
                .build();
        verificationCodeRepository.save(vc);
        emailService.sendEmail(email, "[System Admin] OTP Verification", "Your OTP: " + otp);
    }

    @Override
    @Transactional
    public void toggleFeatureFlag(String key, boolean isEnabled, String otp, String email) {
        // Verify OTP
        VerificationCode vc = verificationCodeRepository.findValidCode(email, otp, VerificationChannel.EMAIL, LocalDateTime.now())
                .orElseThrow(() -> new AppException(ErrorCode.INVALID_OTP));
        vc.setIsUsed(true);
        verificationCodeRepository.save(vc);

        FeatureFlag flag = featureFlagRepository.findByFeatureKey(key)
                .orElseThrow(() -> new RuntimeException("Feature not found"));

        boolean oldVal = flag.getIsEnabled();
        flag.setIsEnabled(isEnabled);
        featureFlagRepository.save(flag);

        auditLogService.logAction("TOGGLE_FEATURE", "FeatureFlag", flag.getId(), oldVal, isEnabled);
    }

    @Override
    public ResponseObject<?> getSystemRules(String group) {
        if (group != null) {
            return new ResponseObject<>(systemConfigRepository.findByGroupName(group), HttpStatus.OK, "Success");
        }
        return new ResponseObject<>(systemConfigRepository.findAll(), HttpStatus.OK, "Success");
    }

    @Override
    @Transactional
    public ResponseObject<?> updateSystemRule(String key, UpdateSystemRuleRequest request) {
        SystemConfig config = systemConfigRepository.findByKey(key)
                .orElseThrow(() -> new RuntimeException("Config not found"));

        String oldVal = config.getValue();
        config.setValue(request.getRuleValue());
        systemConfigRepository.save(config);

        auditLogService.logAction("UPDATE_RULE", "SystemConfig", config.getId(), oldVal, request.getRuleValue());
        return new ResponseObject<>(config, HttpStatus.OK, "Updated");
    }

    @Override
    public boolean isFeatureEnabled(String key) {
        return featureFlagRepository.findByFeatureKey(key)
                .map(FeatureFlag::getIsEnabled)
                .orElse(false);
    }
}