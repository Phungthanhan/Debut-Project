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

    // 🌟 THÊM DÒNG NÀY:
    @JsonProperty("total_questions")
    private Integer totalQuestions;

    // 🌟 THÊM DÒNG NÀY:
    @JsonProperty("target_category_ids")
    private List<Long> targetCategoryIds;

    // 🌟 THÊM DÒNG NÀY:
    @JsonProperty("target_levels")
    private List<String> targetLevels;

    private List<QuestionDto> questions;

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