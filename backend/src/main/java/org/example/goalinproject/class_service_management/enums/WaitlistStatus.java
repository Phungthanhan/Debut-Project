package org.example.goalinproject.class_service_management.enums; // Điều chỉnh package theo project của bạn

public enum WaitlistStatus {
    WAITING,    // Đang xếp hàng chờ
    INVITED,    // Đã được gửi lời mời (chờ thanh toán)
    JOINED,     // Đã thanh toán và vào lớp thành công
    EXPIRED     // Quá hạn thanh toán hoặc bị hủy
}