package org.example.goalinproject.lms.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class QuizQuestionResponse {
    private Long id;
    private String content;

    @JsonProperty("question_type")
    private String questionType;

    private List<QuizOptionResponse> options;
}
