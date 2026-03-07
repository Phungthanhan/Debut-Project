package org.example.goalinproject.disc.test.dto.response;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class ClientSurveyResponse {
    private Long surveyId;
    private String title;
    private List<ClientSurveyQuestionDto> questions;
}
