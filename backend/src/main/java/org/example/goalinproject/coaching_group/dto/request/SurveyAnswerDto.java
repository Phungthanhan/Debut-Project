package org.example.goalinproject.coaching_group.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class SurveyAnswerDto {
    private Long questionId;

    private String selectedOptionId;
}