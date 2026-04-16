package org.example.goalinproject.enrollment.dto.response;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class MyCoachingSlotResponse {
    private Long id;
    private String topic;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String meetingLink;
    private String status; // SCHEDULED, COMPLETED...
}
