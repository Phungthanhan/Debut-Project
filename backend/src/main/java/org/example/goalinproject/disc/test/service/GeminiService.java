package org.example.goalinproject.disc.test.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class GeminiService {

    @Value("${google.ai.api-key}")
    private String apiKey;

    @Value("${google.ai.url}")
    private String apiUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    public String callGemini(String prompt) {
        String finalUrl = apiUrl + apiKey;

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("contents", List.of(Map.of("parts", List.of(Map.of("text", prompt)))));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

        int maxRetries = 5;

        for (int i = 1; i <= maxRetries; i++) {
            try {
                log.info("🚀 [AI-CALL] Đang gọi Gemini 2.5 (Lần {}/{})...", i, maxRetries);
                Map<String, Object> response = restTemplate.postForObject(finalUrl, entity, Map.class);

                if (response != null && response.containsKey("candidates")) {
                    List<Map<String, Object>> candidates = (List<Map<String, Object>>) response.get("candidates");
                    Map<String, Object> contentMap = (Map<String, Object>) candidates.get(0).get("content");
                    List<Map<String, Object>> parts = (List<Map<String, Object>>) contentMap.get("parts");

                    log.info("✅ [AI-SUCCESS] Google đã phản hồi thành công!");
                    return cleanJsonString((String) parts.get(0).get("text"));
                }
            } catch (Exception e) {
                // Nếu là lỗi Server (500, 502, 503, 504)
                if (e.getMessage().contains("50")) {
                    int waitTime = i * 3000; // Lần 1 chờ 3s, lần 2 chờ 6s, lần 3 chờ 9s...
                    log.warn("⏳ [AI-RETRY] Server đang bận. Chờ {}ms rồi thử lại lần {}...", waitTime, i + 1);

                    if (i == maxRetries) throw new RuntimeException("Google quá tải. Vui lòng nhấn 'AI Viết lại' sau 1 phút.");

                    try { Thread.sleep(waitTime); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
                } else {
                    log.error("❌ [AI-FATAL] Lỗi không thể hồi phục: {}", e.getMessage());
                    throw new RuntimeException("Lỗi kết nối AI: " + e.getMessage());
                }
            }
        }
        return null;
    }

    private String cleanJsonString(String json) {
        if (json == null) return "";
        if (json.startsWith("```json")) json = json.substring(7);
        if (json.startsWith("```")) json = json.substring(3);
        if (json.endsWith("```")) json = json.substring(0, json.length() - 3);
        return json.trim();
    }
}