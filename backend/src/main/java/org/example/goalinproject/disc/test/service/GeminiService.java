package org.example.goalinproject.disc.test.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.disc.test.dto.gemini.GeminiRequest;
import org.example.goalinproject.disc.test.dto.gemini.GeminiResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;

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
        try {
            String finalUrl = apiUrl + apiKey;

            // 1. Cấu hình Request
            GeminiRequest request = new GeminiRequest();
            GeminiRequest.Part part = new GeminiRequest.Part(prompt);
            GeminiRequest.Content content = new GeminiRequest.Content(Collections.singletonList(part));
            request.setContents(Collections.singletonList(content));

            // Quan trọng: Yêu cầu trả về JSON
            request.setGenerationConfig(new GeminiRequest.GenerationConfig("application/json"));

            // 2. Gọi API
            GeminiResponse response = restTemplate.postForObject(finalUrl, request, GeminiResponse.class);

            // 3. Lấy kết quả
            if (response != null && response.getCandidates() != null && !response.getCandidates().isEmpty()) {
                String rawText = response.getCandidates().get(0).getContent().getParts().get(0).getText();
                return cleanJsonString(rawText);
            }
            throw new RuntimeException("Gemini trả về rỗng");

        } catch (Exception e) {
            log.error("Lỗi gọi Gemini AI: ", e);
            throw new RuntimeException("Lỗi kết nối AI: " + e.getMessage());
        }
    }

    // Xóa markdown ```json ... ``` nếu có
    private String cleanJsonString(String json) {
        if (json.startsWith("```json")) json = json.substring(7);
        if (json.startsWith("```")) json = json.substring(3);
        if (json.endsWith("```")) json = json.substring(0, json.length() - 3);
        return json.trim();
    }
}
