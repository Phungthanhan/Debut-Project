package org.example.goalinproject.coaching_group.dto.request;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class CreateEmptyDraftRequest {
    private Long blueprintId;
    private String title;
    private String timeSlot;
    private Integer capacity;
    private LocalDateTime startTime;
    private Long coachId;
}
