package org.example.goalinproject.common.constant;

public class GroupCoachingPermissions {

    // 1. QUẢN LÝ YÊU CẦU (REQUEST / WAITING POOL)
    public static final String GROUP_COACHING_REQUEST_VIEW   = "GROUP_COACHING_REQUEST_VIEW";   // Xem danh sách chờ
    public static final String GROUP_COACHING_REQUEST_UPDATE = "GROUP_COACHING_REQUEST_UPDATE"; // Sửa trạng thái (VD: Duyệt thủ công)
    public static final String GROUP_COACHING_REQUEST_DELETE = "GROUP_COACHING_REQUEST_DELETE"; // Xóa yêu cầu rác

    // 2. QUẢN LÝ XẾP LỚP (MATCHING)
    public static final String GROUP_COACHING_MATCH_CREATE   = "GROUP_COACHING_MATCH_CREATE";   // Chạy thuật toán xếp lớp
    public static final String GROUP_COACHING_MATCH_CONFIRM  = "GROUP_COACHING_MATCH_CONFIRM";  // Chốt lớp

    // 3. QUẢN LÝ LỚP HỌC (CLASS)
    public static final String GROUP_COACHING_CLASS_VIEW     = "GROUP_COACHING_CLASS_VIEW";     // Xem danh sách lớp
    public static final String GROUP_COACHING_CLASS_UPDATE   = "GROUP_COACHING_CLASS_UPDATE";   // [MỚI] Sửa lớp, thêm học viên
    public static final String GROUP_COACHING_CLASS_CANCEL   = "GROUP_COACHING_CLASS_CANCEL";   // Hủy lớp
}
