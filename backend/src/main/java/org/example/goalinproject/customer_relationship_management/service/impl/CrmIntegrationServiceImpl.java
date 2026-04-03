package org.example.goalinproject.customer_relationship_management.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.customer_relationship_management.service.CrmIntegrationService;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Service
@RequiredArgsConstructor
public class CrmIntegrationServiceImpl implements CrmIntegrationService {

    private final RestTemplate restTemplate;

    @Override
    public boolean testBrevoConnection(String apiKey) {
        if (apiKey == null || apiKey.trim().isEmpty()) {
            return false;
        }

        // Endpoint chuyên dùng để check tài khoản của Brevo API v3
        String url = "https://api.brevo.com/v3/account";

        HttpHeaders headers = new HttpHeaders();
        headers.set("api-key", apiKey.trim());
        headers.set("Accept", "application/json");

        HttpEntity<String> entity = new HttpEntity<>(headers);

        try {
            // Thực hiện gọi GET sang máy chủ Brevo
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);

            // Nếu mã trả về là 200 (OK) -> Kết nối ngon lành
            return response.getStatusCode().is2xxSuccessful();
        } catch (Exception e) {
            log.error("❌ Kết nối Brevo thất bại với Key: {} - Lỗi: {}", apiKey, e.getMessage());
            return false;
        }
    }
}
