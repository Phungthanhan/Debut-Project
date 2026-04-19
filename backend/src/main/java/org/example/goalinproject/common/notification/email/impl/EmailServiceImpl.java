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
    // 🔥 THÊM DÒNG NÀY ĐỂ ĐỌC DB
    @Autowired
    private org.example.goalinproject.repository.NotificationTemplateConfigRepository templateConfigRepository;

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
    public void sendEmailWithAttachment(String to, String subject, String body, String fileName, byte[] fileData) {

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

    @Override
    public boolean sendTemplateEmailWithAttachment(String to, Long templateId, Map<String, Object> params, String fileName, byte[] fileData) {
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("sender", Map.of("name", senderName, "email", senderEmail));
        requestBody.put("to", List.of(Map.of("email", to)));
        requestBody.put("templateId", templateId);
        if (params != null && !params.isEmpty()) requestBody.put("params", params);
        if (fileData != null && fileData.length > 0) {
            String base64Content = Base64.getEncoder().encodeToString(fileData);
            requestBody.put("attachment", List.of(Map.of("name", fileName, "content", base64Content)));
        }
        return callBrevoApi(requestBody);
    }

    private boolean callBrevoApi(Map<String, Object> requestBody) {
        try {
            String cleanApiKey = (apiKey != null) ? apiKey.trim() : "";
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("api-key", cleanApiKey);
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(apiUrl, entity, String.class);
            return response.getStatusCode().is2xxSuccessful();
        } catch (org.springframework.web.client.HttpStatusCodeException e) {
            log.error("❌ Lỗi từ Brevo [{}]: {}", e.getStatusCode(), e.getResponseBodyAsString());
            return false;
        } catch (Exception e) {
            log.error("❌ Lỗi RestTemplate: {}", e.getMessage());
            return false;
        }
    }


    // =========================================================================
    // 2. BUSINESS EMAIL METHODS (Ánh xạ chuẩn vào Enum)
    // =========================================================================

    @Override
    @Async
    public void sendInvitationEmail(String toEmail, String token, String roleName) {
        Map<String, Object> params = new HashMap<>();
        params.put("recipientName", "bạn");
        params.put("inviteContent", "Bạn đã được mời tham gia hệ thống GoalIn với vai trò: " + roleName);
        params.put("deadline", "7 ngày kể từ khi nhận email");
        params.put("actionText", "Chấp nhận lời mời");
        params.put("actionUrl", frontendUrl + "/invite/accept?token=" + token);

        sendTemplateEmail(toEmail, NotificationType.INVITATION.getTemplateId(), params);
    }

    @Override
    @Async
    public void sendReferralCodeEmail(String toEmail, String studentName, String referralCode) {
        Map<String, Object> params = new HashMap<>();
        params.put("recipientName", studentName);
        params.put("promoCode", referralCode);
        params.put("promoDescription", "Nhận phần thưởng lên tới 1.000.000 VNĐ khi bạn bè nhập mã giới thiệu độc quyền này của bạn!");
        params.put("actionUrl", frontendUrl + "/referral");

        sendTemplateEmail(toEmail, NotificationType.REFERRAL_CODE.getTemplateId(), params);
    }

    @Override
    public void sendNewAdminPassword(String toEmail, String rawPassword) {
        Map<String, Object> params = new HashMap<>();
        params.put("loginEmail", toEmail);
        params.put("rawPassword", rawPassword);
        params.put("actionUrl", frontendUrl + "/auth/login");

        sendTemplateEmail(toEmail, NotificationType.NEW_ADMIN_PASSWORD.getTemplateId(), params);
    }

    @Override
    public void sendClassPendingAlert(String toEmail, String operatorName, String classTitle, String reason) {
        Map<String, Object> params = new HashMap<>();
        params.put("subjectTitle", "⚠️ Cảnh báo lớp học chờ duyệt");
        params.put("recipientName", operatorName);
        params.put("mainMessage", "Lớp học '" + classTitle + "' đã hết hạn đăng ký nhưng chưa đủ điều kiện. Lý do: " + reason);
        params.put("buttonText", "Vào xử lý ngay");
        params.put("buttonUrl", frontendUrl + "/admin/classes");

        sendTemplateEmail(toEmail, NotificationType.CLASS_PENDING_ALERT.getTemplateId(), params);
    }

    @Override
    public void sendClassStatusUpdate(String toEmail, String recipientName, String classTitle, String status, String message) {
        Map<String, Object> params = new HashMap<>();
        params.put("subjectTitle", "Cập nhật trạng thái lớp học");
        params.put("recipientName", recipientName);
        params.put("mainMessage", "Lớp học '" + classTitle + "' vừa có cập nhật mới: " + message);

        sendTemplateEmail(toEmail, NotificationType.CLASS_STATUS_UPDATE.getTemplateId(), params);
    }

    @Override
    public void sendSubstituteInvite(String toEmail, String instructorName, String classTitle, LocalDateTime startTime) {
        String timeStr = startTime.format(DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy"));

        Map<String, Object> params = new HashMap<>();
        params.put("recipientName", instructorName);
        params.put("inviteContent", "Hệ thống đang cần gấp giảng viên dạy thay cho lớp: " + classTitle);
        params.put("deadline", timeStr);
        params.put("actionText", "Nhận lớp ngay");
        params.put("actionUrl", frontendUrl + "/admin/classes");

        sendTemplateEmail(toEmail, NotificationType.SUBSTITUTE_INVITE.getTemplateId(), params);
    }

    @Override
    public void sendWaitlistInvitation(String toEmail, String studentName, String classTitle, LocalDateTime expireTime, Long classId) {
        String timeStr = expireTime.format(DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy"));

        Map<String, Object> params = new HashMap<>();
        params.put("recipientName", studentName);
        params.put("inviteContent", "Tuyệt vời! Lớp học '" + classTitle + "' mà bạn đang chờ hiện đã có chỗ trống.");
        params.put("deadline", timeStr);
        params.put("actionText", "Thanh toán giữ chỗ");
        params.put("actionUrl", frontendUrl + "/classes/" + classId);

        sendTemplateEmail(toEmail, NotificationType.WAITLIST_INVITE.getTemplateId(), params);
    }

    @Override
    @Async
    public void sendCriticalAlert(String message) {
        String[] recipients = alertEmails.split(",");
        for (String to : recipients) {
            Map<String, Object> params = new HashMap<>();
            params.put("subjectTitle", "🚨 CẢNH BÁO BẢO MẬT HỆ THỐNG");
            params.put("recipientName", "Quản trị viên");
            params.put("mainMessage", "Phát hiện sự cố nghiêm trọng: " + message);
            sendTemplateEmail(to.trim(), NotificationType.CRITICAL_ALERT.getTemplateId(), params);
        }
    }

    // ĐÃ BỔ SUNG LOGIC CHO CÁC HÀM CÒN TRỐNG
    @Override
    public void sendCoachingRoleNotification(String toEmail, String name, String role, String classTitle) {
        Map<String, Object> params = new HashMap<>();
        params.put("subjectTitle", "Phân công vai trò Coaching");
        params.put("recipientName", name);
        params.put("mainMessage", "Bạn đã được phân công đảm nhiệm vai trò: " + role + " trong lớp Coaching: " + classTitle);

        sendTemplateEmail(toEmail, NotificationType.COACHING_ROLE_NOTI.getTemplateId(), params);
    }

    @Override
    public void sendWorkshopOperatorInvite(String toEmail, String operatorName, String classTitle, Long classId) {
        Map<String, Object> params = new HashMap<>();
        params.put("recipientName", operatorName);
        params.put("inviteContent", "Hệ thống muốn gửi lời mời bạn làm Trợ giảng (Operator) cho Workshop: " + classTitle);
        params.put("deadline", "Trước khi Workshop bắt đầu");
        params.put("actionText", "Xác nhận ngay");
        params.put("actionUrl", frontendUrl + "/workshops/" + classId);

        sendTemplateEmail(toEmail, NotificationType.WORKSHOP_OPERATOR_INVITE.getTemplateId(), params);
    }

    @Override
    public void sendCoachingOperatorInvite(String toEmail, String operatorName, String classTitle, Long sessionId) {
        Map<String, Object> params = new HashMap<>();
        params.put("recipientName", operatorName);
        params.put("inviteContent", "Hệ thống gửi lời mời bạn làm Trợ giảng (Operator) cho lớp Coaching: " + classTitle);
        params.put("deadline", "Vui lòng xác nhận sớm");
        params.put("actionText", "Xác nhận ngay");
        params.put("actionUrl", frontendUrl + "/coaching/sessions/" + sessionId);

        sendTemplateEmail(toEmail, NotificationType.COACHING_OPERATOR_INVITE.getTemplateId(), params);
    }

    // =========================================================================
    // 3. TEMPLATE ROUTER (Worker Queue xử lý tại đây)
    // =========================================================================

    @Override
    public void routeAndSendEmail(String toEmail, String notificationType, Map<String, Object> params) {
        if (params == null) params = new HashMap<>();

        try {
            Long templateId = null;

            // 1. Ưu tiên 1: Nếu trong Queue đã ép sẵn ID Template (Dành cho CRM Automation Custom)
            if (params.containsKey("templateId")) {
                templateId = Long.valueOf(params.get("templateId").toString());
            } else {
                // 2. Ưu tiên 2: Truy vấn thẳng vào Database để lấy Template ID linh động
                templateId = templateConfigRepository.findByTypeCode(notificationType)
                        .map(org.example.goalinproject.entity.NotificationTemplateConfig::getBrevoTemplateId)
                        .orElse(null);
            }

            // 3. Fallback an toàn (Nếu rủi ro mất DB hoặc chưa cấu hình)
            if (templateId == null || templateId == 0L) {
                log.warn("⚠️ Không tìm thấy Template ID cho type: {}. Sử dụng Default ID 6.", notificationType);
                templateId = 6L; // Default ID
            }

            // Xử lý riêng cho luồng đính kèm PDF
            if ("DISC_REPORT".equals(notificationType)) {
                Long userId = Long.valueOf(params.get("userId").toString());
                Long resultId = Long.valueOf(params.get("resultId").toString());
                byte[] pdfBytes = clientDiscTestService.getReportPdf(userId, resultId);

                sendTemplateEmailWithAttachment(toEmail, templateId, params, "Ket_Qua_DISC_Goalin.pdf", pdfBytes);
            } else {
                // Ánh xạ từ luồng code cũ (Facade) sang chuẩn mới
                if (params.containsKey("MESSAGE") && !params.containsKey("mainMessage")) {
                    params.put("mainMessage", params.get("MESSAGE"));
                }
                if (params.containsKey("userName") && !params.containsKey("recipientName")) {
                    params.put("recipientName", params.get("userName"));
                }

                params.putIfAbsent("subjectTitle", "Thông báo từ GoalIn");
                params.putIfAbsent("recipientName", "bạn");
                params.putIfAbsent("mainMessage", "Bạn có một thông báo mới.");
                // [THÊM ĐOẠN NÀY ĐỂ BỌC DỮ LIỆU LẠI]
                // 🔥 GIAI ĐOẠN 2: DỊCH SHORTCODE AN TOÀN
                // Map toàn bộ dữ liệu nội bộ thành các biến Tiếng Việt chuẩn (TEN_NGUOI_NHAN, NOI_DUNG...)
                Map<String, Object> finalBrevoParams = org.example.goalinproject.common.notification.utils.SmartTemplateMapper.mapToBrevoShortcodes(params);

                log.info("🔥 [DB ROUTED] Đang gửi Template ID: {} (Loại: {}). Mapped Params: {}", templateId, notificationType, finalBrevoParams);

                // 🔥 GỌI BREVO API VỚI BỘ PARAMS ĐÃ ĐƯỢC "VIỆT HÓA"
                sendTemplateEmail(toEmail, templateId, finalBrevoParams);
            }
        } catch (Exception e) {
            log.error("Lỗi khi route email template cho type {}: {}", notificationType, e.getMessage());
        }
    }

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
    private static final String COLOR_SUCCESS = "#28a745"; // Xanh lá
    private static final String COLOR_INFO    = "#0047AB"; // Xanh dương Goalin
    private static final String COLOR_WARNING = "#E6A23C"; // Vàng cam
    private static final String COLOR_DANGER  = "#d9534f";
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