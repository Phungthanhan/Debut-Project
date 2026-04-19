package org.example.goalinproject.coaching_group.dto.response;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class SurveyAnalyticsResponse {
    private Long surveyId;
    private String title;
    private Long totalResponses;
    private List<QuestionStatDto> questions;

    @Data
    @Builder
    public static class QuestionStatDto {
        private Long questionId;
        private String questionText;
        private String questionType;
        private List<OptionStatDto> options;
    }

    @Data
    @Builder
    public static class OptionStatDto {
        private String optionId;
        private String content;
        private Long count;       // Số lượt chọn
        private Double percentage; // Tỷ lệ %
        private String tagKey;    // Gắn tag gì (nếu có)
    }
}
