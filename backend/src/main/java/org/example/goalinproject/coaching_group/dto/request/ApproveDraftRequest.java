package org.example.goalinproject.coaching_group.dto.request;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ApproveDraftRequest {
    Long coachId;
    LocalDateTime timeSlot;
}
