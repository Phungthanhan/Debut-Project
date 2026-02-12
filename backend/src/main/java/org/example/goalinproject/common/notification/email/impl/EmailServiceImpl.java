package org.example.goalinproject.common.notification.email.impl;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.common.notification.email.EmailService;
import org.springframework.beans.factory.annotation.Value;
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

    @Value("${app.frontend.url:http://localhost:5173}")
    private String frontendUrl;

    @Override
    @Async
    public void sendInvitationEmail(String toEmail, String token, String roleName) {
        String subject = "Lời mời tham gia hệ thống GoalIn";
        // Link này dẫn đến trang Chấp nhận lời mời (Vue)
        String link = frontendUrl + "/invite/accept?token=" + token;

        String htmlContent = String.format("""
                <div style="font-family: Arial, sans-serif; padding: 20px;">
                    <h2>Xin chào,</h2>
                    <p>Bạn đã được mời tham gia hệ thống <strong>GoalIn</strong> với vai trò: <strong>%s</strong>.</p>
                    <p>Vui lòng nhấn vào nút bên dưới để chấp nhận lời mời và tạo tài khoản:</p>
                
                    <a href="%s" style="background-color: #4CAF50; color: white; padding: 10px 20px; text-decoration: none; border-radius: 5px; display: inline-block;">
                        Chấp nhận lời mời
                    </a>
                
                    <p>Hoặc truy cập link: <a href="%s">%s</a></p>
                    <p>Link này sẽ hết hạn sau 7 ngày.</p>
                </div>
                """, roleName, link, link, link);

        sendEmail(toEmail, subject, htmlContent);
    }

    // --- HÀM 2: Cấp mật khẩu Admin (Không Token -> Dẫn về Login) ---
    @Override
    @Async
    public void sendNewAdminPassword(String toEmail, String rawPassword) {
        String subject = "[Goalin Project] Thông tin tài khoản Office Admin";

        // ✅ Đã sửa đường dẫn thành /auth/login
        String htmlContent = String.format("""
                <div style="font-family: Arial, sans-serif; padding: 20px; border: 1px solid #e0e0e0; border-radius: 8px; max-width: 600px;">
                    <h2 style="color: #409EFF; text-align: center;">Chào mừng Admin mới!</h2>
                    <p>Xin chào,</p>
                    <p>Tài khoản <b>OFFICE ADMIN</b> của bạn đã được khởi tạo thành công.</p>
                
                    <div style="background-color: #f0f9eb; padding: 20px; border-radius: 8px; margin: 20px 0; border: 1px solid #c2e7b0; text-align: center;">
                        <h3 style="margin-top: 0; color: #67c23a; font-size: 16px;">✨ Cách 1: Đăng nhập nhanh (Khuyên dùng)</h3>
                
                        <p style="margin-bottom: 15px; color: #555;">Nhấn nút bên dưới để truy cập hệ thống ngay:</p>
                
                        <a href="%s/auth/login" target="_blank" style="background-color: #28a745; color: white; padding: 12px 24px; text-decoration: none; border-radius: 6px; font-weight: bold; font-size: 16px; display: inline-block; box-shadow: 0 2px 5px rgba(0,0,0,0.1);">
                           Chấp nhận lời mời
                        </a>
                
                        <p style="font-size: 12px; color: #888; margin-top: 10px;">(Tại màn hình đăng nhập, chọn "Continue with Google")</p>
                    </div>
                
                    <div style="background-color: #f4f4f5; padding: 15px; border-radius: 5px; margin: 20px 0; border: 1px solid #dcdfe6;">
                        <h3 style="margin-top: 0; color: #909399;">🔑 Cách 2: Đăng nhập thủ công</h3>
                        <p style="margin: 5px 0;">Email: <b>%s</b></p>
                        <p style="margin: 5px 0;">Mật khẩu tạm: <strong style="color: #d9534f; font-size: 18px;">%s</strong></p>
                        <p style="font-size: 12px;"><i>*Vui lòng đổi mật khẩu ngay sau khi đăng nhập.</i></p>
                    </div>
                
                    <p>Link đăng nhập: <a href="%s/auth/login" style="color: #409EFF;">%s/auth/login</a></p>
                    <br>
                    <p style="text-align: center; color: #999;">Goalin Admin Team</p>
                </div>
                """,
                frontendUrl,
                toEmail,
                rawPassword,
                frontendUrl,
                frontendUrl
        );

        sendEmail(toEmail, subject, htmlContent);
    }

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
