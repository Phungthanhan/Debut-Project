package org.example.goalinproject.common.notification.service.impl;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.notification.dto.response.NotificationConfigResponse;
import org.example.goalinproject.common.notification.service.NotificationConfigService;
import org.example.goalinproject.entity.NotificationConfig;
import org.example.goalinproject.repository.NotificationConfigRepository;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class NotificationConfigServiceImpl implements NotificationConfigService {
    private final NotificationConfigRepository repository;

    @Override
    @Transactional
    public NotificationConfigResponse updateConfig(String key, String value) {
        // Tìm bản ghi cũ hoặc tạo mới nếu chưa có
        NotificationConfig config = repository.findByConfigKey(key)
                .orElse(NotificationConfig.builder().configKey(key).build());

        config.setConfigValue(value);
        config.setNote("Thời gian quét lịch học (phút)"); // Có thể tùy biến thêm

        NotificationConfig saved = repository.save(config);

        return NotificationConfigResponse.builder()
                .key(saved.getConfigKey())
                .value(saved.getConfigValue())
                .note(saved.getNote())
                .updatedAt(saved.getUpdatedAt())
                .build();
    }

    @Override
    public NotificationConfigResponse getConfig(String key) {
        return repository.findByConfigKey(key)
                .map(c -> NotificationConfigResponse.builder()
                        .key(c.getConfigKey())
                        .value(c.getConfigValue())
                        .updatedAt(c.getUpdatedAt()).build())
                .orElse(null);
    }
}
