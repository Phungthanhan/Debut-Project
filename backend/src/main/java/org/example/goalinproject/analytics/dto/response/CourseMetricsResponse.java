package org.example.goalinproject.analytics.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CourseMetricsResponse {
    private Long courseId;
    private String courseTitle;
    private Boolean isMandatory;
    private Long totalActiveUsers;
    private Long totalCompleted;
}