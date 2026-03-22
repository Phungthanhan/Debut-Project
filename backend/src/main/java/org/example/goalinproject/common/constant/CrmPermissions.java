package org.example.goalinproject.common.constant;

public class CrmPermissions {
    // 1. QUẢN LÝ CẤU HÌNH (ADMIN)
    public static final String CRM_CONFIG_VIEW = "CRM_CONFIG_VIEW";     // Xem cấu hình
    public static final String CRM_CONFIG_UPDATE = "CRM_CONFIG_UPDATE"; // Sửa cấu hình

    // 2. QUẢN LÝ LEAD (GIẢNG VIÊN & SALE)
    public static final String CRM_LEAD_CREATE = "CRM_LEAD_CREATE";     // Giảng viên: Tạo Lead
    public static final String CRM_LEAD_VIEW = "CRM_LEAD_VIEW";         // Sale/Admin: Xem Lead
    public static final String CRM_LEAD_UPDATE = "CRM_LEAD_UPDATE";     // Hệ thống/Sale: Sửa thông tin, tính lại điểm
    public static final String CRM_LEAD_CONVERT = "CRM_LEAD_CONVERT";   // Sale: Chốt đơn
    // 4. MARKETING AUTOMATION (ADMIN/MARKETING)
    public static final String CRM_TEMPLATE_CREATE = "CRM_TEMPLATE_CREATE"; // Tạo Mẫu Email/SMS
    public static final String CRM_TEMPLATE_VIEW = "CRM_TEMPLATE_VIEW";     // Xem danh sách Mẫu
    public static final String CRM_CAMPAIGN_SEND = "CRM_CAMPAIGN_SEND";     // Gửi chiến dịch hàng loạt
    public static final String CRM_WORKFLOW_CREATE = "CRM_WORKFLOW_CREATE"; // Tạo kịch bản tự động hóa
    // QUYỀN CHO QUẢN LÝ TAG
    public static final String CRM_TAG_VIEW = "CRM_TAG_VIEW";     // Quyền xem danh sách Tag
    public static final String CRM_TAG_CREATE = "CRM_TAG_CREATE"; // Quyền tạo Tag mới
    public static final String CRM_TAG_UPDATE = "CRM_TAG_UPDATE"; // Quyền sửa Tag
    public static final String CRM_TAG_DELETE = "CRM_TAG_DELETE"; // Quyền xóa/ẩn Tag
    // 3. QUẢN LÝ ĐỘI NGŨ SALE (ADMIN) 🌟 MỚI THÊM
    public static final String CRM_SALE_VIEW = "CRM_SALE_VIEW";         // Quyền xem danh sách hiệu suất Sale
    public static final String CRM_SALE_UPDATE = "CRM_SALE_UPDATE";     // Quyền Bật/Tắt nhận khách tự động
    public static final String CRM_LEAD_RECEIVE = "CRM_LEAD_RECEIVE";   // Quyền định danh (Ai có quyền này mới là Sale)
}