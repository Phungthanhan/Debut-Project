package org.example.goalinproject.disc.test.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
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
        // Groq/OpenAI API không nối API key vào URL
        String finalUrl = apiUrl;

        // Đóng gói Request theo chuẩn Groq (giống OpenAI)
        Map<String, Object> requestBody = new HashMap<>();

        // SỬA DÒNG NÀY: Dùng model Llama 3.3 70B mới nhất của Groq
        requestBody.put("model", "llama-3.3-70b-versatile");

        requestBody.put("messages", List.of(
                Map.of("role", "user", "content", prompt)
        ));
        requestBody.put("temperature", 0.1);
        // Groq hỗ trợ ép kiểu trả về JSON chuẩn, bạn có thể thêm dòng này để tránh bị rác:
        requestBody.put("response_format", Map.of("type", "json_object"));

        // Truyền API Key qua Header
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey); // Hàm này tự động sinh "Authorization: Bearer " + apiKey

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

        int maxRetries = 5;

        for (int i = 1; i <= maxRetries; i++) {
            try {
                log.info("🚀 [AI-CALL] Đang gọi Groq AI (Lần {}/{})...", i, maxRetries);
                Map<String, Object> response = restTemplate.postForObject(finalUrl, entity, Map.class);

                // Bóc tách kết quả theo chuẩn Groq/OpenAI
                if (response != null && response.containsKey("choices")) {
                    List<Map<String, Object>> choices = (List<Map<String, Object>>) response.get("choices");
                    Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");

                    log.info("✅ [AI-SUCCESS] Groq đã phản hồi thành công!");
                    return cleanJsonString((String) message.get("content"));
                }
            } catch (Exception e) {
                // Bắt thêm lỗi 429 vì thi thoảng mạng chậm cũng có thể dính
                if (e.getMessage().contains("50") || e.getMessage().contains("429")) {
                    int waitTime = i * 3000;
                    log.warn("⏳ [AI-RETRY] Server đang bận. Chờ {}ms rồi thử lại lần {}...", waitTime, i + 1);

                    if (i == maxRetries) throw new RuntimeException("AI quá tải. Vui lòng nhấn 'AI Viết lại' sau 1 phút.");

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