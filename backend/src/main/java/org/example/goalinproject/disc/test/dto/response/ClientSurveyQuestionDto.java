package org.example.goalinproject.disc.test.dto.response;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class ClientSurveyQuestionDto {
    private Long id;
    private String type;      // Ánh xạ từ questionType
    private String text;      // Ánh xạ từ questionText
    private List<String> options; // Ánh xạ và dịch ngược từ optionsJson
}
