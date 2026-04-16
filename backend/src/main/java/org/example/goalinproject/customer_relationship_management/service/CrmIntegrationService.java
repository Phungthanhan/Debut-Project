package org.example.goalinproject.customer_relationship_management.service;

public interface CrmIntegrationService {

    /**
     * Kiểm tra (Ping) API Key của Brevo xem có hợp lệ và hoạt động không
     * @param apiKey Mã bí mật do người dùng nhập trên giao diện
     * @return true nếu kết nối thành công, false nếu thất bại
     */
    boolean testBrevoConnection(String apiKey);
}