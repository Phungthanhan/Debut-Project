package org.example.goalinproject.lms.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AdminLmsDashboardResponse {
    private long totalLearners;
    private long activeCourses;
    private double completionRate;
    private long totalBadgesAwarded;
}
