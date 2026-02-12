package org.example.goalinproject.common.notification.email;

public interface EmailService {

    void sendEmail(String to, String subject, String body);
<<<<<<< HEAD

    void sendEmailWithAttachment(String to, String subject, String body, String fileName, byte[] fileData);
=======
    void sendInvitationEmail (String toEmail, String token, String roleName);
    void sendNewAdminPassword(String toEmail, String rawPassword);
>>>>>>> origin/feature/enrollment
}
