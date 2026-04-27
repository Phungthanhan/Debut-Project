package org.example.goalinproject.customer_relationship_management.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Component // 🌟 Đây chính là Cổng kết nối (Connector)
@RequiredArgsConstructor
public class BrevoApiClient {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    @Value("${brevo.sender.email:no-reply@goalin.com}")
    private String senderEmail;

    @Value("${brevo.sender.name:Goalin CRM}")
    private String senderName;
    private final String BREVO_BASE_URL = "https://api.brevo.com/v3";

    /**
     * Hàm này chỉ làm đúng 1 việc: Ra ngoài Internet, lấy data mang về.
     * Trả về nguyên cục JsonNode, không dính dáng gì đến Database hay Entity.
     */
    public JsonNode fetchTemplates(String apiKey) {
        String url = BREVO_BASE_URL + "/smtp/templates?limit=50&offset=0";

        HttpHeaders headers = new HttpHeaders();
        headers.set("api-key", apiKey);
        headers.set("Accept", "application/json");

        try {
            ResponseEntity<String> response = restTemplate.exchange(
                    url, HttpMethod.GET, new HttpEntity<>(headers), String.class
            );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return objectMapper.readTree(response.getBody()).path("templates");
            }
        } catch (Exception e) {
            log.error("Lỗi khi kết nối đến Brevo API: {}", e.getMessage());
            throw new RuntimeException("Lỗi cổng kết nối Brevo");
        }
        return null;
    }

    // 🌟 1. THÊM THAM SỐ campaignId VÀO ĐÂY
    public boolean sendTransactionalEmail(String apiKey, String toEmail, Long campaignId, Long templateId, Map<String, Object> params) {
        String url = BREVO_BASE_URL + "/smtp/email";

        HttpHeaders headers = new HttpHeaders();
        headers.set("api-key", apiKey);
        headers.set("Content-Type", "application/json");
        headers.set("Accept", "application/json");

        Map<String, Object> payload = new HashMap<>();

        // 1. SENDER (Người gửi của hệ thống)
        Map<String, String> sender = new HashMap<>();
        sender.put("name", senderName);
        sender.put("email", senderEmail);
        payload.put("sender", sender);

        // 2. TO (Khách hàng nhận)
        Map<String, String> to = new HashMap<>();
        to.put("email", toEmail);
        payload.put("to", List.of(to));

        // 3. TEMPLATE & PARAMS
        payload.put("templateId", templateId);
        if (params != null && !params.isEmpty()) {
            payload.put("params", params);
        }

        // 🌟 [NINJA FIX] MÓC CAMPAIGN_ID TỪ TRONG PARAMS RA ĐỂ TẠO TAGS
        Long finalCampaignId = campaignId; // Lấy từ tham số truyền vào hàm (nếu có)

        // Nếu tham số rớt mất, tự động lôi từ trong params ra
        if (finalCampaignId == null && params != null && params.containsKey("campaignId") && params.get("campaignId") != null) {
            finalCampaignId = Long.valueOf(params.get("campaignId").toString());
        }

        // Gắn Tags cho Brevo
        if (finalCampaignId != null && templateId != null) {
            payload.put("tags", List.of("campaign_" + finalCampaignId, "template_" + templateId));
        }

        try {
            // [DEBUG 1] IN RA TOÀN BỘ DATA TRƯỚC KHI BẮN SANG BREVO
            log.info("🚀 [BREVO DEBUG] Chuẩn bị gửi request sang Brevo URL: {}", url);
            log.info("🚀 [BREVO DEBUG] Payload JSON: {}", objectMapper.writeValueAsString(payload));

            ResponseEntity<String> response = restTemplate.exchange(
                    url, HttpMethod.POST, new HttpEntity<>(payload, headers), String.class
            );

            // [DEBUG 2] IN RA KẾT QUẢ BREVO TRẢ VỀ CÓ THÀNH CÔNG KHÔNG
            log.info("✅ [BREVO DEBUG] Response Status Code: {}", response.getStatusCode());
            log.info("✅ [BREVO DEBUG] Response Body: {}", response.getBody());

            return response.getStatusCode().is2xxSuccessful();
        } catch (Exception e) {
            // [DEBUG 3] TÓM GỌN TOÀN BỘ LỖI NẾU BỊ TỪ CHỐI
            log.error("❌ [BREVO DEBUG] Bị Exception khi gọi API: {}", e.getMessage());
            if (e instanceof org.springframework.web.client.HttpClientErrorException) {
                String errorBody = ((org.springframework.web.client.HttpClientErrorException) e).getResponseBodyAsString();
                log.error("❌ [BREVO DEBUG] Chi tiết lỗi từ Brevo (ĐỌC KỸ CÁI NÀY): {}", errorBody);
            }
            return false;
        }
    }
}
