package org.example.goalinproject.common.constant;

public class CoachingGroupPermissions {

    // =========================================================================
    // 1. QUẢN LÝ THẺ & TỪ ĐIỂN (TAGS) - Controller: AdminTagController
    // =========================================================================
    public static final String COACHING_TAG_VIEW = "COACHING_TAG_VIEW";     // Xem danh sách Tags
    public static final String COACHING_TAG_CREATE = "COACHING_TAG_CREATE"; // Tạo Tag mới
    public static final String COACHING_TAG_UPDATE = "COACHING_TAG_UPDATE"; // Sửa Tag
    public static final String COACHING_TAG_DELETE = "COACHING_TAG_DELETE"; // Xóa Tag

    // =========================================================================
    // 2. QUẢN LÝ SẢN PHẨM: GIÁO TRÌNH & GÓI LỘ TRÌNH (BLUEPRINTS & PATHWAYS)
    // Controllers: AdminBlueprintController, AdminPathwayController
    // =========================================================================
    public static final String COACHING_PRODUCT_VIEW = "COACHING_PRODUCT_VIEW";     // Xem Giáo trình và Gói Lộ trình
    public static final String COACHING_PRODUCT_MANAGE = "COACHING_PRODUCT_MANAGE"; // Tạo/Sửa/Xóa Giáo trình và Gói Lộ trình

    // =========================================================================
    // 3. QUẢN LÝ KHẢO SÁT & LUẬT RẼ NHÁNH (SURVEYS) - Controller: AdminSurveyManagementController
    // =========================================================================
    public static final String COACHING_SURVEY_VIEW = "COACHING_SURVEY_VIEW";       // Xem danh sách và chi tiết khảo sát
    public static final String COACHING_SURVEY_MANAGE = "COACHING_SURVEY_MANAGE";   // Tạo/Sửa/Xóa khảo sát
    public static final String COACHING_MAPPING_MANAGE = "COACHING_MAPPING_MANAGE"; // Cấu hình luật (Rules) gắn thẻ tự động
    // Quyền xem số liệu thống kê tổng quan
    public static final String COACHING_STATISTICS_VIEW = "COACHING_STATISTICS_VIEW";

    // =========================================================================
    // 4. QUẢN LÝ BỂ CHỜ (WAITING POOL) - Controller: AdminPoolController
    // =========================================================================
    public static final String COACHING_POOL_VIEW = "COACHING_POOL_VIEW";     // Xem biểu đồ Heatmap Bể chờ và DS học sinh đang chờ
    public static final String COACHING_POOL_MOVE = "COACHING_POOL_MOVE";     // Chuyển lớp thủ công (Gắp cá từ Bể chờ vào Lớp)

    // =========================================================================
    // 5. QUẢN LÝ LỚP HỌC (CLASS OPERATIONS) - Controller: AdminCoachingGroupController
    // =========================================================================
    public static final String COACHING_CLASS_VIEW = "COACHING_CLASS_VIEW";       // Xem danh sách Lớp, xem DS học sinh trong lớp, xem Log
    public static final String COACHING_CLASS_CREATE = "COACHING_CLASS_CREATE";   // Khởi tạo Lớp mới (Thủ công)
    public static final String COACHING_CLASS_APPROVE = "COACHING_CLASS_APPROVE"; // Duyệt lớp đề xuất (DRAFT -> OPEN)
    public static final String COACHING_CLASS_UPDATE = "COACHING_CLASS_UPDATE";   // Sửa thông tin lớp (Đổi Mentor, đổi giờ, sĩ số)
    public static final String COACHING_CLASS_CANCEL = "COACHING_CLASS_CANCEL";   // Hủy lớp (Đuổi toàn bộ học sinh về Bể chờ)
    public static final String COACHING_CLASS_KICK_STUDENT = "COACHING_CLASS_KICK_STUDENT"; // Đuổi 1 học sinh cụ thể khỏi lớp

    // =========================================================================
    // 6. QUẢN LÝ NHÂN SỰ & PHÂN CÔNG (STAFF) - Controllers: AdminInstructorController, AdminCoachingGroupController
    // =========================================================================
    public static final String COACHING_STAFF_VIEW = "COACHING_STAFF_VIEW";     // Xem danh sách Giảng viên và Nhân viên vận hành (Operator)
    public static final String COACHING_OPERATOR_ASSIGN = "COACHING_OPERATOR_ASSIGN"; // Quyền phân công Operator cho lớp

    // =========================================================================
    // 7. QUẢN LÝ TÀI CHÍNH (FINANCE) - Controller: AdminWalletController
    // =========================================================================
    public static final String COACHING_FINANCE_VIEW = "COACHING_FINANCE_VIEW";       // Xem danh sách yêu cầu rút tiền
    public static final String COACHING_FINANCE_MANAGE = "COACHING_FINANCE_MANAGE";   // Duyệt hoặc Từ chối yêu cầu rút tiền

    public static final String COACHING_REFUND_RULE_VIEW = "COACHING_REFUND_RULE_VIEW";
    public static final String COACHING_REFUND_RULE_MANAGE = "COACHING_REFUND_RULE_MANAGE";
    public static final String COACHING_FINANCE_APPROVE_HIGH_VALUE = "COACHING_FINANCE_APPROVE_HIGH_VALUE";

    // 🔥 QUYỀN MỚI: Quyền trực tiếp duyệt xuất quỹ chuyển tiền (Dành cho Maker/Checker)
    public static final String FINANCE_APPROVE = "FINANCE_APPROVE";
}