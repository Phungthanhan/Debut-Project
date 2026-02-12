package org.example.goalinproject.system_governance.service;

import org.example.goalinproject.common.response.ResponseObject;
import org.example.goalinproject.system_governance.dto.request.UpdateSystemRuleRequest;

public interface SystemSettingService {
    ResponseObject<?> getFeatureFlags(String environment);
    void sendOtpToEmail(String email);
    void toggleFeatureFlag(String key, boolean isEnabled, String otp, String email);

    ResponseObject<?> getSystemRules(String group);
    ResponseObject<?> updateSystemRule(String key, UpdateSystemRuleRequest request);

    // Helper cho module khác
    boolean isFeatureEnabled(String key);
}