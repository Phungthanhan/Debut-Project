package org.example.goalinproject.class_service_management.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class FeedbackQuestionResponse {
    private Long id;
    private String content;   // Nội dung câu hỏi
    private String type;      // RATING, TEXT, MULTIPLE_CHOICE
    private Boolean isRequired;
    private String options;
}
