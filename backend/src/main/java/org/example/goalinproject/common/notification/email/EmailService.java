package org.example.goalinproject.common.notification.email;

import java.time.LocalDateTime;
import java.util.Map;

public interface EmailService {

    void sendEmail(String to, String subject, String body);
    void sendEmailWithAttachment(String to, String subject, String body, String fileName, byte[] fileData);

    // 4. Gửi đồng bộ qua Brevo API - Từ File 2
    boolean sendEmailSync(String to, String subject, String body);
    boolean sendTemplateEmailWithAttachment(String to, Long templateId, Map<String, Object> params, String fileName, byte[] fileData);

    // 5. Gửi Template qua Brevo API - Từ File 2
    boolean sendTemplateEmail(String to, Long templateId, Map<String, Object> params);

    void sendInvitationEmail (String toEmail, String token, String roleName);
    void sendNewAdminPassword(String toEmail, String rawPassword);
    void sendClassPendingAlert(String toEmail, String operatorName, String classTitle, String reason);
    void sendClassStatusUpdate(String toEmail, String studentName, String classTitle, String status, String message);
    void sendSubstituteInvite(String toEmail, String instructorName, String classTitle, LocalDateTime startTime);
    void sendWaitlistInvitation(String toEmail, String studentName, String classTitle, LocalDateTime expireTime, Long classId);
    // Thêm vào EmailService.java
    void sendCriticalAlert(String message);
    void sendCoachingOperatorInvite(String toEmail, String operatorName, String classTitle, Long sessionId);
    void sendCoachingRoleNotification(String toEmail, String name, String role, String classTitle);
    void sendWorkshopOperatorInvite(String toEmail, String operatorName, String classTitle, Long classId);
    void sendReferralCodeEmail(String toEmail, String studentName, String referralCode);
    void routeAndSendEmail(String toEmail, String notificationType, Map<String, Object> params);
    void sendCertificateEmail(String toEmail, String studentName, String courseName, String pdfUrl);

}
