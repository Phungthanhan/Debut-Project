package org.example.goalinproject.class_service_management.enums;

public enum ECoachingStatus {
    DRAFT,      // Mới tạo, chưa xếp lịch
    SCHEDULED,  // Đã xếp lịch
    CONFIRMED,  // Đã xác nhận (bởi cả 2 bên hoặc admin chốt)
    COMPLETED,  // Đã diễn ra xong
    CANCELED,    // Đã hủy
    IN_PROGRESS,
    RATED,
    ACTIVE;
}
