package org.example.goalinproject.common.constant;

public class CrmPermissions {
    // =========================================================================
    // 1. MODULE QUẢN LÝ KHÁCH HÀNG (LEADS)
    // =========================================================================
    public static final String CRM_LEAD_VIEW = "CRM_LEAD_VIEW";       // Xem danh sách, chi tiết khách hàng
    public static final String CRM_LEAD_CREATE = "CRM_LEAD_CREATE";   // Thêm mới khách hàng (Thủ công / Quick capture)
    public static final String CRM_LEAD_UPDATE = "CRM_LEAD_UPDATE";   // Cập nhật thông tin, chuyển bước, đánh dấu Won/Lost
    public static final String CRM_LEAD_ASSIGN = "CRM_LEAD_ASSIGN";   // Quyền tự gán hoặc giao Lead
    public static final String CRM_LEAD_IMPORT = "CRM_LEAD_IMPORT";   // Import Excel
    public static final String CRM_LEAD_EXPORT = "CRM_LEAD_EXPORT";   // Export Excel

    // =========================================================================
    // 2. MODULE AO KHÁCH HÀNG (LEAD POOL)
    // =========================================================================
    public static final String CRM_POOL_VIEW = "CRM_POOL_VIEW";             // Xem danh sách Ao
    public static final String CRM_POOL_CLAIM = "CRM_POOL_CLAIM";           // Quyền nhận khách (Sale)
    public static final String CRM_POOL_DISTRIBUTE = "CRM_POOL_DISTRIBUTE"; // Quyền điều phối, chia khách, move pipeline (Leader/Manager)

    // =========================================================================
    // 3. MODULE PIPELINE & KANBAN
    // =========================================================================
    public static final String CRM_PIPELINE_VIEW = "CRM_PIPELINE_VIEW";     // Xem bảng Kanban
    public static final String CRM_PIPELINE_MANAGE = "CRM_PIPELINE_MANAGE"; // Sắp xếp cột, quản lý pipeline

    // =========================================================================
    // 4. MODULE CÔNG VIỆC & NHẬT KÝ (TASKS & ACTIVITIES)
    // =========================================================================
    public static final String CRM_TASK_VIEW = "CRM_TASK_VIEW";
    public static final String CRM_TASK_MANAGE = "CRM_TASK_MANAGE";         // Thêm/Sửa/Done Task
    public static final String CRM_ACTIVITY_VIEW = "CRM_ACTIVITY_VIEW";
    public static final String CRM_ACTIVITY_MANAGE = "CRM_ACTIVITY_MANAGE"; // Thêm/Sửa/Xóa nhật ký (Log)

    // =========================================================================
    // 5. MODULE NHÃN (TAGS)
    // =========================================================================
    public static final String CRM_TAG_VIEW = "CRM_TAG_VIEW";     // Sale dùng để xem và chọn Tag
    public static final String CRM_TAG_MANAGE = "CRM_TAG_MANAGE"; // Admin thêm/sửa/xóa hệ thống Tag

    // =========================================================================
    // 6. MODULE AUTOMATION (Campaign, Segment, Template, Blacklist)
    // =========================================================================
    public static final String CRM_AUTOMATION_VIEW = "CRM_AUTOMATION_VIEW";     // Xem kịch bản, mẫu, phân khúc
    public static final String CRM_AUTOMATION_MANAGE = "CRM_AUTOMATION_MANAGE"; // Tạo/Sửa/Xóa/Chạy Automation

    // =========================================================================
    // 7. MODULE BÁO CÁO & DASHBOARD (ANALYTICS)
    // =========================================================================
    public static final String CRM_DASHBOARD_VIEW = "CRM_DASHBOARD_VIEW"; // Xem Dashboard cá nhân (Sale)
    public static final String CRM_REPORT_VIEW = "CRM_REPORT_VIEW";       // Xem báo cáo tổng quan, Leaderboard, Conversion (Manager)

    // =========================================================================
    // 8. MODULE QUẢN LÝ NHÂN SỰ & KPI & CẤU HÌNH (MANAGER/ADMIN)
    // =========================================================================
    public static final String CRM_MANAGER_STAFF = "CRM_MANAGER_STAFF";     // Quản lý Sale (Mở/Tắt nhận khách, Đổi sức chứa)
    public static final String CRM_MANAGER_KPI = "CRM_MANAGER_KPI";         // Giao KPI, duyệt KPI
    public static final String CRM_SETTING_VIEW = "CRM_SETTING_VIEW";       // Xem danh mục cài đặt
    public static final String CRM_SETTING_MANAGE = "CRM_SETTING_MANAGE";   // Cấu hình Pipeline, Stage, Lost Reason

    // =========================================================================
    // 9. AFFILIATE (CỘNG TÁC VIÊN)
    // =========================================================================
    public static final String CRM_AFFILIATE_ACCESS = "CRM_AFFILIATE_ACCESS"; // Quyền truy cập API của CTV
}