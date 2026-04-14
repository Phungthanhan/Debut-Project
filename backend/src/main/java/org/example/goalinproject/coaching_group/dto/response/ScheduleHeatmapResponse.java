package org.example.goalinproject.coaching_group.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ScheduleHeatmapResponse {
    private String dayOfWeek;
    private String timeSlot;
    private Long studentCount;
}