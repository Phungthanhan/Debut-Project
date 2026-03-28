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

    private List<QuizQuestionResponse> questions;
}
