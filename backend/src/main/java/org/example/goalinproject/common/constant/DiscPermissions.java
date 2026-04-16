package org.example.goalinproject.common.constant;

public class DiscPermissions {
    // =========================================================================
    // 1. MODULE QUẢN LÝ ĐỀ THI (TEMPLATES)
    // =========================================================================
    // Các quyền cơ bản bạn đã có
    public static final String DISC_TEMPLATE_VIEW = "DISC_TEMPLATE_VIEW";     // Xem danh sách/chi tiết
    public static final String DISC_TEMPLATE_CREATE = "DISC_TEMPLATE_CREATE"; // Tạo mới
    public static final String DISC_TEMPLATE_UPDATE = "DISC_TEMPLATE_UPDATE"; // Sửa thông tin chung
    public static final String DISC_TEMPLATE_DELETE = "DISC_TEMPLATE_DELETE"; // Xóa (Soft delete)

    // [BỔ SUNG] Các quyền nâng cao cho Template
    public static final String DISC_TEMPLATE_CLONE = "DISC_TEMPLATE_CLONE";   // Nhân bản đề thi
    public static final String DISC_TEMPLATE_PUBLISH = "DISC_TEMPLATE_PUBLISH"; // Đổi trạng thái Draft -> Published
    public static final String DISC_TEMPLATE_MANAGE_PRICING = "DISC_TEMPLATE_MANAGE_PRICING"; // Quyền sửa giá & Access Level (Tab D)
    public static final String DISC_TEMPLATE_SHARE = "DISC_TEMPLATE_SHARE";   // Quyền lấy/reset Link chia sẻ (Tab D)

    // =========================================================================
    // 2. MODULE QUẢN LÝ CÂU HỎI (QUESTIONS)
    // =========================================================================
    public static final String DISC_QUESTION_MANAGE = "DISC_QUESTION_MANAGE"; // Quyền chung (Create/Update/Delete)

    //quyền truy cập internal
    public static final String DISC_TEST_INTERNAL_ACCESS = "DISC_TEST_INTERNAL_ACCESS";
    // [BỔ SUNG] Quyền đặc biệt
    public static final String DISC_QUESTION_IMPORT = "DISC_QUESTION_IMPORT"; // Import Excel (Hành động nguy hiểm cần quyền riêng)

    // =========================================================================
    // 3. MODULE CẤU HÌNH ĐIỂM SỐ (SCORING RULES) - [MỚI]
    // =========================================================================
    // Module này trước chưa có, giờ cần thêm
    public static final String DISC_SCORING_VIEW = "DISC_SCORING_VIEW";       // Xem cấu hình điểm
    public static final String DISC_SCORING_MANAGE = "DISC_SCORING_MANAGE";   // Thêm/Sửa/Xóa quy tắc tính điểm
    public static final String DISC_SCORING_ACTIVATE = "DISC_SCORING_ACTIVATE"; // Kích hoạt quy tắc (Chỉ cho phép 1 quy tắc chạy)

    // =========================================================================
    // 4. MODULE QUẢN LÝ KẾT QUẢ THI (ATTEMPTS/RESULTS) - [MỚI]
    // =========================================================================
    // Dành cho Admin xem ai đã làm bài
    public static final String DISC_ATTEMPT_VIEW_LIST = "DISC_ATTEMPT_VIEW_LIST"; // Xem danh sách kết quả (Có filter)
    public static final String DISC_ATTEMPT_VIEW_DETAIL = "DISC_ATTEMPT_VIEW_DETAIL"; // Xem chi tiết bài làm của user

    // Quyền tác động vào kết quả
    public static final String DISC_ATTEMPT_DELETE = "DISC_ATTEMPT_DELETE";   // Xóa kết quả rác
    public static final String DISC_ATTEMPT_UNLOCK = "DISC_ATTEMPT_UNLOCK";   // Mở khóa thủ công (Nâng Basic -> Full không cần thanh toán)

    // =========================================================================
    // 5. MODULE DUYỆT & BIÊN TẬP BÁO CÁO (AI REPORTS) - [QUAN TRỌNG]
    // =========================================================================
    // Quy trình Review Queue (Màn hình 10 & 11)
    public static final String DISC_REPORT_VIEW_QUEUE = "DISC_REPORT_VIEW_QUEUE"; // Truy cập màn hình hàng chờ duyệt
    public static final String DISC_REPORT_VIEW_DETAIL = "DISC_REPORT_VIEW_DETAIL"; // Xem chi tiết báo cáo (Split View)

    // Các hành động biên tập
    public static final String DISC_REPORT_EDIT_DRAFT = "DISC_REPORT_EDIT_DRAFT";   // Sửa nội dung & Lưu nháp
    public static final String DISC_REPORT_REGENERATE = "DISC_REPORT_REGENERATE";   // Bấm nút "AI Viết lại" (Tốn tiền nên cần quyền)
    public static final String DISC_REPORT_PUBLISH = "DISC_REPORT_PUBLISH";         // Bấm nút "Duyệt & Công khai" (Quyền cao nhất của reviewer)

    // =========================================================================
    // 6. THỐNG KÊ & BÁO CÁO (DASHBOARD)
    // =========================================================================
    public static final String DISC_ANALYTICS_VIEW = "DISC_ANALYTICS_VIEW";   // Xem doanh thu, số lượt thi

    public static final String SURVEY_MANAGE = "SURVEY_MANAGE";

    public static final String SURVEY_VIEW = "SURVEY_VIEW";
}
