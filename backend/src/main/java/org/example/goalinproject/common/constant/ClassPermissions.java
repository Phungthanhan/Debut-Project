package org.example.goalinproject.common.constant;

public class ClassPermissions {

    // 1. QUẢN LÝ LỚP HỌC (CRUD)
    public static final String CLASS_VIEW   = "CLASS_VIEW";   // Xem danh sách/chi tiết
    public static final String CLASS_CREATE = "CLASS_CREATE"; // Tạo lớp
    public static final String CLASS_UPDATE = "CLASS_UPDATE"; // Sửa lớp
    public static final String CLASS_DELETE = "CLASS_DELETE"; // Xóa lớp
    public static final String CLASS_PUBLISH = "CLASS_PUBLISH"; // Mở lớp
    public static final String CLASS_CONFIRM = "CLASS_CONFIRM"; // Chốt lớp
    public static final String CLASS_CANCEL  = "CLASS_CANCEL";  // Hủy lớp

    // 2. QUẢN LÝ LỊCH HỌC (SCHEDULE)
    public static final String SCHEDULE_CREATE = "SCHEDULE_CREATE";
    public static final String SCHEDULE_UPDATE = "SCHEDULE_UPDATE";
    public static final String SCHEDULE_DELETE = "SCHEDULE_DELETE";

    // 3. OPERATOR (NGƯỜI PHỤ TRÁCH)
    public static final String CLASS_OPERATOR_ASSIGN = "CLASS_OPERATOR_ASSIGN"; // Quyền gán người khác làm Operator
    public static final String CLASS_OPERATOR_ACCEPT = "CLASS_OPERATOR_ACCEPT"; // Quyền nhận lớp (Dành cho chính Operator)
}