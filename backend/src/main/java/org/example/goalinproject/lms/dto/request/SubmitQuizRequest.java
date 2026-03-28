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

        @JsonProperty("selected_option_id")
        private Long selectedOptionId;
    }
}
