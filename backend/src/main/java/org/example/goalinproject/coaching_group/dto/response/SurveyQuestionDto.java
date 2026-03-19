package org.example.goalinproject.coaching_group.dto.response;

import lombok.Builder;
import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
@Builder
public class SurveyQuestionDto {
    private Long id;
    private String type;
    private String content;
    private List<Map<String, String>> options;
}
