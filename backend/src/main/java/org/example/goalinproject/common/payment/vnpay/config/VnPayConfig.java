package org.example.goalinproject.common.payment.vnpay.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class VnPayConfig {
    @Value("${vnpay.tmn-code}")
    private String vnp_TmnCode;

    @Value("${vnpay.hash-secret}")
    private String secretKey;

    @Value("${vnpay.url}")
    private String vnp_PayUrl;

    @Value("${vnpay.return-url}")
    private String vnp_ReturnUrl;

    // Ghi đè hoàn toàn Getter để "chà phẳng" mọi khoảng trắng vô hình từ file properties
    public String getVnp_TmnCode() { return vnp_TmnCode != null ? vnp_TmnCode.trim() : ""; }
    public String getSecretKey() { return secretKey != null ? secretKey.trim() : ""; }
    public String getVnp_PayUrl() { return vnp_PayUrl != null ? vnp_PayUrl.trim() : ""; }
    public String getVnp_ReturnUrl() { return vnp_ReturnUrl != null ? vnp_ReturnUrl.trim() : ""; }

    public Map<String, String> getVnPayConfig() {
        Map<String, String> vnpParamsMap = new HashMap<>();
        vnpParamsMap.put("vnp_Version", "2.1.0");
        vnpParamsMap.put("vnp_Command", "pay");
        vnpParamsMap.put("vnp_TmnCode", getVnp_TmnCode());
        vnpParamsMap.put("vnp_CurrCode", "VND");
        vnpParamsMap.put("vnp_Locale", "vn");
        vnpParamsMap.put("vnp_OrderType", "other");
        return vnpParamsMap;
    }
}