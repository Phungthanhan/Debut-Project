package org.example.goalinproject.common.notification.email.impl;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.common.notification.email.CrmTemplateService;
import org.example.goalinproject.common.notification.email.CrmTemplateService;
import org.example.goalinproject.entity.CrmTemplate;
import org.example.goalinproject.repository.CrmTemplateRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class CrmTemplateServiceImpl implements CrmTemplateService {

    private final CrmTemplateRepository crmTemplateRepository;
    private final RestTemplate restTemplate;

    // Lấy API Key từ cấu hình properties
    @Value("${brevo.api.key}")
    private String brevoApiKey;

    @Override
    public List<CrmTemplate> getAllTemplatesFromDb() {
        return crmTemplateRepository.findAll();
    }

    @Override
    @Transactional
    public List<CrmTemplate> syncTemplatesFromBrevo() {
        String brevoUrl = "https://api.brevo.com/v3/smtp/templates?limit=100&offset=0";

        HttpHeaders headers = new HttpHeaders();
        headers.set("api-key", brevoApiKey);
        headers.set("accept", "application/json");

        HttpEntity<String> entity = new HttpEntity<>(headers);

        try {
            // Gọi API GET lấy danh sách từ Brevo
            ResponseEntity<JsonNode> response = restTemplate.exchange(
                    brevoUrl, HttpMethod.GET, entity, JsonNode.class);

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JsonNode templatesNode = response.getBody().get("templates");
                List<CrmTemplate> updatedTemplates = new ArrayList<>();

                if (templatesNode != null && templatesNode.isArray()) {
                    for (JsonNode node : templatesNode) {
                        Long brevoId = node.get("id").asLong();
                        String name = node.has("name") ? node.get("name").asText() : "Mẫu không tên";
                        String subject = node.has("subject") ? node.get("subject").asText() : "";
                        boolean isActive = node.has("isActive") ? node.get("isActive").asBoolean() : true;

                        Optional<CrmTemplate> existingTemplate = crmTemplateRepository.findByBrevoTemplateId(brevoId);

                        CrmTemplate template;
                        if (existingTemplate.isPresent()) {
                            // Cập nhật bản ghi cũ
                            template = existingTemplate.get();
                            template.setName(name);
                            template.setSubject(subject);
                            template.setIsActive(isActive);
                            template.setLastSyncedAt(LocalDateTime.now());
                        } else {
                            // Thêm mới bản ghi
                            template = CrmTemplate.builder()
                                    .brevoTemplateId(brevoId)
                                    .name(name)
                                    .subject(subject)
                                    .type("EMAIL")
                                    .isActive(isActive)
                                    .lastSyncedAt(LocalDateTime.now())
                                    .build();
                        }
                        updatedTemplates.add(template);
                    }

                    // Lưu hàng loạt vào DB giúp tối ưu hiệu suất
                    crmTemplateRepository.saveAll(updatedTemplates);
                    log.info("Đã đồng bộ thành công {} mẫu từ Brevo.", updatedTemplates.size());
                    return updatedTemplates;
                }
            }
        } catch (Exception e) {
            log.error("Lỗi khi đồng bộ template từ Brevo: ", e);
            throw new RuntimeException("Không thể đồng bộ từ Brevo. Vui lòng kiểm tra lại API Key hoặc kết nối mạng.");
        }
        return new ArrayList<>();
    }
}