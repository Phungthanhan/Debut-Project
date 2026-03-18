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

    // 3. QUẢN LÝ TƯƠNG TÁC (SALE)
    public static final String CRM_ACTIVITY_CREATE = "CRM_ACTIVITY_CREATE"; // Sale: Ghi nhận lịch sử (Call, Note)

    // 4. MARKETING AUTOMATION (ADMIN/MARKETING)
    public static final String CRM_TEMPLATE_CREATE = "CRM_TEMPLATE_CREATE"; // Tạo Mẫu Email/SMS
    public static final String CRM_TEMPLATE_VIEW = "CRM_TEMPLATE_VIEW";     // Xem danh sách Mẫu
    public static final String CRM_CAMPAIGN_SEND = "CRM_CAMPAIGN_SEND";     // Gửi chiến dịch hàng loạt
    public static final String CRM_WORKFLOW_CREATE = "CRM_WORKFLOW_CREATE"; // Tạo kịch bản tự động hóa
}