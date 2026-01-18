package org.example.goalinproject.auth.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SocialLoginRequest {

    // Token nhận được từ Google (bắt buộc)
    private String token;

    // Role người dùng muốn đăng ký nếu đây là lần đầu đăng nhập
    // Giá trị: "STUDENT" hoặc "INSTRUCTOR"
    private String role;
}
