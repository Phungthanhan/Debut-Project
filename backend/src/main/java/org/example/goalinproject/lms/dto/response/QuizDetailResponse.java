package org.example.goalinproject.lms.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class QuizDetailResponse {
    @JsonProperty("pass_score")
    private Integer passScore;

    @JsonProperty("time_limit_minutes")
    private Integer timeLimitMinutes;

    // 🌟 THÊM 3 TRƯỜNG CẤU HÌNH LUẬT BỐC ĐỀ
    @JsonProperty("total_questions")
    private Integer totalQuestions;
    // Bổ sung thêm dòng này vào class QuizDetailResponse
    private String targetQuestionTypes;

    private Integer targetEssayCount; // 🌟 ĐÃ THÊM DÒNG NÀY

    @JsonProperty("target_category_ids")
    private String targetCategoryIds;

    @JsonProperty("target_levels")
    private String targetLevels;

    private List<QuizQuestionResponse> questions;
}