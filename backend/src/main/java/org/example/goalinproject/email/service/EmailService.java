package org.example.goalinproject.email.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {
    private final JavaMailSender mailSender;

    @Value("${app.frontend.url}")
    private String frontendUrl;

    @Async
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
            helper.setText(htmlContent, true);

            mailSender.send(message);
            System.out.println("Đã gửi mail tới: " + toEmail);
        } catch (MessagingException e) {
            System.err.println("Lỗi gửi mail: " + e.getMessage());
        }
    }
    @Async
    public void sendNewAdminPassword(String toEmail, String rawPassword) {
        String subject = "[Goalin Project] Thông tin tài khoản Office Admin";

        String htmlContent = String.format("""
            <div style="font-family: Arial, sans-serif; padding: 20px; border: 1px solid #e0e0e0; border-radius: 8px; max-width: 600px;">
                <h2 style="color: #409EFF;">Chào mừng đến với Goalin Project!</h2>
                <p>Xin chào,</p>
                <p>Tài khoản <b>OFFICE ADMIN</b> của bạn đã được khởi tạo thành công bởi Super Admin.</p>
                <p>Dưới đây là thông tin đăng nhập của bạn:</p>
                
                <div style="background-color: #f4f4f5; padding: 15px; border-radius: 5px; margin: 20px 0;">
                    <p style="margin: 5px 0;">📧 <b>Email:</b> %s</p>
                    <p style="margin: 5px 0;">🔑 <b>Mật khẩu:</b> <strong style="color: #d9534f; font-size: 18px;">%s</strong></p>
                </div>
                
                <p>Vui lòng đăng nhập tại: <a href="%s/login" style="color: #409EFF;">%s/login</a></p>
                <p style="color: #666; font-size: 13px;"><i>*Vì lý do bảo mật, vui lòng đổi mật khẩu ngay sau khi đăng nhập lần đầu.</i></p>
                <br>
                <p>Trân trọng,<br>Goalin Admin Team</p>
            </div>
            """, toEmail, rawPassword, frontendUrl, frontendUrl);

        sendEmail(toEmail, subject, htmlContent);
    }

    private void sendEmail(String to, String subject, String htmlBody) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlBody, true);
            mailSender.send(message);
            log.info("Email sent successfully to: {}", to);
        } catch (MessagingException e) {
            log.error("Failed to send email to {}: {}", to, e.getMessage());
        }
    }

}
