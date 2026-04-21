package org.example.goalinproject.common.notification.enums;

import lombok.Getter;
import org.example.goalinproject.common.notification.payload.NotificationPayload;
import org.example.goalinproject.common.notification.payload.NotificationPayloads.*;

@Getter
public enum NotificationType {

    // =========================================================================
    // 1. MODULE: HỆ THỐNG (SYSTEM)
    // =========================================================================
    SYSTEM(6L, "Thông báo hệ thống chung", "HỆ THỐNG", SystemAlertPayload.class),
    SYSTEM_SECURITY_ALERT(6L, "Cảnh báo Bảo mật (Cố tình truy cập trái phép)", "HỆ THỐNG", SystemAlertPayload.class),
    SYSTEM_ERROR_ALERT(6L, "Cảnh báo Sự cố kỹ thuật (Lỗi, Crash)", "HỆ THỐNG", SystemAlertPayload.class),
    SYSTEM_USER_INVITATION(7L, "Lời mời tham gia hệ thống", "HỆ THỐNG", ClassAssignmentPayload.class),

    // =========================================================================
    // 2. MODULE: TÀI KHOẢN (ACCOUNT)
    // =========================================================================
    NEW_ADMIN_PASSWORD(8L, "Cấp tài khoản và mật khẩu Admin mới", "TÀI KHOẢN", CredentialPayload.class),
    AUTH_RESET_PASSWORD(8L, "Yêu cầu khôi phục mật khẩu", "TÀI KHOẢN", SystemAlertPayload.class),
    ADMIN_LOGIN_OTP(8L, "Mã OTP Xác thực Đăng nhập Admin", "TÀI KHOẢN", OtpPayload.class), // 🔥 ĐÃ THÊM
    ADMIN_EXPORT_DATA_OTP(8L, "Mã OTP Xác thực Xuất dữ liệu CRM", "TÀI KHOẢN", OtpPayload.class), // 🔥 ĐÃ THÊM

    // =========================================================================
    // 3. MODULE: LMS (ĐÀO TẠO & LỚP HỌC)
    // =========================================================================
    CLASS_PENDING_ALERT(6L, "Admin: Cảnh báo lớp học chờ duyệt gấp", "LMS", ClassStatusPayload.class),
    LMS_INSTRUCTOR_ASSIGNED(6L, "Giảng viên được phân công lớp", "LMS", ClassAssignmentPayload.class),
    LMS_OPERATOR_ASSIGNED(6L, "Trợ giảng được phân công lớp", "LMS", ClassAssignmentPayload.class),
    LMS_OPERATOR_REMOVED(6L, "Trợ giảng bị gỡ khỏi lớp", "LMS", ClassStatusPayload.class),
    LMS_CLASS_STATUS_UPDATE(6L, "Học viên: Cập nhật trạng thái lớp (Mở/Hủy/Đổi)", "LMS", ClassStatusPayload.class),
    LMS_WAITLIST_INVITATION(7L, "Học viên: Mời vào lớp từ danh sách chờ", "LMS", ClassTimeSensitivePayload.class),
    LMS_SUBSTITUTE_INVITE(7L, "Mời giảng viên dạy thay (SOS)", "LMS", ClassTimeSensitivePayload.class),
    CLASS_RECAP_MESSAGE(6L, "Gửi Recap (Tổng kết buổi học)", "LMS", ClassRecapPayload.class),
    LMS_CERTIFICATE_ISSUED(6L, "Cấp chứng chỉ hoàn thành khóa học", "LMS", CertificatePayload.class),
    DISC_RESULT_REPORT(4L, "Trả kết quả bài Test DISC (Kèm PDF)", "LMS", DiscResultPayload.class),

    // =========================================================================
    // 4. MODULE: COACHING (1-1)
    // =========================================================================
    COACHING_STUDENT_NOTI(6L, "Học viên: Thông báo mở lớp Coaching", "COACHING", ClassStatusPayload.class),
    COACHING_INSTRUCTOR_NOTI(6L, "Giảng viên: Nhận lớp Coaching", "COACHING", ClassAssignmentPayload.class),
    COACHING_OPERATOR_INVITE(7L, "Trợ giảng: Yêu cầu xác nhận hỗ trợ Coaching", "COACHING", ClassAssignmentPayload.class),


    // =========================================================================
    // 5. MODULE: WORKSHOP
    // =========================================================================
    WORKSHOP_OPERATOR_INVITE(7L, "Trợ giảng: Nhận yêu cầu hỗ trợ Workshop", "WORKSHOP", ClassAssignmentPayload.class),
    WORKSHOP_INSTRUCTOR_RESULT(6L, "Giảng viên: Nhận kết quả duyệt Workshop (Pass/Fail)", "WORKSHOP", ClassStatusPayload.class),
    WORKSHOP_ADMIN_ALERT(6L, "Admin: Có đề xuất Workshop mới chờ duyệt", "WORKSHOP", ClassStatusPayload.class),

    // =========================================================================
    // 6. MODULE: TÀI CHÍNH (FINANCE)
    // =========================================================================
    WALLET_WITHDRAWAL_OTP(8L, "Mã OTP Xác nhận Rút tiền", "TÀI CHÍNH", OtpPayload.class),
//    PAYMENT_SUCCESS(6L, "Xác nhận thanh toán thành công", "TÀI CHÍNH", PaymentPayload.class),

    // =========================================================================
    // 7. MODULE: CRM (MARKETING / ĐỐI TÁC)
    // =========================================================================
    REFERRAL_CODE_ISSUED(9L, "Tặng mã giới thiệu (Referral) cho User", "CRM", ReferralPayload.class),
    CRM_SALE_INVITATION_OTP(8L, "Mã OTP Xác nhận tham gia Đội Sale", "CRM", OtpPayload.class), // 🔥 ĐÃ THÊM
    CRM_AUTOMATION(9L, "Gửi email chiến dịch tự do (Custom)", "CRM", CustomCampaignPayload.class);

    private final Long fallbackTemplateId;
    private final String description;
    private final String moduleName;
    private final Class<? extends NotificationPayload> payloadClass;

    NotificationType(Long fallbackTemplateId, String description, String moduleName, Class<? extends NotificationPayload> payloadClass) {
        this.fallbackTemplateId = fallbackTemplateId;
        this.description = description;
        this.moduleName = moduleName;
        this.payloadClass = payloadClass;
    }
}