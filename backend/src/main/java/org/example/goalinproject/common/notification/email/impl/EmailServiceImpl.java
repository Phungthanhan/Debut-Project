package org.example.goalinproject.common.notification.email.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.common.notification.email.EmailService;
import org.example.goalinproject.common.notification.enums.NotificationType;
import org.example.goalinproject.disc.test.service.ClientDiscTestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailServiceImpl implements EmailService {

    private final RestTemplate restTemplate;

    // Sử dụng @Autowired và @Lazy cho ClientDiscTestService để tránh lỗi Circular Dependency
    @Autowired
    @Lazy
    private ClientDiscTestService clientDiscTestService;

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

    // =========================================================================
    // 1. CORE SENDING METHODS (Hệ thống kết nối Brevo API)
    // =========================================================================

    @Override
    @Async
    public void sendEmail(String to, String subject, String body) {
        sendEmailSync(to, subject, body);
    }

    @Override
    @Async
    public void sendEmailWithAttachment(String to, String subject, String body, String fileName, byte[] fileData) {
        try {
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("sender", Map.of("name", senderName, "email", senderEmail));
            requestBody.put("to", List.of(Map.of("email", to)));
            requestBody.put("subject", subject);
            requestBody.put("htmlContent", body);

            if (fileData != null && fileData.length > 0) {
                String base64Content = Base64.getEncoder().encodeToString(fileData);
                Map<String, String> attachment = new HashMap<>();
                attachment.put("name", fileName);
                attachment.put("content", base64Content);
                requestBody.put("attachment", List.of(attachment));
            }
            callBrevoApi(requestBody);
        } catch (Exception e) {
            log.error("Critical error sending API email with attachment: {}", e.getMessage());
        }
    }

    @Override
    @Async
    public boolean sendEmailSync(String to, String subject, String body) {
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("sender", Map.of("name", senderName, "email", senderEmail));
        requestBody.put("to", List.of(Map.of("email", to)));
        requestBody.put("subject", subject);
        requestBody.put("htmlContent", body);
        return callBrevoApi(requestBody);
    }

    @Override
    public boolean sendTemplateEmail(String to, Long templateId, Map<String, Object> params) {
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("sender", Map.of("name", senderName, "email", senderEmail));
        requestBody.put("to", List.of(Map.of("email", to)));
        requestBody.put("templateId", templateId);
        if (params != null && !params.isEmpty()) requestBody.put("params", params);
        return callBrevoApi(requestBody);
    }

    private boolean callBrevoApi(Map<String, Object> requestBody) {
        try {
            // 1. Thêm hàm .trim() để gọt sạch dấu cách thừa, ngăn lỗi ngớ ngẩn
            String cleanApiKey = (apiKey != null) ? apiKey.trim() : "";
            // 2. Log ra để kiểm tra xem Spring có lấy đúng key không (chỉ in 10 số đầu để bảo mật)
            log.info("🚀 Đang gọi Brevo với API Key dài: {} ký tự. Bắt đầu bằng: {}",
                    cleanApiKey.length(),
                    cleanApiKey.length() > 10 ? cleanApiKey.substring(0, 10) + "..." : "RỖNG/LỖI");

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("api-key", apiKey);
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(apiUrl, entity, String.class);
            return response.getStatusCode().is2xxSuccessful();
        } catch (Exception e) {
            log.error("Rest Template Error calling Brevo: {}", e.getMessage());
            return false;
        }
    }

    // =========================================================================
    // 2. EMAIL LAYOUT BUILDER (Trái tim của việc tối ưu giao diện)
    // =========================================================================

    private String buildEmailLayout(String themeColor, String headerIcon, String title, String mainContent, String buttonHtml) {
        String btnRender = (buttonHtml != null && !buttonHtml.isBlank())
                ? "<div style='text-align: center; margin-top: 25px;'>" + buttonHtml + "</div>"
                : "";

        return String.format("""
            <div style="font-family: Arial, sans-serif; padding: 20px; background-color: #f8f9fa;">
                <div style="max-width: 600px; margin: 0 auto; background: white; border-radius: 8px; overflow: hidden; box-shadow: 0 4px 10px rgba(0,0,0,0.05); border: 1px solid #e0e0e0;">
                    
                    <div style="background-color: %s; padding: 20px; text-align: center; color: white;">
                        <h2 style="margin: 0; font-size: 22px;">%s %s</h2>
                    </div>
                    
                    <div style="padding: 30px 20px;">
                        %s
                        %s
                    </div>
                    
                    <div style="background-color: #f1f3f5; padding: 15px; text-align: center; border-top: 1px solid #e9ecef;">
                        <p style="font-size: 12px; color: #868e96; margin: 0;">Đây là email tự động từ hệ thống Goalin.</p>
                        <p style="font-size: 12px; color: #868e96; margin: 5px 0 0 0;">© 2026 Goalin Education. All rights reserved.</p>
                    </div>
                </div>
            </div>
            """, themeColor, headerIcon, title, mainContent, btnRender);
    }

    private String buildButton(String text, String url, String bgColor) {
        return String.format("<a href='%s' target='_blank' style='background-color: %s; color: white; padding: 12px 24px; text-decoration: none; border-radius: 6px; font-weight: bold; display: inline-block; font-size: 16px;'>%s</a>", url, bgColor, text);
    }

    // =========================================================================
    // 3. BUSINESS EMAIL METHODS (Gọi vào Layout Builder)
    // =========================================================================

    private static final String COLOR_SUCCESS = "#28a745"; // Xanh lá
    private static final String COLOR_INFO    = "#0047AB"; // Xanh dương Goalin
    private static final String COLOR_WARNING = "#E6A23C"; // Vàng cam
    private static final String COLOR_DANGER  = "#d9534f"; // Đỏ

    @Override
    @Async
    public void sendInvitationEmail(String toEmail, String token, String roleName) {
        String link = frontendUrl + "/invite/accept?token=" + token;
        String content = String.format("""
            <p>Xin chào,</p>
            <p>Bạn đã được mời tham gia hệ thống <strong>GoalIn</strong> với vai trò: <strong>%s</strong>.</p>
            <p>Link này sẽ hết hạn sau 7 ngày.</p>
            """, roleName);

        String html = buildEmailLayout(COLOR_SUCCESS, "👋", "Lời mời tham gia hệ thống", content, buildButton("Chấp nhận lời mời", link, COLOR_SUCCESS));
        sendEmail(toEmail, "Lời mời tham gia hệ thống GoalIn", html);
    }
    @Override
    @Async
    public void sendReferralCodeEmail(String toEmail, String studentName, String referralCode) {
        String content = String.format("""
            <p>Xin chào <b>%s</b>,</p>
            <p>Cảm ơn bạn vì đã đồng hành  GoalIn!</p>
            <p>Để tri ân sự đồng hành của bạn, hệ thống đã kích hoạt chương trình <b>Giới thiệu Bạn bè - Nhận quà liền tay</b>.</p>
            
            <div style="background-color: #fff3cd; color: #856404; padding: 20px; border-radius: 8px; border: 2px dashed #ffeeba; margin: 20px 0; text-align: center;">
                <p style="margin: 0; font-size: 14px; text-transform: uppercase; font-weight: bold; color: #666;">Mã giới thiệu độc quyền của bạn</p>
                <h2 style="margin: 10px 0 0 0; font-size: 32px; letter-spacing: 2px; color: #d9534f; font-family: monospace;">%s</h2>
            </div>
            
            <p>🎁 <b>Đặc quyền:</b> Khi bạn bè nhập mã này lúc đăng ký, bạn sẽ nhận ngay phần thưởng vô cùng hấp dẫn (có thể lên tới <b>1.000.000 VNĐ</b>) và bạn bè của bạn cũng nhận được Voucher giảm giá.</p>
            <p>Đăng nhập ngay vào hệ thống để xem chi tiết phần thưởng và sao chép mã chia sẻ cho bạn bè nhé!</p>
            """, studentName != null ? studentName : "Học viên", referralCode);

        // Sử dụng COLOR_WARNING (Cam Vàng) cho cảm giác tri ân, quà tặng
        String html = buildEmailLayout(COLOR_WARNING, "🎁", "Tặng bạn Mã Giới Thiệu độc quyền", content, buildButton("Đăng nhập GoalIn ngay", frontendUrl + "/referral", COLOR_WARNING));

        sendEmail(toEmail, "🎁 Quà tặng tri ân: Mã giới thiệu độc quyền dành riêng cho bạn!", html);
    }

    @Override
    public void sendNewAdminPassword(String toEmail, String rawPassword) {
        String content = String.format("""
            <p>Xin chào,</p>
            <p>Tài khoản <b>OFFICE ADMIN</b> của bạn đã được khởi tạo thành công.</p>
            <div style="background-color: #f4f4f5; padding: 15px; border-radius: 5px; margin: 20px 0; border: 1px solid #dcdfe6;">
                <p style="margin: 5px 0;">Email: <b>%s</b></p>
                <p style="margin: 5px 0;">Mật khẩu tạm: <strong style="color: #d9534f; font-size: 18px;">%s</strong></p>
                <p style="font-size: 12px; color: #666;"><i>*Vui lòng đổi mật khẩu ngay sau khi đăng nhập.</i></p>
            </div>
            """, toEmail, rawPassword);

        String html = buildEmailLayout(COLOR_INFO, "🛡️", "Chào mừng Admin mới!", content, buildButton("Đăng nhập hệ thống", frontendUrl + "/auth/login", COLOR_INFO));
        sendEmail(toEmail, "[Goalin Project] Thông tin tài khoản Office Admin", html);
    }

    @Override
    public void sendClassPendingAlert(String toEmail, String operatorName, String classTitle, String reason) {
        String content = String.format("""
            <p>Xin chào <b>%s</b>,</p>
            <p>Lớp học <strong>%s</strong> đã hết hạn đăng ký nhưng chưa đủ điều kiện mở lớp.</p>
            <div style="background-color: #fff3cd; color: #856404; padding: 15px; border-radius: 6px; border: 1px solid #ffeeba; margin: 15px 0;">
                <strong>Lý do:</strong> %s
            </div>
            <p>Vui lòng vào hệ thống để ra quyết định (Mở / Gia hạn / Hủy).</p>
            """, operatorName, classTitle, reason);

        String html = buildEmailLayout(COLOR_DANGER, "⚠️", "Cần xử lý lớp học", content, buildButton("Xử lý ngay", frontendUrl + "/admin/classes", COLOR_DANGER));
        sendEmail(toEmail, "⚠️ Cảnh báo: Lớp học cần xử lý gấp - " + classTitle, html);
    }

    @Override
    public void sendClassStatusUpdate(String toEmail, String recipientName, String classTitle, String status, String message) {
        String color = status.equals("FORCE_OPEN") || status.equals("CONFIRMED") ? COLOR_SUCCESS : (status.equals("CANCEL") ? COLOR_DANGER : COLOR_WARNING);
        String subjectPrefix = status.equals("FORCE_OPEN") || status.equals("CONFIRMED") ? "✅ Lớp học bắt đầu" : (status.equals("CANCEL") ? "❌ Hủy lớp" : "📅 Gia hạn lớp");

        String content = String.format("""
            <p>Xin chào <b>%s</b>,</p>
            <p>Chúng tôi xin thông báo về trạng thái mới của lớp học <strong>%s</strong>:</p>
            <div style="background-color: #f8f9fa; border-left: 5px solid %s; padding: 15px; margin: 20px 0; border-radius: 4px; font-weight: bold;">
                %s
            </div>
            """, recipientName, classTitle, color, message);

        String html = buildEmailLayout(color, "📢", subjectPrefix, content, "");
        sendEmail(toEmail, subjectPrefix + ": " + classTitle, html);
    }

    @Override
    public void sendSubstituteInvite(String toEmail, String instructorName, String classTitle, LocalDateTime startTime) {
        String timeStr = startTime.format(DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy"));
        String content = String.format("""
            <p>Xin chào <b>%s</b>,</p>
            <p>Hệ thống đang cần gấp giảng viên dạy thay cho lớp: <strong>%s</strong></p>
            <div style="background-color: #fff3cd; color: #856404; padding: 15px; border-radius: 6px; margin: 15px 0; font-weight: bold;">
                ⏰ Thời gian: %s
            </div>
            <p>Bấm nhận ngay trước khi người khác nhận mất nhé!</p>
            """, instructorName != null ? instructorName : "Giảng viên", classTitle, timeStr);

        String html = buildEmailLayout(COLOR_DANGER, "🔥", "Lời mời dạy thay (SOS)", content, buildButton("Đăng nhập & Nhận kèo", frontendUrl + "/admin/classes", COLOR_DANGER));
        sendEmail(toEmail, "🔥 [GẤP] Lời mời dạy thay lớp: " + classTitle, html);
    }

    @Override
    public void sendWaitlistInvitation(String toEmail, String studentName, String classTitle, LocalDateTime expireTime, Long classId) {
        String timeStr = expireTime.format(DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy"));
        String content = String.format("""
            <p>Xin chào <b>%s</b>,</p>
            <p>Lớp học <strong>%s</strong> mà bạn đang chờ hiện đã có chỗ trống.</p>
            <div style="background-color: #f8d7da; color: #721c24; padding: 15px; border-radius: 6px; margin: 15px 0;">
                ⏳ <strong>Hạn chót thanh toán giữ chỗ:</strong> %s
            </div>
            <p>Nếu quá hạn, hệ thống sẽ nhường chỗ cho bạn khác.</p>
            """, studentName != null ? studentName : "Học viên", classTitle, timeStr);

        String html = buildEmailLayout(COLOR_SUCCESS, "🎉", "Đã có chỗ trống!", content, buildButton("Thanh toán ngay", frontendUrl + "/classes/" + classId, COLOR_SUCCESS));
        sendEmail(toEmail, "🎉 Tin vui! Đã có chỗ trống tại lớp: " + classTitle, html);
    }





    @Override
    public void sendCoachingRoleNotification(String toEmail, String name, String role, String classTitle) {

    }

    @Override
    public void sendWorkshopOperatorInvite(String toEmail, String operatorName, String classTitle, Long classId) {

    }


    @Override
    @Async
    public void sendCriticalAlert(String message) {
        String[] recipients = alertEmails.split(",");

        String htmlContent = buildEmailLayout(
                COLOR_DANGER,
                "🚨",
                "CẢNH BÁO BẢO MẬT HỆ THỐNG",
                "<p style='color: #d9534f; font-weight: bold;'>Phát hiện sự cố bảo mật / lỗi hệ thống nghiêm trọng:</p>" +
                        "<div style='background-color: #f9f2f4; padding: 15px; border-left: 4px solid #d9534f; margin-top: 10px;'>" +
                        message +
                        "</div>",
                ""
        );

        for (String to : recipients) {
            sendEmail(to.trim(), "🚨 [GẤP] CẢNH BÁO VI PHẠM BẢO MẬT HỆ THỐNG", htmlContent);
        }
    }

    @Override
    public void sendCoachingOperatorInvite(String toEmail, String operatorName, String classTitle, Long sessionId) {

    }

    // =========================================================================
    // 4. TEMPLATE ROUTER (Dành cho Async Worker gọi từ Queue)
    // =========================================================================

    @Override
    public void routeAndSendEmail(String toEmail, String notificationType, Map<String, Object> params) {
        if (params == null) params = new HashMap<>();

        try {
            switch (notificationType) {
                case "INVITATION":
                    sendInvitationEmail(toEmail, (String) params.get("token"), (String) params.get("roleName"));
                    break;
                case "NEW_ADMIN_PASSWORD":
                    sendNewAdminPassword(toEmail, (String) params.get("rawPassword"));
                    break;
                case "CLASS_PENDING_ALERT":
                    sendClassPendingAlert(toEmail, (String) params.get("operatorName"), (String) params.get("classTitle"), (String) params.get("reason"));
                    break;
                case "CLASS_STATUS_UPDATE":
                    sendClassStatusUpdate(toEmail, (String) params.get("recipientName"), (String) params.get("classTitle"), (String) params.get("status"), (String) params.get("message"));
                    break;
                case "SUBSTITUTE_INVITE":
                    LocalDateTime startTime = LocalDateTime.parse((String) params.get("startTime"));
                    sendSubstituteInvite(toEmail, (String) params.get("instructorName"), (String) params.get("classTitle"), startTime);
                    break;
                case "WAITLIST_INVITE":
                    LocalDateTime expireTime = LocalDateTime.parse((String) params.get("expireTime"));
                    Long classId = Long.valueOf(params.get("classId").toString());
                    sendWaitlistInvitation(toEmail, (String) params.get("studentName"), (String) params.get("classTitle"), expireTime, classId);
                    break;

                // --- BỔ SUNG LOGIC XỬ LÝ ĐÍNH KÈM BÁO CÁO DISC ---
                case "DISC_REPORT":
                    Long userId = Long.valueOf(params.get("userId").toString());
                    Long resultId = Long.valueOf(params.get("resultId").toString());
                    String recipientName = (String) params.get("recipientName");

                    // 1. Worker Tự động lấy/sinh file PDF
                    byte[] pdfBytes = clientDiscTestService.getReportPdf(userId, resultId);

                    // 2. Build nội dung Email
                    String subject = "KẾT QUẢ BÀI TEST DISC CỦA BẠN - GOALIN PROJECT";
                    String discBody = String.format("""
                        <p>Xin chào <b>%s</b>,</p>
                        <p>Chúc mừng bạn đã hoàn thành bài đánh giá năng lực DISC.</p>
                        <p>Hệ thống gửi bạn báo cáo phân tích chi tiết trong file đính kèm bên dưới. Hãy đọc kỹ để hiểu rõ hơn về tiềm năng của bản thân nhé!</p>
                        <p>Trân trọng,<br/>Đội ngũ GoalIn.</p>
                        """, recipientName);

                    String discHtmlContent = buildEmailLayout(COLOR_INFO, "📄", "Báo cáo DISC", discBody, buildButton("Xem lịch sử Test", frontendUrl + "/disc/history", COLOR_INFO));

                    // 3. Gọi hàm gửi email CÓ ĐÍNH KÈM
                    sendEmailWithAttachment(toEmail, subject, discHtmlContent, "DISC_Report_" + resultId + ".pdf", pdfBytes);
                    break;

                case "SYSTEM": // Case cho các thông báo hệ thống/CRM
                    String title = (String) params.getOrDefault("TITLE", "Thông báo từ GoalIn");
                    String message = (String) params.get("MESSAGE");
                    String name = (String) params.getOrDefault("recipientName", "Bạn");

                    // Build layout đẹp thay vì gửi text thô
                    String html = buildEmailLayout(
                            COLOR_INFO,
                            "📩",
                            title,
                            "<p>Xin chào <b>" + name + "</b>,</p>" + message,
                            buildButton("Xem chi tiết", frontendUrl + "/dashboard", COLOR_INFO)
                    );

                    sendEmail(toEmail, title, html);
                    break;

                default:
                    // Backup nếu không rơi vào case nào
                    String defTitle = (String) params.getOrDefault("TITLE", "Thông báo mới");
                    String defMsg = (String) params.get("MESSAGE");
                    sendEmail(toEmail, defTitle, defMsg);
                    break;
            }
        } catch (Exception e) {
            log.error("Lỗi khi route email template cho type {}: {}", notificationType, e.getMessage());
        }
    }
    @Override
    @Async
    public void sendCertificateEmail(String toEmail, String studentName, String courseName, String pdfUrl) {
        String content = String.format("""
            <p>Xin chào <b>%s</b>,</p>
            <p>Chúc mừng bạn đã hoàn thành xuất sắc khóa học <strong>%s</strong> thuộc hệ thống đào tạo nội bộ.</p>
            <p>Sự nỗ lực của bạn đã được ghi nhận. Dưới đây là Chứng nhận hoàn thành khóa học của bạn.</p>
            """, studentName != null ? studentName : "Học viên", courseName);

        // Nút bấm xịn xò trỏ thẳng về link Cloudinary để họ xem/tải trực tiếp
        String buttonHtml = buildButton("Xem & Tải Chứng Chỉ", pdfUrl, COLOR_SUCCESS);
        
        String html = buildEmailLayout(COLOR_SUCCESS, "🎓", "Chứng chỉ hoàn thành khóa học", content, buttonHtml);
        
        sendEmail(toEmail, "🎓 Chúc mừng! Bạn đã nhận được chứng chỉ khóa học: " + courseName, html);
    }
}