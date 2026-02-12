package org.example.goalinproject.system_governance.service;

public interface SystemConfigService {
    // Hàm này cho phép các module khác (như Promotion) check xem tính năng có bật không
    boolean isFeatureEnabled(String featureKey);
}