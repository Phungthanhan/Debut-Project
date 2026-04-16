package org.example.goalinproject.coaching_group.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.util.List;

@Data
public class SubmitSurveyRequest {
    @JsonProperty("class_id")
    private Long classId;

    private List<SurveyAnswerDto> answers;
}
