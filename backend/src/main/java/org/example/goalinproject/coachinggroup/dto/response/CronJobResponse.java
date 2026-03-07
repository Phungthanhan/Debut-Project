package org.example.goalinproject.coachinggroup.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class CronJobResponse {
    private int cancelledRequests;
    private int remindersSent;
    private LocalDateTime executedAt;
}
