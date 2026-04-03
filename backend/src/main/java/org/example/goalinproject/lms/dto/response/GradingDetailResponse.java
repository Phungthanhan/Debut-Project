package org.example.goalinproject.lms.dto.response;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class GradingDetailResponse {
    private Long attemptId;
    private Long userId;
    private String userName; // Tên học viên
    private String quizTitle;
    private BigDecimal objectiveScore; // Điểm trắc nghiệm đã chấm tự động
    private LocalDateTime attemptedAt;

    // Danh sách các câu tự luận của bài này
    private List<EssayAnswerDetail> essayAnswers;

    @Data
    @Builder
    public static class EssayAnswerDetail {
        private Long questionId;
        private String questionContent; // Đề bài
        private String sampleAnswer;    // Đáp án mẫu / Tiêu chí chấm (Explanation)
        private String studentAnswer;   // Bài làm của học viên
    }
}