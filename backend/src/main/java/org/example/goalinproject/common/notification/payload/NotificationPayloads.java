package org.example.goalinproject.common.notification.payload;

import com.fasterxml.jackson.annotation.JsonAnyGetter;

import java.util.List;
import java.util.Map;

public class NotificationPayloads {
    // 1. Dùng cho OTP, Xác thực
    public record OtpPayload(String recipientName, String otpCode) implements NotificationPayload {}
    // 2. Dùng cho Cảnh báo hệ thống, Cấp mật khẩu
    public record SystemAlertPayload(String recipientName, String mainMessage, String targetUrl) implements NotificationPayload {}
    // 3.
    public record CredentialPayload(String recipientName, String email, String password, String loginUrl) implements NotificationPayload {}
    // 4. Dùng cho Cập nhật trạng thái lớp (Mở, Hủy, Pending)
    public record ClassStatusPayload(String recipientName, String classTitle, String statusMessage, String targetUrl) implements NotificationPayload {}
    // 5. Dùng cho Phân công Role (GV, Trợ giảng)
    public record ClassAssignmentPayload(String recipientName, String roleName, String classTitle, String description, String targetUrl) implements NotificationPayload {}
    // 6. Dùng cho Lời mời có thời hạn (Waitlist, Dạy thay)
    public record ClassTimeSensitivePayload(String recipientName, String classTitle, String timeDeadline, String targetUrl) implements NotificationPayload {}

    // 7. Dùng cho Kết quả học tập (Recap, Điểm, DISC)
    public record ClassResultPayload(String recipientName, String classTitle, String resultSummary, String targetUrl) implements NotificationPayload {}

    // 8. Dùng cho Chứng chỉ
    public record CertificatePayload(String recipientName, String courseName, String actionUrl) implements NotificationPayload {}
    // 9. Dùng cho Tài chính
    public record PaymentPayload(String recipientName, String amount, String orderCode, String targetUrl) implements NotificationPayload {}

    // 10. Dùng cho Marketing / CRM
    public record ReferralPayload(String recipientName, String promoCode, String promoDescription, String targetUrl) implements NotificationPayload {}

    // 10. Dùng cho Chiến dịch tự do
    // 10. Dùng cho Chiến dịch tự do
    public record CustomCampaignPayload(Long campaignId, String recipientName, @JsonAnyGetter Map<String, Object> dynamicVariables) implements NotificationPayload {}

    // 12. Dùng cho gửi Recap kèm File đính kèm (CLASS_RECAP_MESSAGE)
    public record ClassRecapPayload(String subjectTitle, String mainMessage, List<?> attachments) implements NotificationPayload {}
    //13
// 13. Dùng cho Kết quả bài Test DISC (Có đính kèm file PDF)
    public record DiscResultPayload(
            String recipientName,
            String dominantType,
            Integer dScore,
            Integer iScore,
            Integer sScore,
            Integer cScore,
            String targetUrl,
            List<?> attachments // 🔥 ĐÃ THÊM: Để Backend nhét cái file PDF (hoặc link Cloudinary của file PDF) vào đây
    ) implements NotificationPayload {}}