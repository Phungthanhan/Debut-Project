package org.example.goalinproject.lms.dto.response;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class QuestionBankResponse {
    private Long id;
    private String content;
    private String questionType;
    private String level;
    private Long categoryId;

    // 🌟 ĐÃ THÊM: Dành cho phần Giải thích / Đáp án mẫu tự luận
    private String explanation;

    // 🌟 ĐÃ THÊM: Dành cho chế độ chấm (AUTO / MANUAL) của câu Tự luận
    private String gradingMode;

    private List<QuizOptionResponse> options;
}