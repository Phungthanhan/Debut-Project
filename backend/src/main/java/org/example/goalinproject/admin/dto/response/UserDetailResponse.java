package org.example.goalinproject.admin.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserDetailResponse {

    @JsonProperty("user_id")
    private Long userId;

    private String email;

    @JsonProperty("full_name")
    private String fullName; // Trong User entity không có, sẽ trả về null

    private String status;   // Sẽ lấy từ Enum UserStatus

    private List<String> roles;

    @JsonProperty("created_at")
    private LocalDateTime createdAt;

    @JsonProperty("last_login_at")
    private LocalDateTime lastLoginAt;
}
