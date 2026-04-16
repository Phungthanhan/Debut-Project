package org.example.goalinproject.disc.admin.dto.response;

import lombok.Builder;
import lombok.Data;
import org.example.goalinproject.disc.enums.DiscAttemptStatus;

import java.time.LocalDateTime;

@Data
@Builder
public class DiscTestAttemptResponse {
    private Long id;

    // Thông tin bài Test
    private Long templateId;
    private String templateTitle; // Tên bài test (VD: DISC Tuyển dụng K10)

    // Thông tin User
    private Long userId;
    private String email;       // Email người làm bài
    private String fullName;    // (Optional) Nếu user có tên đầy đủ

    // Trạng thái & Kết quả
    private DiscAttemptStatus status; // DRAFT, SUBMITTED, SCORED
    private String resultLevel;       // none, basic, full
    private String dominantFactor;    // Kết quả chính: D, I, S, C (Lấy từ JSON)

    // Thời gian
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
