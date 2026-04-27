package org.example.goalinproject.customer_relationship_management.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.customer_relationship_management.service.CrmTrackingService;
import org.example.goalinproject.entity.CrmMarketingInteraction;
import org.example.goalinproject.repository.CrmMarketingInteractionRepository;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class CrmTrackingServiceImpl implements CrmTrackingService {

    private final CrmMarketingInteractionRepository interactionRepository;

    // Dãy Byte kinh điển tạo ra một bức ảnh GIF kích thước 1x1 pixel trong suốt (chỉ nặng 43 bytes)
    private static final byte[] TRANSPARENT_GIF = {
            (byte) 0x47, (byte) 0x49, (byte) 0x46, (byte) 0x38, (byte) 0x39, (byte) 0x61,
            0x01, 0x00, 0x01, 0x00, (byte) 0x80, 0x00, 0x00, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF,
            0x00, 0x00, 0x00, 0x21, (byte) 0xF9, 0x04, 0x01, 0x00, 0x00, 0x00, 0x00, 0x2C,
            0x00, 0x00, 0x00, 0x00, 0x01, 0x00, 0x01, 0x00, 0x00, 0x02, 0x02, 0x44, 0x01, 0x00, 0x3B
    };

    @Override
    @Transactional
    public byte[] recordEmailOpen(Long interactionId, String userAgent, String ipAddress) {
        interactionRepository.findById(interactionId).ifPresent(interaction -> {
            // Chỉ cập nhật nếu trước đó chưa mở, hoặc bạn muốn lưu lồng (lần mở cuối)
            if (!"EMAIL_CLICKED".equals(interaction.getInteractionType())) {
                interaction.setInteractionType("EMAIL_OPENED");

                // Lưu lại thông tin thiết bị vào JSON
                String trackingData = String.format("{\"ip\": \"%s\", \"userAgent\": \"%s\"}", ipAddress, userAgent);
                interaction.setTrackingData(trackingData);

                interactionRepository.save(interaction);
            }
        });

        return TRANSPARENT_GIF;
    }

    @Override
    @Transactional
    public void recordEmailClick(Long interactionId, String targetUrl, String userAgent, String ipAddress) {
        interactionRepository.findById(interactionId).ifPresent(interaction -> {
            interaction.setInteractionType("EMAIL_CLICKED");

            // Lưu URL đích và thiết bị
            String trackingData = String.format("{\"url\": \"%s\", \"ip\": \"%s\", \"userAgent\": \"%s\"}",
                    targetUrl, ipAddress, userAgent);
            interaction.setTrackingData(trackingData);

            interactionRepository.save(interaction);
        });
    }

    @Override
    @Async
    @Transactional
    public void processZaloWebhook(Map<String, Object> payload) {
        // Tùy cấu trúc payload của Zalo (Tham khảo docs Zalo ZNS)
        // Ví dụ: Zalo trả về event_name = "delivery", status = "failed", message_id = "xxx"
        // Bạn sẽ bóc tách và update CrmMarketingInteraction tương ứng.
        try {
            String eventName = (String) payload.get("event_name");
            if ("zns_msg_status".equals(eventName)) {
                // ... Viết logic map trạng thái Zalo thành trạng thái hệ thống của bạn (ZALO_SENT, ZALO_FAILED)
            }
        } catch (Exception e) {
            log.error("Lỗi xử lý Zalo Webhook: ", e);
        }
    }

    @Override
    @Async
    @Transactional
    public void processEmailWebhook(Map<String, Object> payload) {
        // Tùy cấu trúc của Brevo/Sendgrid
        // Họ thường gọi vào đây với event = "bounce" hoặc "spam" hoặc "delivered"
        try {
            String event = (String) payload.get("event");
            String email = (String) payload.get("email");

            // Nếu dùng Brevo, họ thường cho phép bạn đính kèm custom_args (như interactionId) lúc gửi mail.
            // Khi họ webhook lại, họ sẽ ném lại cái custom_args đó cho bạn để bạn biết mail nào bị lỗi.

            if ("bounce".equals(event) || "spam".equals(event)) {
                log.warn("Email {} bị {}. Cần block gửi mail tiếp theo!", email, event);
                // TODO: Update interaction thành BOUNCED/SPAM
                // TODO: Đánh dấu Lead này là (is_email_valid = false) để Node Gửi Email sau tự động bỏ qua
            }
        } catch (Exception e) {
            log.error("Lỗi xử lý Email Webhook: ", e);
        }
    }
}