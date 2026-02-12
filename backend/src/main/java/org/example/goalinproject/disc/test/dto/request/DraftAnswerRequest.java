package org.example.goalinproject.disc.test.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class DraftAnswerRequest {
    @JsonProperty("question_id")
    private Long questionId;

    @JsonProperty("most_option_id")
    private Long mostOptionId;

    @JsonProperty("least_option_id")
    private Long leastOptionId;
}
