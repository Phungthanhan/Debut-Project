package org.example.goalinproject.common.notification.enums;

import lombok.Getter;

@Getter
public enum NotificationType {
    // Cấu trúc: TÊN_ENUM(Brevo_Template_ID, Mô_tả)

    // Nếu ID = 0 hoặc null -> Sẽ gửi email dạng text thường (fallback)
    SYSTEM(0L, "Thông báo hệ thống"),

    // Ví dụ: Trên Brevo bạn tạo mẫu "Lịch học", nó cấp ID là 101
    LEARNING(101L, "Nhắc lịch học"),

    // Ví dụ: Mẫu "Thanh toán thành công", ID là 102
    PAYMENT(102L, "Thông báo thanh toán"),

    // Ví dụ: Mẫu "Thảo luận", ID là 103
    DISC(103L, "Thảo luận mới");

    // --- MỞ RỘNG SAU NÀY ---
    // Khi có module mới, bạn chỉ cần thêm dòng vào đây:
    // NEW_WORKSHOP(205L, "Thông báo Workshop"),
    // ORDER_CONFIRM(301L, "Xác nhận đơn hàng"),

    private final Long templateId;
    private final String description;

    NotificationType(Long templateId, String description) {
        this.templateId = templateId;
        this.description = description;
    }
}