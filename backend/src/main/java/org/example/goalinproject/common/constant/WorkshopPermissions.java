package org.example.goalinproject.common.constant;

public class WorkshopPermissions {
    // Quyền xem: Dành cho các API lấy dữ liệu (GET)
    public static final String WORKSHOP_VIEW = "WORKSHOP_VIEW";

    // Quyền tạo: Dành cho Instructor để gửi đề xuất, sửa nội dung của chính họ
    public static final String WORKSHOP_CREATE = "WORKSHOP_CREATE";

    // Quyền quản lý: Dành cho Admin/Office Admin (Duyệt, Hủy, Publish, Cấu hình)
    public static final String WORKSHOP_MANAGE = "WORKSHOP_MANAGE";
}
