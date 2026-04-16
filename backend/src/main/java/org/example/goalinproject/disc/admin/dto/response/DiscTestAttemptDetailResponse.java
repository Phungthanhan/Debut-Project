package org.example.goalinproject.disc.admin.dto.response;

import lombok.Builder;
import lombok.Data;
import org.example.goalinproject.disc.enums.DiscAttemptStatus;
import org.example.goalinproject.disc.enums.DiscResultLevel;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
@Builder
public class DiscTestAttemptDetailResponse {
    private Long id;

    // Thông tin cơ bản
    private Long userId;
    private String email;
    private Long templateId;
    private String templateTitle;

    private DiscAttemptStatus status;
    private LocalDateTime createdAt;

    // Kết quả tính toán (JSON Map)
    private Map<String, Object> rawScore;
    private Map<String, Object> basicResult;
    private DiscResultLevel resultLevel;

    // Danh sách câu trả lời chi tiết
    private List<DiscAnswerResponse> answers;

    // --- [THÊM MỚI] ĐỂ HIỂN THỊ TAB HOLLAND & SURVEY ---
    private String hollandCode;                // VD: "RIA"
    private List<SurveyDetailDto> surveyDetails;
}