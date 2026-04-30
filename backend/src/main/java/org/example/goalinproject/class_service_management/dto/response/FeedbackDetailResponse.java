package org.example.goalinproject.class_service_management.dto.response;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;
import java.util.List;

@Data
@SuperBuilder
public class FeedbackDetailResponse {
    private Long id;            // ✅ Thêm trường này để sửa lỗi .id(r.getId())
    private String studentName; // ✅ Thêm trường này
    private String className;   // ✅ Thêm trường này
    private String formName;
    private LocalDateTime submittedAt;
    private Long targetId;
    private List<AnswerDTO> answers;
    private Double classRating;
    private String classRatingReason;

    @Data
    @SuperBuilder
    public static class AnswerDTO {
        private Long questionId;
        private String questionContent;
        private Double answerRating;// Nội dung câu hỏi
        private String answerValue;     // Câu trả lời (Text hoặc số sao)
        private String questionType;    // Loại câu hỏi
        private String note;
        private Long targetId;
    }
}
