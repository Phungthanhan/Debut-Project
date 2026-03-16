package org.example.goalinproject.common.notification.enums;

import lombok.Getter;

@Getter
public enum NotificationType {
    // --- CÁC ENUM CŨ CỦA BẠN ---
    SYSTEM(0L, "Thông báo hệ thống"),
    LEARNING(101L, "Nhắc lịch học"),
    PAYMENT(102L, "Thông báo thanh toán"),
    DISC(103L, "Thảo luận mới"),
    DISC_REPORT(0L, "Báo cáo kết quả DISC"),

    // --- CÁC ENUM MỚI BỔ SUNG CHO TEMPLATE ROUTER ---
    // Đặt ID = 0L vì chúng ta đang tự build HTML Layout trong file EmailServiceImpl
    INVITATION(0L, "Lời mời tham gia hệ thống"),
    NEW_ADMIN_PASSWORD(0L, "Cấp mật khẩu Admin mới"),
    CLASS_PENDING_ALERT(0L, "Cảnh báo lớp học chờ duyệt gấp"),
    CLASS_STATUS_UPDATE(0L, "Cập nhật trạng thái lớp học"),
    SUBSTITUTE_INVITE(0L, "Mời dạy thay (SOS)"),
    WAITLIST_INVITE(0L, "Mời đăng ký từ danh sách chờ (Waitlist)"),
    COACHING_ROLE_NOTI(0L, "Thông báo vai trò lớp Coaching"),
    COACHING_OPERATOR_INVITE(0L, "Lời mời Trợ giảng lớp Coaching"),
    WORKSHOP_OPERATOR_INVITE(0L, "Lời mời Trợ giảng Workshop");

    private final Long templateId;
    private final String description;

    NotificationType(Long templateId, String description) {
        this.templateId = templateId;
        this.description = description;
    }
}