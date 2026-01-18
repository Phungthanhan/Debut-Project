package org.example.goalinproject.common.exception;

import org.example.goalinproject.common.response.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(value = AppException.class)
    public ResponseEntity<ApiResponse> handlingAppException(AppException exception) {
        ErrorCode errorCode = exception.getErrorCode();

        ApiResponse apiResponse = new ApiResponse();
        apiResponse.setCode(errorCode.getCode());
        apiResponse.setMessage(errorCode.getMessage());

        // Trả về đúng HTTP Status Code (401, 403, 404...)
        return ResponseEntity
                .status(errorCode.getStatusCode())
                .body(apiResponse);
    }

    @ExceptionHandler(value = RuntimeException.class)
    public ResponseEntity<ApiResponse> handlingRuntimeException(RuntimeException exception) {
        ApiResponse apiResponse = new ApiResponse();

        // Check message để set status code (Cách đơn giản)
        if ("Email đã tồn tại".equals(exception.getMessage())) {
            apiResponse.setCode(1001); // Mã lỗi nghiệp vụ
            apiResponse.setMessage(exception.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT).body(apiResponse); // Trả về 409
        }

        apiResponse.setCode(1001);
        apiResponse.setMessage(exception.getMessage());
        return ResponseEntity.badRequest().body(apiResponse);
    }

    // Xử lý lỗi Validate (@Valid) -> Trả về 400 Bad Request
    @ExceptionHandler(value = MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse> handlingValidation(MethodArgumentNotValidException exception) {
        String enumKey = exception.getFieldError().getDefaultMessage();
        ApiResponse apiResponse = new ApiResponse();
        apiResponse.setCode(1002);
        apiResponse.setMessage(enumKey);
        return ResponseEntity.badRequest().body(apiResponse);
    }
}
