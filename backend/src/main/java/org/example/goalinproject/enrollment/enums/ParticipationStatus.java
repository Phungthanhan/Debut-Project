package org.example.goalinproject.enrollment.enums;

public enum ParticipationStatus {
    REGISTERED, // Đã đăng ký (chưa học)
    PENDING_PAYMENT,
    STUDYING,   // Đang học
    COMPLETED,  // Đã hoàn thành
    RATED, //Đã đánh giá
    PENDING_RESOLUTION, // 🌟 MỚI: Đang chờ học viên chọn Hoàn tiền hoặc Đổi lớp
    REFUNDED,           // 🌟 MỚI: Đã hoàn tất hoàn tiền
    TRANSFERRED,        // 🌟 MỚI: Đã hoàn tất chuyển lớp
    CANCELLED
}

