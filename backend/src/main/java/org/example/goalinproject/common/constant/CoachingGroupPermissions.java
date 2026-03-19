package org.example.goalinproject.common.constant;

public class CoachingGroupPermissions {

    // =========================================================================
    // 1. MODULE QUẢN LÝ THẺ (TAGS)
    // =========================================================================
    public static final String COACHING_TAG_VIEW = "COACHING_TAG_VIEW";     // Xem danh sách Tags
    public static final String COACHING_TAG_CREATE = "COACHING_TAG_CREATE"; // Tạo Tag mới
    public static final String COACHING_TAG_UPDATE = "COACHING_TAG_UPDATE"; // Sửa Tag
    public static final String COACHING_TAG_DELETE = "COACHING_TAG_DELETE"; // Xóa Tag

    // =========================================================================
    // 2. MODULE LỘ TRÌNH & LỚP HỌC (BLUEPRINTS & CLASSES)
    // =========================================================================
    public static final String COACHING_BLUEPRINT_VIEW = "COACHING_BLUEPRINT_VIEW";     // Xem danh sách Lộ trình
    public static final String COACHING_BLUEPRINT_CREATE = "COACHING_BLUEPRINT_CREATE"; // Tạo Lộ trình mới
    public static final String COACHING_BLUEPRINT_UPDATE = "COACHING_BLUEPRINT_UPDATE"; // Cập nhật Lộ trình
    public static final String COACHING_BLUEPRINT_MANAGE_TAGS = "COACHING_BLUEPRINT_MANAGE_TAGS"; // Gắn thẻ điều kiện cho lớp
    public static final String COACHING_POOL_MANAGE = "COACHING_POOL_MANAGE";           // Quyền ghép lớp (Từ Bể chờ -> Matched)

    // =========================================================================
    // 3. MODULE KHẢO SÁT ĐỘNG (DYNAMIC SURVEYS)
    // =========================================================================
    public static final String COACHING_SURVEY_VIEW = "COACHING_SURVEY_VIEW";     // Xem Khảo sát
    public static final String COACHING_SURVEY_MANAGE = "COACHING_SURVEY_MANAGE"; // Tạo/Sửa Khảo sát & Câu hỏi
    public static final String COACHING_MAPPING_MANAGE = "COACHING_MAPPING_MANAGE"; // Cấu hình luật (Mapping) gắn thẻ tự động

    // =========================================================================
    // 4. MODULE TÀI CHÍNH & VÍ (FINANCE & WALLET)
    // =========================================================================
    public static final String COACHING_FINANCE_VIEW = "COACHING_FINANCE_VIEW";     // Xem báo cáo doanh thu/hoàn tiền
    public static final String COACHING_REFUND_MANAGE = "COACHING_REFUND_MANAGE";   // Cấu hình bảng luật Refund (%, thời gian)
}
