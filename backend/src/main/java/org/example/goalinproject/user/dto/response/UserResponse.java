package org.example.goalinproject.user.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

import java.time.LocalDateTime;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL) // Dòng này quan trọng: Nếu trường nào null thì không trả về trong JSON (giúp JSON gọn đẹp)
public class UserResponse {
    private Long id;
    private String email;
    private String fullName;
    private String avatar;
    private String status;
    private String phone;
    private String discType;
    private Set<String> roles;

    private String authProvider; // "GOOGLE" or "LOCAL"

    // Dành cho Instructor
    private String applicationStatus;

    // Dành cho Student (chứa phone, studentCode...)
    // Để kiểu Object để linh động, hoặc tạo class StudentProfileDTO riêng
    private Object profile;
    private LocalDateTime lastLoginAt;
    private LocalDateTime passwordSetAt;
    private LocalDateTime createdAt;
    private Boolean mustChangePassword;

}