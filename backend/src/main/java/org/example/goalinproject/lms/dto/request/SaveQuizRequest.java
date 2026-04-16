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

    @JsonProperty("total_questions")
    private Integer totalQuestions;

    @JsonProperty("target_category_ids")
    private List<Long> targetCategoryIds;

    @JsonProperty("target_levels")
    private List<String> targetLevels;

    // 🌟 CHÚ Ý: Giữ nguyên kiểu List<String>, chúng ta sẽ xử lý ép chuỗi (String.join) ở Service
    @JsonProperty("target_question_types")
    private List<String> targetQuestionTypes;

    @JsonProperty("target_essay_count")
    private Integer targetEssayCount;

    private List<QuestionDto> questions;

    @Data
    public static class QuestionDto {
        private String content;

        @JsonProperty("question_type")
        private String questionType;

        // 🌟 THÊM 2 TRƯỜNG NÀY VÀO
        @JsonProperty("grading_mode")
        private String gradingMode;

        private String explanation;

        private List<OptionDto> options;

        @JsonProperty("is_from_bank")
        private Boolean isFromBank;
    }

    @Data
    public static class OptionDto {
        private String content;

        @JsonProperty("is_correct")
        private Boolean isCorrect;
    }
}