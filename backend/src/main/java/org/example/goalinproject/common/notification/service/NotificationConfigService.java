package org.example.goalinproject.common.notification.service;

import org.example.goalinproject.common.notification.dto.response.NotificationConfigResponse;

public interface NotificationConfigService {
    NotificationConfigResponse updateConfig(String key, String value);
    NotificationConfigResponse getConfig(String key);
}

