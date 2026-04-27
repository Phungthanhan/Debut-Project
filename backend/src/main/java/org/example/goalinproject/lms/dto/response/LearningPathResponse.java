package org.example.goalinproject.lms.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LearningPathResponse {
    private Long id;
    private String title;
    private String description;
    private String status;
    private Boolean isDefaultForAffiliate;
    private Integer durationDays;
}