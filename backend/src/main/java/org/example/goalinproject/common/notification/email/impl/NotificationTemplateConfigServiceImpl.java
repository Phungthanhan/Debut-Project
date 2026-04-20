package org.example.goalinproject.common.notification.email.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.common.notification.email.NotificationTemplateConfigService;
import org.example.goalinproject.entity.NotificationTemplateConfig;
import org.example.goalinproject.repository.NotificationTemplateConfigRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationTemplateConfigServiceImpl implements NotificationTemplateConfigService {

    private final NotificationTemplateConfigRepository repository;
    private final RestTemplate restTemplate;

    @Value("${brevo.api.key}")
    private String apiKey;

    @Value("${brevo.api.template-url:https://api.brevo.com/v3/smtp/templates}")
    private String brevoTemplateUrl;

    @Value("${brevo.sender.email}")
    private String senderEmail;

    @Value("${brevo.sender.name}")
    private String senderName;

    @Override
    public List<NotificationTemplateConfig> getAllConfigs() {
        return repository.findAll();
    }

    @Override
    @Transactional
    public NotificationTemplateConfig updateBrevoTemplateId(Long id, Long newBrevoTemplateId) {
        NotificationTemplateConfig config = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy cấu hình Template"));

        config.setBrevoTemplateId(newBrevoTemplateId);
        return repository.save(config);
    }

    // ============================================================================
    // 🔥 TÍCH HỢP BREVO API: LẤY DANH SÁCH TEMPLATE VÀ TẠO MỚI TỰ ĐỘNG
    // ============================================================================

    @Override
    public List<Map<String, Object>> getBrevoTemplatesFromApi() {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("api-key", apiKey);
            // Lấy tối đa 100 template đang active
            HttpEntity<String> entity = new HttpEntity<>(headers);
            ResponseEntity<Map> response = restTemplate.exchange(
                    brevoTemplateUrl + "?limit=100&templateStatus=true",
                    HttpMethod.GET,
                    entity,
                    Map.class
            );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                // Trả về danh sách template từ key "templates" của Brevo
                return (List<Map<String, Object>>) response.getBody().get("templates");
            }
        } catch (Exception e) {
            log.error("❌ Lỗi khi lấy danh sách template từ Brevo: {}", e.getMessage());
        }
        return new ArrayList<>(); // Lỗi thì trả về rỗng để không sập Frontend
    }

    @Override
    @Transactional
    public NotificationTemplateConfig createTemplateOnBrevo(Long configId) {
        NotificationTemplateConfig config = repository.findById(configId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy cấu hình hệ thống"));

        try {
            // 1. Dựng nội dung HTML cơ bản chứa sẵn các Shortcode (Bơm biến tự động)
            String rawShortcodes = config.getAllowedShortcodes() != null ? config.getAllowedShortcodes() : "";
            // Đổi [TEN] thành {{ params.TEN }} để Brevo hiểu
            String brevoReadyShortcodes = rawShortcodes.replaceAll("\\[([A-Z_]+)\\]", "{{ params.$1 }}");

            String initHtmlContent = String.format(
                    "<html><body><h2>%s</h2><p>Vui lòng thiết kế nội dung tại đây.</p><p>Các biến có sẵn: <br/> %s</p></body></html>",
                    config.getTypeName(), brevoReadyShortcodes
            );

            // 2. Tạo Body request bắn lên Brevo
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("templateName", "[Goalin] " + config.getTypeName());
            requestBody.put("htmlContent", initHtmlContent);
            requestBody.put("subject", "Thông báo từ Goalin: " + config.getTypeName());
            requestBody.put("sender", Map.of("name", senderName, "email", senderEmail));
            requestBody.put("isActive", true);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("api-key", apiKey);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            // 3. Ra lệnh Brevo tạo Template
            ResponseEntity<Map> response = restTemplate.postForEntity(brevoTemplateUrl, entity, Map.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                // Lấy ID do Brevo vừa sinh ra (Brevo trả về id dưới dạng Integer/Number)
                Number newBrevoId = (Number) response.getBody().get("id");

                // 4. Lưu ID mới tạo thẳng vào Database của Goalin
                config.setBrevoTemplateId(newBrevoId.longValue());
                return repository.save(config);
            } else {
                throw new RuntimeException("Brevo từ chối tạo Template");
            }
        } catch (Exception e) {
            log.error("❌ Lỗi khi yêu cầu Brevo tạo Template mới: {}", e.getMessage());
            throw new RuntimeException("Không thể kết nối đến máy chủ Brevo để tạo Template.");
        }
    }

    @Override
    @Transactional
    public NotificationTemplateConfig createEmptyTemplateOnBrevo(Long configId) {
        NotificationTemplateConfig config = repository.findById(configId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy cấu hình hệ thống"));

        try {
            // 1. Lấy danh sách hiện tại để đánh số phiên bản (Version)
            List<Map<String, Object>> existingTemplates = getBrevoTemplatesFromApi();
            String searchPrefix = "[" + config.getTypeCode() + "]";
            long version = existingTemplates.stream()
                    .filter(t -> t.get("name") != null && t.get("name").toString().contains(searchPrefix))
                    .count() + 1;

            // 2. Đặt tên chuẩn: [MÃ_LOẠI] Tên Chức Năng - Bản {n}
            String newTemplateName = String.format("[%s] %s - Bản %d",
                    config.getTypeCode(), config.getTypeName(), version);

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("templateName", newTemplateName);
            requestBody.put("htmlContent", "<html><body></body></html>");
            requestBody.put("subject", config.getTypeName() + " (Mẫu số " + version + ")");
            requestBody.put("sender", Map.of("name", senderName, "email", senderEmail));
            requestBody.put("isActive", true);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("api-key", apiKey);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
            ResponseEntity<Map> response = restTemplate.postForEntity(brevoTemplateUrl, entity, Map.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                Number newBrevoId = (Number) response.getBody().get("id");
                config.setBrevoTemplateId(newBrevoId.longValue());
                return repository.save(config);
            }
            throw new RuntimeException("Lỗi phản hồi từ Brevo");
        } catch (Exception e) {
            log.error("❌ Lỗi tạo phôi rỗng: {}", e.getMessage());
            throw new RuntimeException("Không thể tạo phôi Template rỗng tự động.");
        }
    }

    // Triển khai trong NotificationTemplateConfigServiceImpl.java
    @Override
    @Transactional
    public NotificationTemplateConfig createCustomTemplate(String typeName, String moduleName) {
        // Tự động sinh typeCode duy nhất cho chiến dịch tự do
        String customTypeCode = "CUSTOM_" + System.currentTimeMillis();

        NotificationTemplateConfig customConfig = NotificationTemplateConfig.builder()
                .typeCode(customTypeCode)
                .typeName(typeName)
                .groupName("CHIẾN DỊCH TỰ DO") // Gán group cố định cho các template này
                .moduleName(moduleName.toUpperCase())
                .brevoTemplateId(0L) // Ban đầu chưa có ID Brevo
                .isCustom(true)      // Đánh dấu là custom
                .allowedShortcodes("[TEN_NGUOI_NHAN], [NOI_DUNG]") // Shortcode mặc định
                .build();

        return repository.save(customConfig);
    }

    @Override
    @Transactional
    public void deleteCustomTemplate(Long id) {
        NotificationTemplateConfig config = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Template"));

        // Kiểm tra an toàn: Chỉ cho phép xóa nếu là is_custom = true
        if (!Boolean.TRUE.equals(config.getIsCustom())) {
            throw new RuntimeException("Không thể xóa Template lõi của hệ thống!");
        }

        repository.delete(config);
    }
}