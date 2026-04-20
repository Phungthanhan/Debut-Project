package org.example.goalinproject.common.notification.email;

import org.example.goalinproject.entity.NotificationTemplateConfig;
import java.util.List;
import java.util.Map;

public interface NotificationTemplateConfigService {
    List<NotificationTemplateConfig> getAllConfigs();
    NotificationTemplateConfig updateBrevoTemplateId(Long id, Long newBrevoTemplateId);

    // 🔥 THÊM 2 HÀM MỚI TÍCH HỢP BREVO
    List<Map<String, Object>> getBrevoTemplatesFromApi();

    NotificationTemplateConfig createTemplateOnBrevo(Long configId);
    // Thêm hàm này vào interface
    NotificationTemplateConfig createEmptyTemplateOnBrevo(Long configId);

    NotificationTemplateConfig createCustomTemplate(String typeName, String moduleName);
    void deleteCustomTemplate(Long id);
}