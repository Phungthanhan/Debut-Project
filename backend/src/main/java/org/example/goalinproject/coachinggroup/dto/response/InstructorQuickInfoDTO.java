package org.example.goalinproject.coachinggroup.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class InstructorQuickInfoDTO {
    private Long userId;        // Dùng ID này để gán vào lớp
    private String fullName;
    private String email;
    private String avatar;
    private String expertise;   // Chuyên môn
}
