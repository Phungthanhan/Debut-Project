package org.example.goalinproject.common.exception;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ErrorCode {
    // === SYSTEM ERRORS ===
    UNCATEGORIZED_EXCEPTION(9999, "Lỗi hệ thống chưa xác định", HttpStatus.INTERNAL_SERVER_ERROR),

    // === AUTHENTICATION & TOKEN ===
    UNAUTHENTICATED(1002, "Unauthenticated", HttpStatus.UNAUTHORIZED),      // 401
    UNAUTHORIZED(401, "Unauthorized", HttpStatus.UNAUTHORIZED),             // Generic 401
    NO_PERMISSION(403, "Access Denied", HttpStatus.FORBIDDEN),              // Generic 403
    PERMISSION_DENIED(403, "Permission Denied", HttpStatus.FORBIDDEN),      // Specific 403
    INVALID_TOKEN(1004, "Token không hợp lệ hoặc đã hết hạn", HttpStatus.BAD_REQUEST),

    // === USER ACCOUNT ===
    USER_NOT_EXISTED(1001, "User not existed", HttpStatus.NOT_FOUND),       // Ưu tiên dùng mã 1001
    USER_LOCKED(1003, "User has been suspended", HttpStatus.FORBIDDEN),
    EMAIL_EXISTED(409, "Email Already Exists", HttpStatus.CONFLICT),
    PASSWORD_INCORRECT(1005, "Mật khẩu cũ không chính xác", HttpStatus.BAD_REQUEST),
    PASSWORD_EXISTED(1006, "Mật khẩu mới không được trùng với mật khẩu cũ", HttpStatus.BAD_REQUEST),
    STATUS_INVALID(400, "Invalid Status", HttpStatus.BAD_REQUEST),

    // === ACTION & PERMISSION ===
    ACTION_NOT_ALLOWED(409, "Forbidden Action", HttpStatus.CONFLICT),
    SELF_ACTION_NOT_ALLOWED(400, "Cannot perform this action on yourself", HttpStatus.BAD_REQUEST),

    // === ROLE & ADMIN ===
    ROLE_NOT_FOUND(500, "Role Not Found", HttpStatus.INTERNAL_SERVER_ERROR),
    ROLE_NOT_EXISTED(400, "Invalid Role", HttpStatus.BAD_REQUEST),
    ROLE_CONFLICT(409, "Role Conflict", HttpStatus.CONFLICT),
    NOT_AN_ADMIN(400, "User is not an Office Admin", HttpStatus.BAD_REQUEST),
    SUPER_ADMIN_IMMUTABLE(403, "Cannot change role of a Super Admin", HttpStatus.FORBIDDEN),

    // === DISC TEST (NEW) ===
    DISC_TEST_EXISTED(1007, "Mã bài test đã tồn tại", HttpStatus.BAD_REQUEST),
    DISC_TEST_NOT_FOUND(1008, "Bài test không tồn tại", HttpStatus.NOT_FOUND),
    DISC_QUESTION_NOT_FOUND(1009, "Câu hỏi không tồn tại", HttpStatus.NOT_FOUND),
    INVALID_DISC_STRUCTURE(1010, "Cấu trúc bài test không đúng", HttpStatus.BAD_REQUEST),
    DISC_OPTION_LIMIT_EXCEEDED(1011, "Câu hỏi đã có đủ 4 đáp án (DISC), không thể thêm nữa", HttpStatus.BAD_REQUEST),
    DISC_FACTOR_DUPLICATED(1012, "Nhóm tính cách này đã tồn tại trong câu hỏi", HttpStatus.BAD_REQUEST),
    DISC_OPTION_NOT_FOUND(1013, "Lựa chọn (Option) không tồn tại", HttpStatus.NOT_FOUND),
    DISC_RULE_NOT_FOUND(1014, "Quy tắc chấm điểm không tồn tại", HttpStatus.NOT_FOUND),
    ATTEMPT_NOT_FOUND(1015, "Attempt không tồn tại", HttpStatus.NOT_FOUND),
    DISC_NOT_PRIVATE(1016, "DISC not private", HttpStatus.BAD_REQUEST),
    DISC_CODE_EXISTED(1017, "Mã bài test đã tồn tại", HttpStatus.BAD_REQUEST), // Thêm dòng này
    DISC_QUESTION_INVALID(1018, "Câu hỏi không tồn tại", HttpStatus.BAD_REQUEST),
    RULE_NOT_FOUND(1019, "Rule không tồn tại", HttpStatus.BAD_REQUEST),
    RULE_INVALID_TEMPLATE(1020, "Rule không tồn tại trong template", HttpStatus.BAD_REQUEST),
    REPORT_NOT_READY(1022, "Report chưa published", HttpStatus.BAD_REQUEST),
    REPORT_NOT_FOUND(1023, "Không tìm thấy report", HttpStatus.BAD_REQUEST),
    DISC_TEST_NOT_PENDING(1024, "Không tìm thấy bai test pending", HttpStatus.BAD_REQUEST),
    DISC_ACTION_NOT_ALLOWED(1025, "Ban khong co quyen update status", HttpStatus.BAD_REQUEST),
    INVALID_OTP(1001, "Mã OTP không chính xác hoặc đã hết hạn", HttpStatus.BAD_REQUEST),

    //enrollment
    RESOURCE_NOT_FOUND(1044, "Không tìm thấy dữ liệu yêu cầu.", HttpStatus.NOT_FOUND),
    CLASS_IS_FULL(1045, "Lớp học đã hết chỗ.", HttpStatus.BAD_REQUEST),
    CLASS_NOT_FOUND(1048, "Không tìm thấy thông tin lớp học", HttpStatus.BAD_REQUEST),
    ALREADY_ENROLLED(1046, "Bạn đã đăng ký lớp học này rồi.", HttpStatus.BAD_REQUEST),
    INVALID_VOUCHER(1047, "Mã giảm giá không hợp lệ.", HttpStatus.BAD_REQUEST),
    CANNOT_CANCEL(1007, "Cannot cancel booking (Already completed or invalid status)", HttpStatus.BAD_REQUEST),
    ACCESS_DENIED(1008, "Access denied", HttpStatus.FORBIDDEN),
    INVALID_REQUEST(1002, "Invalid request parameters", HttpStatus.BAD_REQUEST),
    TOO_MANY_REQUESTS(1029, "Bạn thao tác quá nhanh, vui lòng thử lại sau 3 giây.", HttpStatus.TOO_MANY_REQUESTS),
    REFERRAL_PROGRAM_DISABLED(1090, "Chương trình giới thiệu hiện đang tạm khóa.", HttpStatus.FORBIDDEN),
    INVALID_PAYMENT_METHOD(1059, "Phương thức thanh toán không hợp lệ hoặc không được hỗ trợ", HttpStatus.BAD_REQUEST),
    // Thêm vào Enum ErrorCode
    SYSTEM_ERROR(9999, "Lỗi hệ thống không xác định", HttpStatus.INTERNAL_SERVER_ERROR),
    INVALID_RECOVERY_KEY(8001, "Mã phục hồi không chính xác hoặc đã hết hạn", HttpStatus.BAD_REQUEST),
    VOUCHER_NOT_FOUND(1050, "Mã giảm giá không tồn tại hoặc chưa được kích hoạt", HttpStatus.NOT_FOUND),
    VOUCHER_EXPIRED(1051, "Mã giảm giá đã hết hạn sử dụng", HttpStatus.BAD_REQUEST),
    VOUCHER_OUT_OF_STOCK(1052, "Mã giảm giá đã hết lượt sử dụng", HttpStatus.BAD_REQUEST),
    VOUCHER_ALREADY_USED(1053, "Bạn đã sử dụng mã giảm giá này rồi", HttpStatus.BAD_REQUEST),
    ORDER_VALUE_NOT_MET(1054, "Đơn hàng chưa đạt giá trị tối thiểu để áp dụng mã này", HttpStatus.BAD_REQUEST),
    VOUCHER_NOT_APPLICABLE(1055, "Mã giảm giá không áp dụng cho dịch vụ này", HttpStatus.BAD_REQUEST),
    PAYMENT_ALREADY_PROCESSED(1056, "Giao dịch đã hoàn thành", HttpStatus.BAD_REQUEST),
    TRANSACTION_NOT_FOUND(1057, "Không tìm thấy giao dịch", HttpStatus.BAD_REQUEST),
    ALREADY_IN_WAITLIST(1058, "Đã ở trong waitlist", HttpStatus.BAD_REQUEST),
    ;

    private final int code;
    private final String message;
    private final HttpStatus statusCode;

    ErrorCode(int code, String message, HttpStatus statusCode) {
        this.code = code;
        this.message = message;
        this.statusCode = statusCode;
    }
}