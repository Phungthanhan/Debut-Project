package org.example.goalinproject.common.constant;

public class UserManagementPermissions {
    private UserManagementPermissions() {
    }

    // ================== USER MANAGEMENT ==================
    public static final String USER_VIEW = "USER_VIEW";       // Xem danh sách, chi tiết user
    public static final String USER_CREATE = "USER_CREATE";   // Tạo user mới (nếu có)
    public static final String USER_UPDATE = "USER_UPDATE";   // Cập nhật user (Khóa, mở, sửa thông tin, phân quyền)
    public static final String USER_DELETE = "USER_DELETE";   // Xóa user (nếu hệ thống cho phép)

    // ================== ROLE MANAGEMENT ==================
    public static final String ROLE_VIEW = "ROLE_VIEW";       // Xem danh sách vai trò
    public static final String ROLE_CREATE = "ROLE_CREATE";   // Tạo vai trò mới
    public static final String ROLE_UPDATE = "ROLE_UPDATE";   // Sửa quyền hạn của vai trò
    public static final String ROLE_DELETE = "ROLE_DELETE";   // Xóa vai trò

    // ================== AUDIT & SYSTEM ==================
    public static final String AUDIT_VIEW = "AUDIT_VIEW";     // Xem log hệ thống/user audit

    // ================== ADMIN SPECIFIC ==================
    public static final String ADMIN_MANAGE = "ADMIN_MANAGE";
}
