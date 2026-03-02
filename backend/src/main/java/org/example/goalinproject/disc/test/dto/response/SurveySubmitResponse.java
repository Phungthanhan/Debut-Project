package org.example.goalinproject.disc.test.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SurveySubmitResponse {
    private String status;
    private String message;
    private String nextStep;
}
