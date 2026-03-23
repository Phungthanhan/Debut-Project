package org.example.goalinproject.coaching_group.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class InstructorResponse {
    private Long id;          // Lấy ID của bảng instructor_profiles
    private String fullName;  // Tên hiển thị
    private String email;
    private String discType;  // Nhóm tính cách DISC (D, I, S, C)
}
