package org.example.goalinproject.email.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailService {
    private final JavaMailSender mailSender;

    @Value("${app.frontend.url}")
    private String frontendUrl;

    public void sendInvitationEmail(String toEmail, String token, String roleName) {
        String subject = "Lời mời tham gia hệ thống GoalIn";
        String link = frontendUrl + "/invite/accept?token=" + token;

        String htmlContent = String.format("""
            <div style="font-family: Arial, sans-serif; padding: 20px;">
                <h2>Xin chào,</h2>
                <p>Bạn đã được mời tham gia hệ thống <strong>GoalIn</strong> với vai trò: <strong>%s</strong>.</p>
                <p>Vui lòng nhấn vào nút bên dưới để chấp nhận lời mời và tạo tài khoản:</p>
                <a href="%s" style="background-color: #4CAF50; color: white; padding: 10px 20px; text-decoration: none; border-radius: 5px;">Chấp nhận lời mời</a>
                <p>Hoặc truy cập link: <a href="%s">%s</a></p>
                <p>Link này sẽ hết hạn sau 7 ngày.</p>
            </div>
            """, roleName, link, link, link);

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(toEmail);
            helper.setSubject(subject);
            helper.setText(htmlContent, true); // true = gửi HTML

            mailSender.send(message);
            System.out.println("Đã gửi mail tới: " + toEmail);
        } catch (MessagingException e) {
            System.err.println("Lỗi gửi mail: " + e.getMessage());
        }
    }
}
