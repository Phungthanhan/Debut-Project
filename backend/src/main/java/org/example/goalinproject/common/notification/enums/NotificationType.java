package org.example.goalinproject.common.notification.enums;

import lombok.Getter;
import org.example.goalinproject.common.notification.payload.NotificationPayload;
import org.example.goalinproject.common.notification.payload.NotificationPayloads.*;

@Getter
public enum NotificationType {

    // =========================================================================
    // 1. MODULE: HỆ THỐNG (SYSTEM)
    // =========================================================================
    SYSTEM(16L, "Thông báo hệ thống chung", "HỆ THỐNG", SystemAlertPayload.class),
    SYSTEM_SECURITY_ALERT(17L, "Cảnh báo Bảo mật (Cố tình truy cập trái phép)", "HỆ THỐNG", SystemAlertPayload.class),
    SYSTEM_ERROR_ALERT(18L, "Cảnh báo Sự cố kỹ thuật (Lỗi, Crash)", "HỆ THỐNG", SystemAlertPayload.class),
    SYSTEM_USER_INVITATION(19L, "Lời mời tham gia hệ thống", "HỆ THỐNG", ClassAssignmentPayload.class),

    // =========================================================================
    // 2. MODULE: TÀI KHOẢN (ACCOUNT)
    // =========================================================================
    NEW_ADMIN_PASSWORD(26L, "Cấp tài khoản và mật khẩu Admin mới", "TÀI KHOẢN", CredentialPayload.class),
    AUTH_RESET_PASSWORD(27L, "Yêu cầu khôi phục mật khẩu", "TÀI KHOẢN", SystemAlertPayload.class),
    ADMIN_LOGIN_OTP(28L, "Mã OTP Xác thực Đăng nhập Admin", "TÀI KHOẢN", OtpPayload.class),
    ADMIN_EXPORT_DATA_OTP(29L, "Mã OTP Xác thực Xuất dữ liệu CRM", "TÀI KHOẢN", OtpPayload.class),

    // =========================================================================
    // 3. MODULE: COACHING 1-1
    // =========================================================================
    //COACHING_11_ADMIN_ALERT(L, "Admin: Cảnh báo lớp chờ duyệt", "COACHING 1-1", ClassStatusPayload.class),
    COACHING_11_INSTRUCTOR_ASSIGNED(30L, "Giảng viên: Được phân công", "COACHING 1-1", ClassAssignmentPayload.class),
    COACHING_11_OPERATOR_INVITE(31L, "Trợ giảng: Yêu cầu hỗ trợ", "COACHING 1-1", ClassAssignmentPayload.class),
    //COACHING_11_OPERATOR_REMOVED(L, "Trợ giảng: Bị gỡ khỏi lớp", "COACHING 1-1", ClassStatusPayload.class),
    COACHING_11_STATUS_UPDATE(32L, "Học viên: Cập nhật trạng thái", "COACHING 1-1", ClassStatusPayload.class),
    //COACHING_11_WAITLIST_INVITATION(3L, "Học viên: Mời vào lớp / Thanh toán", "COACHING 1-1", ClassTimeSensitivePayload.class),
    //COACHING_11_SUBSTITUTE_INVITE(L, "Mời dạy thay (SOS)", "COACHING 1-1", ClassTimeSensitivePayload.class),
    COACHING_11_RECAP_MESSAGE(33L, "Gửi Recap buổi học", "COACHING 1-1", ClassRecapPayload.class),

    // =========================================================================
    // 4. MODULE: COACHING GROUP
    // =========================================================================
    //COACHING_GROUP_ADMIN_ALERT(L, "Admin: Cảnh báo lớp chờ duyệt", "COACHING GROUP", ClassStatusPayload.class),
    COACHING_GROUP_INSTRUCTOR_ASSIGNED(30L, "Giảng viên: Được phân công", "COACHING GROUP", ClassAssignmentPayload.class),
    COACHING_GROUP_OPERATOR_INVITE(31L, "Trợ giảng: Yêu cầu hỗ trợ", "COACHING GROUP", ClassAssignmentPayload.class),
    //COACHING_GROUP_OPERATOR_REMOVED(L, "Trợ giảng: Bị gỡ khỏi lớp", "COACHING GROUP", ClassStatusPayload.class),
    COACHING_GROUP_STATUS_UPDATE(32L, "Học viên: Cập nhật trạng thái", "COACHING GROUP", ClassStatusPayload.class),
    COACHING_GROUP_WAITLIST_INVITATION(34L, "Học viên: Mời vào lớp / Thanh toán", "COACHING GROUP", ClassTimeSensitivePayload.class),
    //COACHING_GROUP_SUBSTITUTE_INVITE(L, "Mời dạy thay (SOS)", "COACHING GROUP", ClassTimeSensitivePayload.class),
    COACHING_GROUP_RECAP_MESSAGE(33L, "Gửi Recap buổi học", "COACHING GROUP", ClassRecapPayload.class),

    // =========================================================================
    // 5. MODULE: LỚP PUBLIC
    // =========================================================================
    //PUBLIC_CLASS_ADMIN_ALERT(L, "Admin: Cảnh báo lớp chờ duyệt", "LỚP PUBLIC", ClassStatusPayload.class),
    //PUBLIC_CLASS_INSTRUCTOR_ASSIGNED(L, "Giảng viên: Được phân công", "LỚP PUBLIC", ClassAssignmentPayload.class),
    //PUBLIC_CLASS_OPERATOR_INVITE(L, "Trợ giảng: Yêu cầu hỗ trợ", "LỚP PUBLIC", ClassAssignmentPayload.class),
    //PUBLIC_CLASS_OPERATOR_REMOVED(L, "Trợ giảng: Bị gỡ khỏi lớp", "LỚP PUBLIC", ClassStatusPayload.class),
    //PUBLIC_CLASS_STATUS_UPDATE(L, "Học viên: Cập nhật trạng thái", "LỚP PUBLIC", ClassStatusPayload.class),
    //PUBLIC_CLASS_WAITLIST_INVITATION(L, "Học viên: Mời vào lớp / Thanh toán", "LỚP PUBLIC", ClassTimeSensitivePayload.class),
    //PUBLIC_CLASS_SUBSTITUTE_INVITE(L, "Mời dạy thay (SOS)", "LỚP PUBLIC", ClassTimeSensitivePayload.class),
    PUBLIC_CLASS_RECAP_MESSAGE(33L, "Gửi Recap buổi học", "LỚP PUBLIC", ClassRecapPayload.class),
    //PUBLIC_CLASS_CERTIFICATE_ISSUED(L, "Cấp chứng chỉ hoàn thành", "LỚP PUBLIC", CertificatePayload.class),

    // =========================================================================
    // 6. MODULE: WORKSHOP
    // =========================================================================
    WORKSHOP_ADMIN_ALERT(35L, "Admin: Trạng thái đề xuất workshop ", "WORKSHOP", ClassStatusPayload.class),
    WORKSHOP_INSTRUCTOR_RESULT(36L, "Giảng viên: Kết quả đề xuất workshop", "WORKSHOP", ClassStatusPayload.class),
    WORKSHOP_INSTRUCTOR_ASSIGNED(30L, "Giảng viên: Được phân công", "WORKSHOP", ClassAssignmentPayload.class),
    WORKSHOP_OPERATOR_INVITE(31L, "Trợ giảng: Yêu cầu hỗ trợ", "WORKSHOP", ClassAssignmentPayload.class),
    //WORKSHOP_OPERATOR_REMOVED(L, "Trợ giảng: Bị gỡ khỏi lớp", "WORKSHOP", ClassStatusPayload.class),
    WORKSHOP_STATUS_UPDATE(32L, "Học viên: Cập nhật trạng thái", "WORKSHOP", ClassStatusPayload.class),
    //WORKSHOP_WAITLIST_INVITATION(L, "Học viên: Mời vào lớp / Thanh toán", "WORKSHOP", ClassTimeSensitivePayload.class),
    //WORKSHOP_SUBSTITUTE_INVITE(L, "Mời dạy thay (SOS)", "WORKSHOP", ClassTimeSensitivePayload.class),
    //WORKSHOP_RECAP_MESSAGE(L, "Gửi Recap buổi học", "WORKSHOP", ClassRecapPayload.class),
    //WORKSHOP_CERTIFICATE_ISSUED(L, "Cấp chứng chỉ hoàn thành", "WORKSHOP", CertificatePayload.class),

    // =========================================================================
    // 7. MODULE: DISC
    // =========================================================================
    DISC_RESULT_REPORT(37L, "Trả kết quả bài Test DISC (Kèm PDF)", "DISC", DiscResultPayload.class),

    // =========================================================================
    // 8. MODULE: TÀI CHÍNH (FINANCE)
    // =========================================================================
    WALLET_WITHDRAWAL_OTP(38L, "Mã OTP Xác nhận Rút tiền", "TÀI CHÍNH", OtpPayload.class),

    // =========================================================================
    // 9. MODULE: CRM (MARKETING / ĐỐI TÁC)
    // =========================================================================
    REFERRAL_CODE_ISSUED(39L, "Mã giới thiệu (Referral) cho User", "CRM", ReferralPayload.class),
    CRM_SALE_INVITATION_OTP(40L, "Mã OTP Xác nhận tham gia Đội Sale", "CRM", OtpPayload.class);

    // CRM_AUTOMATION(L, "Gửi email chiến dịch tự do (Custom)", "CRM", CustomCampaignPayload.class);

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