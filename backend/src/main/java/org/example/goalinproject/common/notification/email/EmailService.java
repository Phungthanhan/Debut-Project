package org.example.goalinproject.common.notification.email;

public interface EmailService {

    void sendEmail(String to, String subject, String body);

    void sendEmailWithAttachment(String to, String subject, String body, String fileName, byte[] fileData);
}
