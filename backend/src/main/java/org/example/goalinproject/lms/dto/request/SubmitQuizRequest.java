package org.example.goalinproject.lms.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import java.util.List;

@Data
public class SubmitQuizRequest {

    @NotEmpty(message = "Danh sách câu trả lời không được để trống")
    private List<AnswerDto> answers;

    @Data
    public static class AnswerDto {
        @JsonProperty("question_id")
        private Long questionId;

        // Dành cho câu hỏi Trắc nghiệm (1 đáp án hoặc Nhiều đáp án)
        @JsonProperty("selected_option_ids")
        private List<Long> selectedOptionIds;

        // 🌟 ĐÃ CHUYỂN VÀO ĐÂY: Dành cho câu hỏi Tự luận (ESSAY)
        @JsonProperty("text_answer")
        private String textAnswer;
    }
    // <-- Dấu ngoặc nhọn đóng của AnswerDto phải nằm ở đây, sau biến textAnswer!
}