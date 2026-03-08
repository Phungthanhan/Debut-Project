package org.example.goalinproject.disc.admin.dto.response;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class SurveyQuestionResponse {
    private Long id;
    private Long surveyId;
    private String questionText;
    private String questionType;
    private Integer orderIndex;
    private List<String> optionsJson; // Trả về dạng mảng để Frontend dễ dùng
}
