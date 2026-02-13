package org.example.goalinproject.interaction_feedback.dto.request;

import lombok.Data;

@Data
public class RatingRequest {
    private Long classId; // ID của Workshop/Class
    private Integer score; // 1-5
    private String comment;
}
