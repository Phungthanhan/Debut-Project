package org.example.goalinproject.common.notification.email;

public interface EmailService {

    void sendEmail(String to, String subject, String body);
    void sendInvitationEmail (String toEmail, String token, String roleName);
    void sendNewAdminPassword(String toEmail, String rawPassword);
}
