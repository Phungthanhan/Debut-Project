package org.example.goalinproject.common.notification.email;

import java.time.LocalDateTime;

public interface EmailService {

    void sendEmail(String to, String subject, String body);
    void sendEmailWithAttachment(String to, String subject, String body, String fileName, byte[] fileData);
    void sendInvitationEmail (String toEmail, String token, String roleName);
    void sendNewAdminPassword(String toEmail, String rawPassword);
    void sendClassPendingAlert(String toEmail, String operatorName, String classTitle, String reason);
    void sendClassStatusUpdate(String toEmail, String studentName, String classTitle, String status, String message);
    void sendSubstituteInvite(String toEmail, String instructorName, String classTitle, Double bonusRate, LocalDateTime startTime);
    void sendCoachingRoleNotification(String toEmail, String name, String role, String classTitle);
    void sendCoachingOperatorInvite(String toEmail, String operatorName, String classTitle, Long sessionId);
    void sendWorkshopOperatorInvite(String toEmail, String operatorName, String classTitle, Long classId);
}
