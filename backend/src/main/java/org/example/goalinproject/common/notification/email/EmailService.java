package org.example.goalinproject.common.notification.email;

import java.time.LocalDateTime;
import java.util.Map;

public interface EmailService {

    void sendEmail(String to, String subject, String body);

    // 4. Gửi đồng bộ qua Brevo API - Từ File 2
    boolean sendEmailSync(String to, String subject, String body);
    boolean sendTemplateEmailWithAttachment(String to, Long templateId, Map<String, Object> params, String fileName, byte[] fileData);

    // 5. Gửi Template qua Brevo API - Từ File 2
    boolean sendTemplateEmail(String to, Long templateId, Map<String, Object> params);

    void routeAndSendEmail(String toEmail, String notificationType, Map<String, Object> params);

}
