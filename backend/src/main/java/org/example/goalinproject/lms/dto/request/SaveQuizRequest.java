package org.example.goalinproject.lms.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.util.List;

@Data
public class SaveQuizRequest {
    @JsonProperty("pass_score")
    private Integer passScore;

    @JsonProperty("time_limit_minutes")
    private Integer timeLimitMinutes;

    private List<QuestionDto> questions;

    private Integer totalQuestions;
    private List<Long> targetCategoryIds; // Đón mảng từ Vue
    private List<String> targetLevels;    // Đón mảng từ Vue

    @Data
    public static class QuestionDto {
        private String content;
        @JsonProperty("question_type")
        private String questionType;
        private List<OptionDto> options;
    }

    @Data
    public static class OptionDto {
        private String content;
        @JsonProperty("is_correct")
        private Boolean isCorrect;
    }
}
