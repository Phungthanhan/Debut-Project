package org.example.goalinproject.common.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {

    @Builder.Default
    private int code = 1000; // Mặc định 1000 là Thành công

    private String message;

    private T result;

    // 🔥 THÊM CÁC HÀM STATIC NÀY ĐỂ FIX LỖI "Cannot resolve method"

    // 1. Hàm trả về thành công kèm dữ liệu (Get List, Detail...)
    public static <T> ApiResponse<T> success(T result) {
        return ApiResponse.<T>builder()
                .code(1000)
                .message("Success")
                .result(result)
                .build();
    }
    // Hàm trả về thành công kèm dữ liệu (2 biến )
    public static <T> ApiResponse<T> success(T result, String message) {
        return ApiResponse.<T>builder()
                .code(1000)
                .message(message)
                .result(result)
                .build();
    }

    // 2. Hàm trả về thành công chỉ kèm message (Delete, Cancel...)
    public static <T> ApiResponse<T> success(String message) {
        return ApiResponse.<T>builder()
                .code(1000)
                .message(message)
                .build();
    }


    // 3. Hàm trả về khi tạo mới thành công (Create Booking...)
    public static <T> ApiResponse<T> created(T result) {
        return ApiResponse.<T>builder()
                .code(1000) // Hoặc 1001 nếu muốn phân biệt Created
                .message("Created successfully")
                .result(result)
                .build();
    }

    // 4. Hàm trả về khi tạo mới chỉ cần message
    public static <T> ApiResponse<T> created(String message) {
        return ApiResponse.<T>builder()
                .code(1000)
                .message(message)
                .build();
    }

}