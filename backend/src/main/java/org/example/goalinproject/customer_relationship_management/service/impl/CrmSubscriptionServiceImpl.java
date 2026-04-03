package org.example.goalinproject.customer_relationship_management.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.customer_relationship_management.service.CrmSubscriptionService;
import org.example.goalinproject.entity.CrmLead;
import org.example.goalinproject.repository.CrmLeadRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.DigestUtils;

@Slf4j
@Service
@RequiredArgsConstructor
public class CrmSubscriptionServiceImpl implements CrmSubscriptionService {

    private final CrmLeadRepository leadRepository;

    // Lấy chuỗi bí mật từ application.properties (VD: app.crm.unsubscribe-secret=GoaL!n_S3cr3t)
    @Value("${app.crm.unsubscribe-secret:M4k3_1t_S3cr3t_2026}")
    private String secretKey;

    /**
     * 1. HÀM TẠO TOKEN: Dùng để chèn vào cuối Email trước khi gửi
     */
    @Override
    public String generateUnsubscribeToken(Long leadId) {
        String rawData = leadId + "|" + secretKey;
        return DigestUtils.md5DigestAsHex(rawData.getBytes());
    }

    /**
     * 2. PUBLIC API: Xử lý khi khách hàng click link từ Email
     */
    @Override
    @Transactional
    public boolean unsubscribePublic(Long leadId, String token) {
        // Kiểm tra Token có hợp lệ không (Chống hacker sửa ID trên URL)
        String expectedToken = generateUnsubscribeToken(leadId);
        if (!expectedToken.equals(token)) {
            log.warn("🚨 Cảnh báo bảo mật: Sai token Unsubscribe cho Lead {}", leadId);
            return false;
        }

        // Tìm Lead và Cập nhật cờ
        CrmLead lead = leadRepository.findById(leadId).orElse(null);
        if (lead != null && (lead.getIsSubscribedEmail() == null || lead.getIsSubscribedEmail())) {
            lead.setIsSubscribedEmail(false);
            leadRepository.save(lead);
            log.info("✅ Lead ID {} đã Unsubscribe thành công qua Public Link.", leadId);
        }
        return true;
    }

    /**
     * 3. INTERNAL API: Sale tự tay Bật/Tắt quyền nhận Email của khách
     */
    @Override
    @Transactional
    public void toggleSubscriptionInternal(Long leadId, boolean isSubscribed) {
        CrmLead lead = leadRepository.findById(leadId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy khách hàng"));

        lead.setIsSubscribedEmail(isSubscribed);
        leadRepository.save(lead);
        log.info("Sale đã chuyển trạng thái nhận Email của Lead {} thành: {}", leadId, isSubscribed);
    }
}
