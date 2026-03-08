package org.example.goalinproject.disc.test.dto.response;

import lombok.Builder;
import lombok.Data;
import java.util.Map;

@Data
@Builder
public class HollandSubmitResponse {
    private String hollandCode;
    private Map<String, Integer> scores;
    private String nextStep; // "GO_TO_SURVEY" hoặc "GO_TO_REPORT"
    private Long surveyId;   // Có thể null nếu nextStep là GO_TO_REPORT
}
