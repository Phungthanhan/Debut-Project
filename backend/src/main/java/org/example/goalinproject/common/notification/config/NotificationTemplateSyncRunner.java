package org.example.goalinproject.common.notification.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.common.notification.enums.NotificationType;
import org.example.goalinproject.entity.NotificationTemplateConfig;
import org.example.goalinproject.repository.NotificationTemplateConfigRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@Profile("!test")
@RequiredArgsConstructor
@Slf4j
public class NotificationTemplateSyncRunner implements ApplicationRunner {

    private final NotificationTemplateConfigRepository repo;

    @Override
    public void run(ApplicationArguments args) {
        log.info("🔄 [SYSTEM BOOT] Khởi động Bot Auto-Discovery Payload...");
        int addedCount = 0;
        int updatedCount = 0;

        for (NotificationType type : NotificationType.values()) {
            Optional<NotificationTemplateConfig> existingOpt = repo.findByTypeCode(type.name());

            // 🌟 MA THUẬT REFLECTION: Tự động soi biến từ Class
            String generatedShortcodes = "";
            if (type.getPayloadClass() != null) {
                generatedShortcodes = Arrays.stream(type.getPayloadClass().getDeclaredFields())
                        .map(field -> "[" + field.getName() + "]") // Tự động đóng ngoặc vuông cho UI
                        .collect(Collectors.joining(", "));
            }

            if (existingOpt.isEmpty()) {
                NotificationTemplateConfig config = new NotificationTemplateConfig();
                config.setTypeCode(type.name());
                config.setTypeName(type.getDescription());
                config.setGroupName(type.getModuleName());
                config.setModuleName(type.getModuleName());
                config.setBrevoTemplateId(type.getFallbackTemplateId());
                config.setIsCustom(false);

                // 🔥 Nạp chuỗi đã quét tự động vào DB
                config.setAllowedShortcodes(generatedShortcodes);

                config.setCreatedAt(LocalDateTime.now());
                config.setUpdatedAt(LocalDateTime.now());

                repo.save(config);
                addedCount++;
            } else {
                NotificationTemplateConfig existing = existingOpt.get();
                boolean needUpdate = false;

                if (!type.getDescription().equals(existing.getTypeName())) {
                    existing.setTypeName(type.getDescription());
                    needUpdate = true;
                }
                if (!type.getModuleName().equals(existing.getModuleName())) {
                    existing.setModuleName(type.getModuleName());
                    existing.setGroupName(type.getModuleName());
                    needUpdate = true;
                }

                // 🔥 Nếu Dev thêm 1 biến mới vào Payload Record, Bot tự động Update lên UI!
                if (!generatedShortcodes.equals(existing.getAllowedShortcodes())) {
                    existing.setAllowedShortcodes(generatedShortcodes);
                    needUpdate = true;
                }

                if (needUpdate) {
                    existing.setUpdatedAt(LocalDateTime.now());
                    repo.save(existing);
                    updatedCount++;
                }
            }
        }
        log.info("✅ [SYNC SUCCESS] Auto-Discovery hoàn tất! Added: {}, Updated: {}.", addedCount, updatedCount);
    }
}