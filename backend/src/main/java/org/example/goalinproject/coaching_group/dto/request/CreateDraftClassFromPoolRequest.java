package org.example.goalinproject.coaching_group.dto.request;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class CreateDraftClassFromPoolRequest {
    private String targetType;
    private String tagKey;
    private String timeSlot;
    private LocalDateTime startTime;
    private Long coachId;
    private List<Long> studentIds;
}