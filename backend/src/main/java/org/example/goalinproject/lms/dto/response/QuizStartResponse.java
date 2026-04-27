package org.example.goalinproject.lms.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class QuizStartResponse {
    @JsonProperty("quiz_id")
    private Long quizId;

    @JsonProperty("time_limit")
    private Integer timeLimit;

    private List<QuizStartQuestionResponse> questions;

    // Thêm trường này vào DTO
    private Long remainingSeconds;

}
