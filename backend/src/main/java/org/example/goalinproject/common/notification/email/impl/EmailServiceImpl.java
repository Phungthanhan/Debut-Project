package org.example.goalinproject.common.notification.email.impl;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.common.notification.email.EmailService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailServiceImpl implements EmailService {

    // ==========================================
    // DEPENDENCIES
    // ==========================================
    private final JavaMailSender javaMailSender;
    private final RestTemplate restTemplate;

    // ==========================================
    // PROPERTIES
    // ==========================================
    @Value("${app.frontend.url:http://localhost:5173}")
    private String frontendUrl;

    @Value("${app.security.alert-emails}")
    private String alertEmails;

    @Value("${brevo.api.key}")
    private String apiKey;

    @Value("${brevo.api.url}")
    private String apiUrl;

    @Value("${brevo.sender.email}")
    private String senderEmail;

    @Value("${brevo.sender.name}")
    private String senderName;

    // ==========================================
    // CORE SENDING METHODS (CƠ CHẾ GỬI)
    // ==========================================

    // 1. Gửi qua SMTP (JavaMailSender) - Từ File 1
    @Override
    @Async
    public void sendEmail(String to, String subject, String body) {
        try {
            MimeMessage message = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(body, true);

            javaMailSender.send(message);
            log.info("Email sent successfully to {}", to);

        } catch (MessagingException e) {
            log.error("Failed to send email to {}", to, e);
        }
    }

    // 2. Gửi qua API Brevo (Đổi tên để tránh trùng File 1)
    @Async
    public void sendEmail_API(String to, String subject, String body) {
        sendEmailSync(to, subject, body);
    }

    // 3. Gửi có file đính kèm qua SMTP - Từ File 1
    @Override
    @Async
    public void sendEmailWithAttachment(String to, String subject, String body, String fileName, byte[] fileData) {
        try {
            MimeMessage message = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(body, true);
            helper.addAttachment(fileName, new ByteArrayResource(fileData));

            javaMailSender.send(message);
            log.info("Email with attachment sent successfully to {}", to);

        } catch (MessagingException e) {
            log.error("Failed to send email with attachment to {}", to, e);
        }
    }

    // 4. Gửi đồng bộ qua Brevo API - Từ File 2
    @Override
    public boolean sendEmailSync(String to, String subject, String body) {
        try {
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("sender", Map.of("name", senderName, "email", senderEmail));
            requestBody.put("to", List.of(Map.of("email", to)));
            requestBody.put("subject", subject);
            requestBody.put("htmlContent", body);

            return callBrevoApi(requestBody);
        } catch (Exception e) {
            log.error("Critical error sending API email: {}", e.getMessage());
            return false;
        }
    }

    // 5. Gửi Template qua Brevo API - Từ File 2
    @Override
    public boolean sendTemplateEmail(String to, Long templateId, Map<String, Object> params) {
        try {
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("sender", Map.of("name", senderName, "email", senderEmail));
            requestBody.put("to", List.of(Map.of("email", to)));
            requestBody.put("templateId", templateId);

            if (params != null && !params.isEmpty()) {
                requestBody.put("params", params);
            }

            return callBrevoApi(requestBody);
        } catch (Exception e) {
            log.error("Critical error sending Template email: {}", e.getMessage());
            return false;
        }
    }

    // Helper method cho Brevo API
    private boolean callBrevoApi(Map<String, Object> requestBody) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("api-key", apiKey);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(apiUrl, entity, String.class);

            if (response.getStatusCode().is2xxSuccessful()) {
                log.info("Brevo API Call Successful");
                return true;
            } else {
                log.error("Brevo API error: {}", response.getBody());
                return false;
            }
        } catch (Exception e) {
            log.error("Rest Template Error: {}", e.getMessage());
            return false;
        }
    }

    // ==========================================
    // BUSINESS EMAIL METHODS (CÁC MẪU EMAIL)
    // ==========================================

    @Override
    @Async
    public void sendInvitationEmail(String toEmail, String token, String roleName) {
        String subject = "Lời mời tham gia hệ thống GoalIn";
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

    @Override
    @Async
    public void sendNewAdminPassword(String toEmail, String rawPassword) {
        String subject = "[Goalin Project] Thông tin tài khoản Office Admin";

        String htmlContent = String.format("""
                <div style="font-family: Arial, sans-serif; padding: 20px; border: 1px solid #e0e0e0; border-radius: 8px; max-width: 600px;">
                    <h2 style="color: #409EFF; text-align: center;">Chào mừng Admin mới!</h2>
                    <p>Xin chào,</p>
                    <p>Tài khoản <b>OFFICE ADMIN</b> của bạn đã được khởi tạo thành công.</p>
                
                    <div style="background-color: #f0f9eb; padding: 20px; border-radius: 8px; margin: 20px 0; border: 1px solid #c2e7b0; text-align: center;">
                        <h3 style="margin-top: 0; color: #67c23a; font-size: 16px;">✨ Cách 1: Đăng nhập nhanh (Khuyên dùng)</h3>
                        <p style="margin-bottom: 15px; color: #555;">Nhấn nút bên dưới để truy cập hệ thống ngay:</p>
                        <a href="%s/auth/login" target="_blank" style="background-color: #28a745; color: white; padding: 12px 24px; text-decoration: none; border-radius: 6px; font-weight: bold; font-size: 16px; display: inline-block; box-shadow: 0 2px 5px rgba(0,0,0,0.1);">
                           Đăng nhập ngay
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
    public void sendClassPendingAlert(String toEmail, String operatorName, String classTitle, String reason) {
        String subject = "⚠️ Cảnh báo: Lớp học cần xử lý gấp - " + classTitle;

        String htmlContent = String.format("""
            <div style="font-family: Arial, sans-serif; padding: 20px; border: 1px solid #e0e0e0; border-radius: 8px; max-width: 600px; margin: 0 auto;">
                <h2 style="color: #d9534f; border-bottom: 1px solid #eee; padding-bottom: 10px;">⚠️ Lớp học cần duyệt gấp</h2>
                <p>Xin chào <b>%s</b>,</p>
                <p>Lớp học <strong>%s</strong> đã hết hạn đăng ký nhưng chưa đủ điều kiện mở lớp.</p>
                
                <div style="background-color: #fff3cd; color: #856404; padding: 15px; border-radius: 6px; border: 1px solid #ffeeba; margin: 15px 0;">
                    <strong>Lý do:</strong> %s
                </div>
                
                <p>Vui lòng đăng nhập vào hệ thống để ra quyết định (Mở / Gia hạn / Hủy).</p>
                
                <table role="presentation" border="0" cellpadding="0" cellspacing="0" style="margin-top: 20px;">
                  <tr>
                    <td align="center" bgcolor="#007bff" style="border-radius: 6px;">
                      <a href="%s/admin/classes" target="_blank" style="font-size: 16px; font-weight: bold; color: #ffffff; text-decoration: none; border-radius: 6px; padding: 12px 24px; display: inline-block; border: 1px solid #007bff;">
                        Xử lý ngay
                      </a>
                    </td>
                  </tr>
                </table>
                
                <p style="font-size: 12px; color: #999; margin-top: 30px;">Đây là email tự động từ hệ thống Goalin.</p>
            </div>
            """, operatorName, classTitle, reason, frontendUrl);

        sendEmail(toEmail, subject, htmlContent);
    }

    @Override
    @Async
    public void sendClassStatusUpdate(String toEmail, String recipientName, String classTitle, String status, String message) {
        String subject = "";
        String color = "#007bff";
        String icon = "ℹ️";

        if (status.equals("FORCE_OPEN") || status.equals("CONFIRMED")) {
            subject = "✅ Lớp học chính thức bắt đầu: " + classTitle;
            color = "#28a745";
            icon = "✅";
        } else if (status.equals("CANCEL")) {
            subject = "❌ Thông báo hủy lớp: " + classTitle;
            color = "#dc3545";
            icon = "❌";
        } else {
            subject = "📅 Thông báo gia hạn: " + classTitle;
            color = "#ffc107";
            icon = "📅";
        }

        String htmlContent = String.format("""
            <div style="font-family: Arial, sans-serif; padding: 20px; border: 1px solid #e0e0e0; border-radius: 8px; max-width: 600px; margin: 0 auto;">
                <h2 style="color: %s; border-bottom: 1px solid #eee; padding-bottom: 10px;">%s %s</h2>
                <p>Xin chào <b>%s</b>,</p>
                <p>Chúng tôi xin thông báo về trạng thái mới của lớp học <strong>%s</strong>:</p>
                
                <div style="background-color: #f8f9fa; border-left: 5px solid %s; padding: 15px; margin: 20px 0; border-radius: 4px;">
                    %s
                </div>
                
                <p>Cảm ơn bạn đã đồng hành cùng Goalin.</p>
                <p style="font-size: 12px; color: #999; margin-top: 30px;">Mọi thắc mắc vui lòng liên hệ bộ phận hỗ trợ.</p>
            </div>
            """, color, icon, subject, recipientName, classTitle, color, message);

        sendEmail(toEmail, subject, htmlContent);
    }

    @Override
    @Async
    public void sendSubstituteInvite(String toEmail, String instructorName, String classTitle, LocalDateTime startTime) {
        String subject = "🔥 [GẤP] Lời mời dạy thay lớp: " + classTitle;
        String timeStr = startTime.format(DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy"));

        String htmlContent = String.format("""
            <div style="font-family: Arial, sans-serif; padding: 20px; border: 1px solid #e0e0e0; border-radius: 8px; max-width: 600px; margin: 0 auto;">
                <h2 style="color: #d9534f; border-bottom: 1px solid #eee; padding-bottom: 10px;">🔥 Lời mời dạy thay (SOS)</h2>
                <p>Xin chào <b>%s</b>,</p>
                <p>Hệ thống đang tìm giảng viên dạy thay cho lớp: <strong>%s</strong></p>
                
                <div style="background-color: #fff3cd; color: #856404; padding: 15px; border-radius: 6px; border: 1px solid #ffeeba; margin: 15px 0;">
                    <p style="margin: 5px 0;">⏰ <strong>Thời gian:</strong> %s</p>
                </div>
                
                <p>Vui lòng đăng nhập vào hệ thống và bấm "Nhận ngay" trước khi người khác nhận mất!</p>
                
                <div style="text-align: center; margin-top: 20px;">
                    <a href="%s/admin/classes" target="_blank" style="background-color: #d9534f; color: white; padding: 12px 24px; text-decoration: none; border-radius: 6px; font-weight: bold; display: inline-block;">
                        Đăng nhập & Nhận kèo
                    </a>
                </div>
                
                <p style="font-size: 12px; color: #999; margin-top: 30px;">Goalin Admin Team.</p>
            </div>
            """,
                instructorName != null ? instructorName : "Giảng viên",
                classTitle,
                timeStr,
                frontendUrl
        );

        sendEmail(toEmail, subject, htmlContent);
    }

    @Override
    @Async
    public void sendWaitlistInvitation(String toEmail, String studentName, String classTitle, LocalDateTime expireTime, Long classId) {
        String subject = "🎉 Tin vui! Đã có chỗ trống tại lớp: " + classTitle;
        String timeStr = expireTime.format(DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy"));
        String paymentLink = frontendUrl + "/classes/" + classId;

        String htmlContent = String.format("""
            <div style="font-family: Arial, sans-serif; padding: 20px; border: 1px solid #e0e0e0; border-radius: 8px; max-width: 600px; margin: 0 auto;">
                <h2 style="color: #28a745; border-bottom: 1px solid #eee; padding-bottom: 10px;">🎉 Chúc mừng! Đã có chỗ trống</h2>
                <p>Xin chào <b>%s</b>,</p>
                <p>Tin vui cho bạn! Lớp học <strong>%s</strong> mà bạn đang xếp hàng chờ hiện đã có chỗ trống và chúng tôi xin dành cơ hội này cho bạn.</p>
                
                <div style="background-color: #f8d7da; color: #721c24; padding: 15px; border-radius: 6px; border: 1px solid #f5c6cb; margin: 15px 0;">
                    <p style="margin: 5px 0;">⏳ <strong>Hạn chót thanh toán giữ chỗ:</strong> %s</p>
                </div>
                
                <p>Vui lòng hoàn tất thanh toán trước thời hạn trên. Nếu quá hạn, hệ thống sẽ tự động hủy lời mời và nhường chỗ cho học viên tiếp theo.</p>
                
                <div style="text-align: center; margin-top: 25px;">
                    <a href="%s" target="_blank" style="background-color: #007bff; color: white; padding: 12px 24px; text-decoration: none; border-radius: 6px; font-weight: bold; display: inline-block;">
                        Thanh toán ngay
                    </a>
                </div>
                
                <p style="font-size: 12px; color: #999; margin-top: 30px;">Hệ thống giáo dục Goalin.</p>
            </div>
            """,
                studentName != null ? studentName : "Học viên",
                classTitle,
                timeStr,
                paymentLink
        );

        sendEmail(toEmail, subject, htmlContent);
    }

    @Override
    public void sendCriticalAlert(String message) {
        String[] recipients = alertEmails.split(",");
        for (String to : recipients) {
            sendEmail(to.trim(), "🚨 SECURITY BREACH WARNING", message);
        }
    }

    @Override
    @Async
    public void sendCoachingRoleNotification(String toEmail, String name, String role, String classTitle) {
        String subject = "🎉 Thông báo lớp Coaching mới: " + classTitle;
        String roleDisplay = role.equals("STUDENT") ? "Học viên" : "Giảng viên";

        String htmlContent = String.format("""
                <div style="font-family: Arial, sans-serif; padding: 20px; border: 1px solid #e0e0e0; border-radius: 8px; max-width: 600px; margin: 0 auto;">
                    <h2 style="color: #409EFF; border-bottom: 1px solid #eee; padding-bottom: 10px;">📅 Thông báo lớp Coaching</h2>
                    <p>Xin chào <b>%s</b>,</p>
                    <p>Bạn vừa được thêm vào lớp Coaching 1:1 với vai trò <strong>%s</strong>.</p>
                
                    <div style="background-color: #f0f9eb; color: #67c23a; padding: 15px; border-radius: 6px; border: 1px solid #c2e7b0; margin: 15px 0;">
                        <p style="margin: 5px 0;">📚 <strong>Lớp học:</strong> %s</p>
                    </div>
                
                    <p>Vui lòng đăng nhập vào hệ thống để xem chi tiết lịch học và nội dung chuẩn bị nhé!</p>
                
                    <div style="text-align: center; margin-top: 20px;">
                        <a href="%s/coaching" target="_blank" style="background-color: #409EFF; color: white; padding: 12px 24px; text-decoration: none; border-radius: 6px; font-weight: bold; display: inline-block;">
                            Truy cập Lớp học
                        </a>
                    </div>
                
                    <p style="font-size: 12px; color: #999; margin-top: 30px;">Goalin Admin Team.</p>
                </div>
                """, name != null ? name : toEmail, roleDisplay, classTitle, frontendUrl);

        sendEmail(toEmail, subject, htmlContent);
    }

    @Override
    @Async
    public void sendCoachingOperatorInvite(String toEmail, String operatorName, String classTitle, Long sessionId) {
        String subject = "🎧 Yêu cầu hỗ trợ (Record) lớp Coaching: " + classTitle;
        String confirmLink = frontendUrl + "/operator/coaching-confirm?sessionId=" + sessionId;

        String htmlContent = String.format("""
                <div style="font-family: Arial, sans-serif; padding: 20px; border: 1px solid #e0e0e0; border-radius: 8px; max-width: 600px; margin: 0 auto;">
                    <h2 style="color: #E6A23C; border-bottom: 1px solid #eee; padding-bottom: 10px;">🎧 Lời mời Trợ giảng / Hỗ trợ kỹ thuật</h2>
                    <p>Xin chào <b>%s</b>,</p>
                    <p>Bạn vừa được chỉ định làm Trợ giảng (quản lý Record & Kỹ thuật) cho lớp Coaching:</p>
                
                    <div style="background-color: #fdf6ec; color: #e6a23c; padding: 15px; border-radius: 6px; border: 1px solid #faecd8; margin: 15px 0; font-size: 16px; font-weight: bold; text-align: center;">
                        %s
                    </div>
                
                    <p>Vui lòng kiểm tra lịch làm việc của bạn và bấm nút bên dưới để <strong>Xác nhận</strong> hoặc <strong>Từ chối</strong> nhận lớp này.</p>
                
                    <div style="text-align: center; margin-top: 25px;">
                        <a href="%s" target="_blank" style="background-color: #67C23A; color: white; padding: 14px 28px; text-decoration: none; border-radius: 6px; font-weight: bold; display: inline-block; font-size: 16px;">
                            Kiểm tra & Xác nhận ngay
                        </a>
                    </div>
                
                    <p style="font-size: 12px; color: #999; margin-top: 30px;">Goalin Admin Team.</p>
                </div>
                """, operatorName != null ? operatorName : toEmail, classTitle, confirmLink);

        sendEmail(toEmail, subject, htmlContent);
    }

    @Override
    @Async
    public void sendWorkshopOperatorInvite(String toEmail, String operatorName, String classTitle, Long classId) {
        String subject = "🎧 Yêu cầu hỗ trợ (Record) lớp Workshop: " + classTitle;
        String confirmLink = frontendUrl + "/workshop-operator-confirm?classId=" + classId;

        String htmlContent = String.format("""
                <div style="font-family: Arial, sans-serif; padding: 20px; border: 1px solid #e0e0e0; border-radius: 8px; max-width: 600px; margin: 0 auto;">
                    <h2 style="color: #8A2BE2; border-bottom: 1px solid #eee; padding-bottom: 10px;">🎧 Lời mời Trợ giảng Workshop</h2>
                    <p>Xin chào <b>%s</b>,</p>
                    <p>Bạn vừa được chỉ định làm Trợ giảng (quản lý Record & Kỹ thuật) cho lớp Workshop đại trà:</p>
                
                    <div style="background-color: #f3e8ff; color: #8A2BE2; padding: 15px; border-radius: 6px; border: 1px solid #e9d5ff; margin: 15px 0; font-size: 16px; font-weight: bold; text-align: center;">
                        %s
                    </div>
                
                    <p>Vui lòng kiểm tra lịch làm việc của bạn và bấm nút bên dưới để <strong>Xác nhận</strong> hoặc <strong>Từ chối</strong> nhận lớp này.</p>
                
                    <div style="text-align: center; margin-top: 25px;">
                        <a href="%s" target="_blank" style="background-color: #67C23A; color: white; padding: 14px 28px; text-decoration: none; border-radius: 6px; font-weight: bold; display: inline-block; font-size: 16px;">
                            Kiểm tra & Xác nhận ngay
                        </a>
                    </div>
                
                    <p style="font-size: 12px; color: #999; margin-top: 30px;">Goalin Admin Team.</p>
                </div>
                """, operatorName != null ? operatorName : toEmail, classTitle, confirmLink);

        sendEmail(toEmail, subject, htmlContent);
    }
}