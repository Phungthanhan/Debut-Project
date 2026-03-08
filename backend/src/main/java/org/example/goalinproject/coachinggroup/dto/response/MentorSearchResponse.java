package org.example.goalinproject.coachinggroup.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class MentorSearchResponse {
    private Long userId;          // ID của User (để lưu vào bảng Class)
    private Long instructorId;    // ID của Profile (nếu cần)
    private String fullName;
    private String email;
    private String avatar;
    private String expertise;     // Chuyên môn (để Admin dễ chọn)
}
