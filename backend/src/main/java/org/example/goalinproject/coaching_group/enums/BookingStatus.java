package org.example.goalinproject.coaching_group.enums;

public enum BookingStatus {
    PENDING_DEPOSIT, // 1. Vừa tạo lệnh Đặt cọc, đang chờ thanh toán 30% qua VNPAY
    WAITING,         // 2. Đã thanh toán 30% thành công, chính thức nằm trong Bể chờ
    MATCHED,         // 3. Admin/Hệ thống đã gom đủ người, ghép vào Lớp thực tế (Chờ đóng nốt 70%)
    CONFIRMED,       // 4. Đã đóng nốt 70% (bằng Ví hoặc VNPAY), chính thức tham gia Lớp
    CANCELLED,        // 5. Bị hủy (Do không thanh toán cọc, hoặc user/admin chủ động rút khỏi bể chờ)
    PROPOSED_MATCH,
    COMPLETED,
    PENDING_SURVEY
}
