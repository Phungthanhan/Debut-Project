package org.example.goalinproject.class_service_management.dto.request;

import lombok.Data;

@Data
public class FeedbackAnswerReqeust {
    private Long questionId;
    private Double answerRating;
    private String answerText;
    private Long targetId;
}
