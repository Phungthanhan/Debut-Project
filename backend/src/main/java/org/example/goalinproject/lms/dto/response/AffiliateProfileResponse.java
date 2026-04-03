package org.example.goalinproject.lms.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class AffiliateProfileResponse {
    private Long userId;
    private String fullName;
    private String phone;
    private Long currentPathId;
    private String currentPathName; // Tên lộ trình hiện tại để hiển thị ra cái Badge màu xanh
    private Boolean isCompletedIntro;
    private LocalDateTime pathDeadlineAt;
}