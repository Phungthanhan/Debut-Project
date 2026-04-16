package org.example.goalinproject.disc.admin.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminDiscReportDetailResponse {

    private Long id;

    @JsonProperty("attempt_id")
    private Long attemptId;

    @JsonProperty("user_name")
    private String userName;

    private String status;

    // --- [THÊM MỚI] CÁC TRƯỜNG CONTEXT CHO DRAWER ---

    @JsonProperty("target_type")
    private String targetType; // Để biết là Student hay Professional

    @JsonProperty("disc_scores")
    private Map<String, Object> discScores; // Điểm D, I, S, C

    @JsonProperty("dominant_type")
    private String dominantType; // Nhóm tính cách (VD: High D)

    @JsonProperty("holland_code")
    private String hollandCode; // Mã Holland (VD: R-I-A)

    @JsonProperty("survey_answers")
    private Map<String, Object> surveyAnswers; // Câu trả lời khảo sát

    // --------------------------------------------------

    @JsonProperty("ai_generated_content")
    private Map<String, Object> aiGeneratedContent;

    @JsonProperty("human_edited_content")
    private Map<String, Object> humanEditedContent;
}