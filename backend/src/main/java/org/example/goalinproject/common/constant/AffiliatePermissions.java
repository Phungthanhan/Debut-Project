package org.example.goalinproject.common.constant;

public class AffiliatePermissions {

    // 1. QUẢN LÝ CỘNG TÁC VIÊN (AFFILIATE)
    public static final String AFFILIATE_VIEW   = "AFFILIATE_VIEW";   // Xem ds CTV, xem chi tiết
    public static final String AFFILIATE_CREATE = "AFFILIATE_CREATE"; // Tạo tài khoản gốc (F0)
    public static final String AFFILIATE_UPDATE = "AFFILIATE_UPDATE"; // Duyệt KYC, Khóa/Mở khóa tài khoản

    // 2. QUẢN LÝ CẤP BẬC (RANK)
    public static final String AFFILIATE_RANK_VIEW   = "AFFILIATE_RANK_VIEW";
    public static final String AFFILIATE_RANK_UPDATE = "AFFILIATE_RANK_UPDATE";

    // 3. CHÍNH SÁCH HOA HỒNG (COMMISSION POLICY)
    public static final String COMMISSION_POLICY_VIEW   = "COMMISSION_POLICY_VIEW";
    public static final String COMMISSION_POLICY_UPDATE = "COMMISSION_POLICY_UPDATE"; // Thêm/sửa policy và tier

    // 4. SỔ CÁI & DUYỆT CHI (LEDGER & SETTLEMENT)
    public static final String COMMISSION_LEDGER_VIEW = "COMMISSION_LEDGER_VIEW"; // Xem sổ cái giao dịch
    public static final String COMMISSION_SETTLE      = "COMMISSION_SETTLE";      // Quyền của Kế toán: Bấm duyệt trả tiền

    // 5. BÁO CÁO & KPI (ANALYTICS)
    public static final String KPI_VIEW               = "KPI_VIEW";               // Quản lý danh mục KPI
    public static final String MANAGER_DASHBOARD_VIEW = "MANAGER_DASHBOARD_VIEW"; // Xem dashboard tổng của Team

    // 6. ĐÀO TẠO NỘI BỘ & LMS (LMS ADMIN)
    public static final String LMS_COURSE_VIEW       = "LMS_COURSE_VIEW";       // Đã có trong DB
    public static final String LMS_COURSE_UPDATE     = "LMS_COURSE_UPDATE";     // Đã có trong DB
    public static final String LMS_DASHBOARD_VIEW    = "LMS_DASHBOARD_VIEW";    // Mới thêm
    public static final String LMS_ASSIGNMENT_UPDATE = "LMS_ASSIGNMENT_UPDATE"; // Mới thêm
    public static final String LMS_GRADING_UPDATE    = "LMS_GRADING_UPDATE";    // Mới thêm
}
