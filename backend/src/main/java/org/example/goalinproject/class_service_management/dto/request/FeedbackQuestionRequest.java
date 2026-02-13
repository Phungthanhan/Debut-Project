package org.example.goalinproject.class_service_management.dto.request;

import lombok.Data;

@Data
public class FeedbackQuestionRequest {
    private String content;
    private String questionType;
    private Integer orderIndex;
    private String options;
    private Boolean isRequired;
}
