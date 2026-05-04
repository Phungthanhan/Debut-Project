package org.example.goalinproject.coaching_group.enums;

public enum CoachingGroupActivityAction {
    // Vòng đời lớp
    CREATE_CLASS("Khởi tạo lớp"),
    UPDATE_CLASS("Cập nhật thông tin lớp"),
    CANCEL_CLASS("Hủy lớp"),
    OPEN_CLASS("Chính thức mở lớp"),
    COMPLETE_CLASS("Hoàn thành lớp học"),

    // Quản lý học viên
    ADD_STUDENT("Thêm học viên vào lớp"),
    REMOVE_STUDENT("Rút học viên về bể chờ"),

    // Quản lý nhân sự
    ASSIGN_COACH("Phân công/Đổi Giảng viên"),
    ASSIGN_OPERATOR("Phân công CSKH vận hành"),

    // CSKH phản hồi
    OPERATOR_ACCEPT("CSKH chấp nhận vận hành"),
    OPERATOR_REJECT("CSKH từ chối vận hành"),

    // Hệ thống tự động
    AUTO_MATCH("Tự động ghép lớp thành công"),
    FALLBACK_MATCH("Hệ thống nới lỏng ghép lớp");

    private final String description;

    CoachingGroupActivityAction(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
