package org.example.goalinproject.class_service_management.dto.request;

import lombok.Data;

import java.util.List;

@Data
public class SurveySubmitRequest {
    private Long classId;
    private List<FeedbackAnswerReqeust> answers;
    private String targetType;
    private Double classRating;
    private String classRatingReason;
}
