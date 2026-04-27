package org.example.goalinproject.lms.dto.response;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
public class QuizReviewResponse {

    private Long quizId;
    private String status;         // PENDING, COMPLETED...
    private Boolean isPassed;      // Đậu hay rớt
    private BigDecimal totalScore; // Tổng điểm
    private String expertFeedback; // Lời phê của chuyên gia (Nếu có)

    private List<QuestionReviewDto> questions;

    @Data
    @Builder
    public static class QuestionReviewDto {
        private Long id;
        private String content;
        private String questionType; // SINGLE_CHOICE, MULTIPLE_CHOICE, ESSAY
        private String gradingMode; // 🌟 THÊM DÒNG NÀY

        // Đáp án từ hệ thống (kèm cờ isCorrect để bôi xanh)
        private List<OptionReviewDto> options;

        // Những gì User đã chọn (Để bôi đỏ nếu sai)
        private List<Long> userSelectedOptionIds;

        // Bài làm tự luận của User
        private String userTextAnswer;
    }

    @Data
    @Builder
    public static class OptionReviewDto {
        private Long id;
        private String content;
        private Boolean isCorrect; // Cờ này rất quan trọng để UI bôi màu
    }
}