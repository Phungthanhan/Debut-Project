package org.example.goalinproject.common.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ErrorCode {
    UNCATEGORIZED_EXCEPTION(9999, "Lỗi hệ thống chưa xác định", HttpStatus.INTERNAL_SERVER_ERROR),
    USER_NOT_EXISTED(1001, "User not existed", HttpStatus.NOT_FOUND),      // 404
    UNAUTHENTICATED(1002, "Unauthenticated", HttpStatus.UNAUTHORIZED),     // 401
    USER_LOCKED(1003, "User has been suspended", HttpStatus.FORBIDDEN),    // 403
    INVALID_TOKEN(1004, "Token không hợp lệ hoặc đã hết hạn", HttpStatus.BAD_REQUEST),
    PASSWORD_INCORRECT(1005, "Mật khẩu cũ không chính xác", HttpStatus.BAD_REQUEST),
    PASSWORD_EXISTED(1006, "Mật khẩu mới không được trùng với mật khẩu cũ", HttpStatus.BAD_REQUEST),
    DISC_TEST_EXISTED(1007, "Mã bài test đã tồn tại", HttpStatus.BAD_REQUEST), // Thêm dòng này
    DISC_TEST_NOT_FOUND(1008, "Bài test không tồn tại", HttpStatus.NOT_FOUND),
    ;

    private int code;
    private String message;
    private HttpStatus statusCode;

    ErrorCode(int code, String message, HttpStatus statusCode) {
        this.code = code;
        this.message = message;
        this.statusCode = statusCode;
    }
}
