package org.example.goalinproject.coaching_group.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class PendingSurveyResponse {
    @JsonProperty("survey_id")
    private Long surveyId;

    private String title;

    private List<SurveyQuestionDto> questions;
}
