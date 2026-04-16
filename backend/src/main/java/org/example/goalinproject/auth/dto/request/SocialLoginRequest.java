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
    private String token;
    // Role người dùng muốn đăng ký nếu đây là lần đầu đăng nhập

    private String role;

    private String invitationToken;

    private String provider;
    private String referralCode;
}
