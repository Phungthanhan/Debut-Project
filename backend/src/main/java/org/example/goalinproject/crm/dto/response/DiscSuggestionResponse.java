package org.example.goalinproject.crm.dto.response;

import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@Builder
public class DiscSuggestionResponse {
    private boolean hasDiscResult;
    private String discType;
    private Map<String, Integer> radarScores; // Chứa điểm D, I, S, C để vẽ biểu đồ
    private Suggestion suggestion;

    @Data @Builder
    public static class Suggestion {
        private String tone;
        private List<String> dos;
        private List<String> donts;
    }
}
