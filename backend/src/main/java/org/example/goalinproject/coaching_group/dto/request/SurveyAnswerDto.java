package org.example.goalinproject.coaching_group.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class SurveyAnswerDto {
    @JsonProperty("question_id")
    private Long questionId;

    @JsonProperty("selected_option_id")
    private String selectedOptionId;
}