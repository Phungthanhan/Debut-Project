package org.example.goalinproject.auth.dto.response;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {
    private String accessToken;  // Đổi tên token -> accessToken cho rõ
    private String refreshToken; // Thêm dòng này
    private boolean authenticated;
}