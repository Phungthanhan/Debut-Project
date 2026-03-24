package org.example.goalinproject.crm.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.crm.dto.request.CreateTemplateRequestDto;
import org.example.goalinproject.crm.service.CrmTemplateService;
import org.example.goalinproject.entity.CrmTemplate;
import org.example.goalinproject.repository.CrmTemplateRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class CrmTemplateServiceImpl implements CrmTemplateService {

    private final CrmTemplateRepository templateRepository;

    // Lấy API Key từ application.yml
    @Value("${brevo.api.key}")
    private String brevoApiKey;

    @Override
    @Transactional
    // Đặt lịch chạy ngầm tự động mỗi 1 giờ (3600000 milliseconds)
    @Scheduled(fixedRate = 3600000)
    public void syncTemplatesFromBrevo() {
        log.info("Bắt đầu đồng bộ danh sách Template từ Brevo...");
        RestTemplate restTemplate = new RestTemplate();

        try {
            // API của Brevo để lấy danh sách Template đang Active
            String url = "https://api.brevo.com/v3/smtp/templates?limit=100&offset=0&templateStatus=true";

            HttpHeaders headers = new HttpHeaders();
            headers.set("api-key", brevoApiKey);
            headers.set("accept", "application/json");

            HttpEntity<String> entity = new HttpEntity<>(headers);

            ResponseEntity<JsonNode> response = restTemplate.exchange(url, HttpMethod.GET, entity, JsonNode.class);

            if (response.getBody() != null && response.getBody().has("templates")) {
                JsonNode templatesNode = response.getBody().get("templates");

                for (JsonNode tNode : templatesNode) {
                    Long brevoId = tNode.get("id").asLong();
                    String name = tNode.has("name") ? tNode.get("name").asText() : "Mẫu chưa đặt tên";
                    String subject = tNode.has("subject") ? tNode.get("subject").asText() : "";
                    boolean isActive = tNode.has("isActive") ? tNode.get("isActive").asBoolean() : true;

                    // Kiểm tra xem template này đã lưu trong DB chưa
                    CrmTemplate existingTemplate = templateRepository.findByBrevoTemplateId(brevoId).orElse(null);

                    if (existingTemplate != null) {
                        // Nếu có rồi thì cập nhật thông tin mới nhất
                        existingTemplate.setName(name);
                        existingTemplate.setSubject(subject);
                        existingTemplate.setIsActive(isActive);
                        existingTemplate.setLastSyncedAt(LocalDateTime.now());
                        templateRepository.save(existingTemplate);
                    } else {
                        // Nếu chưa có thì tạo mới
                        CrmTemplate newTemplate = CrmTemplate.builder()
                                .brevoTemplateId(brevoId)
                                .name(name)
                                .subject(subject)
                                .type("EMAIL") // Mặc định là Email vì lấy từ SMTP Brevo
                                .isActive(isActive)
                                .lastSyncedAt(LocalDateTime.now())
                                .build();
                        templateRepository.save(newTemplate);
                    }
                }
                log.info("Đồng bộ Template từ Brevo HOÀN TẤT!");
            }
        } catch (Exception e) {
            log.error("Lỗi khi đồng bộ Template từ Brevo", e);
            throw new RuntimeException("Đồng bộ thất bại: " + e.getMessage());
        }
    }

    @Override
    public Map<String, Long> createTemplate(CreateTemplateRequestDto request) {
        return Map.of();
    }

    @Override
    public List<CrmTemplate> getAllTemplates() {
        return templateRepository.findAll();
    }
}