package org.example.goalinproject.common.notification.enums;

import lombok.Getter;

@Getter
public enum NotificationType {

    // =========================================================================
    // NHÓM 1: THÔNG BÁO CHUNG & CẢNH BÁO (Template ID: 6)
    // Đặc điểm: Thông báo tin tức 1 chiều, có thể có hoặc không có nút bấm.
    // =========================================================================
    SYSTEM(6L, "Thông báo hệ thống"),
    LEARNING(6L, "Nhắc lịch học"),                                 // LUỒNG CŨ
    PAYMENT(6L, "Thông báo yêu cầu thanh toán"),                   // LUỒNG CŨ
    PAYMENT_SUCCESS(6L, "Xác nhận thanh toán thành công"),         // Bổ sung thêm
    DISC(6L, "Thảo luận mới trên diễn đàn/lớp học"),               // LUỒNG CŨ
    CLASS_PENDING_ALERT(6L, "Cảnh báo lớp học chờ duyệt gấp"),
    CLASS_STATUS_UPDATE(6L, "Cập nhật trạng thái lớp học (Mở/Hủy)"),
    COACHING_ROLE_NOTI(6L, "Thông báo phân công vai trò lớp Coaching"),
    CRITICAL_ALERT(6L, "Cảnh báo sự cố hệ thống / Bảo mật"),       // Bổ sung thêm

    // =========================================================================
    // NHÓM 2: THƯ MỜI & YÊU CẦU HÀNH ĐỘNG (Template ID: 7)
    // Đặc điểm: Yêu cầu user bấm vào nút (Action Url) trước 1 thời hạn (Deadline).
    // =========================================================================
    INVITATION(7L, "Lời mời tham gia hệ thống"),
    SUBSTITUTE_INVITE(7L, "Mời giảng viên dạy thay (SOS)"),
    WAITLIST_INVITE(7L, "Mời đăng ký từ danh sách chờ (Waitlist)"),
    COACHING_OPERATOR_INVITE(7L, "Lời mời Trợ giảng lớp Coaching"),
    WORKSHOP_OPERATOR_INVITE(7L, "Lời mời Trợ giảng Workshop"),
    FEEDBACK_REQUEST(7L, "Mời đánh giá chất lượng khóa học"),      // Bổ sung thêm

    // =========================================================================
    // NHÓM 3: TÀI KHOẢN & BẢO MẬT (Template ID: 8)
    // Đặc điểm: Chứa thông tin đăng nhập, thiết kế tối giản, chuyên nghiệp.
    // =========================================================================
    NEW_ADMIN_PASSWORD(8L, "Cấp tài khoản và mật khẩu Admin mới"),

    // =========================================================================
    // NHÓM 4: MARKETING & QUÀ TẶNG (Template ID: 9)
    // Đặc điểm: Dùng nhiều hình ảnh, mã ưu đãi, banner quảng cáo.
    // =========================================================================
    REFERRAL_CODE(9L, "Tặng mã giới thiệu cho học viên"),
    CRM_AUTOMATION(9L, "Gửi email chiến dịch CRM tự động"),        // Cho khách vãng lai (Guest)

    // =========================================================================
    // NHÓM 5: BÁO CÁO ĐẶC THÙ CÓ FILE ĐÍNH KÈM (Template ID: 4)
    // =========================================================================
    DISC_REPORT(4L, "Báo cáo kết quả DISC (Kèm file PDF)");

    private final Long templateId;
    private final String description;

    NotificationType(Long templateId, String description) {
        this.templateId = templateId;
        this.description = description;
    }
}