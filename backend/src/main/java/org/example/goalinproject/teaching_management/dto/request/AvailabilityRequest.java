package org.example.goalinproject.teaching_management.dto.request;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class AvailabilityRequest {
    private List<TimeSlot> slots;

    @Data
    public static class TimeSlot {
        private LocalDateTime startTime;
        private LocalDateTime endTime;
    }
}
