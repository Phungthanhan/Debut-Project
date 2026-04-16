package org.example.goalinproject.coaching_group.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class SurveyRuleDto {
    @JsonProperty("question_id")
    private Long questionId;

    @JsonProperty("option_id")
    private String optionId; // Ví dụ: 'TECH', 'BIZ'

    @JsonProperty("assign_tag_id")
    private Long assignTagId; // Khớp với request của bạn
}
