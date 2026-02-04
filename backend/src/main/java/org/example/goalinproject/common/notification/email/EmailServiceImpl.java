package org.example.goalinproject.common.notification.email;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender javaMailSender;

    @Override
    @Async
    public void sendEmail(String to, String subject, String body) {
        try {
            MimeMessage message = javaMailSender.createMimeMessage();
            MimeMessageHelper helper =
                    new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(body, true);

            javaMailSender.send(message);
            log.info("Email sent successfully to {}", to);

        } catch (MessagingException e) {
            log.error("Failed to send email to {}", to, e);
            // Không throw để không phá business flow
        }
    }

    @Override
    @Async
    public void sendEmailWithAttachment(String to, String subject, String body, String fileName, byte[] fileData) {
        try {
            // isMultipart = true để hỗ trợ đính kèm
            MimeMessage message = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(body, true);

            // Thêm file đính kèm từ mảng byte
            helper.addAttachment(fileName, new ByteArrayResource(fileData));

            javaMailSender.send(message);
            log.info("Email with attachment sent successfully to {}", to);

        } catch (MessagingException e) {
            log.error("Failed to send email with attachment to {}", to, e);
        }
    }
}
