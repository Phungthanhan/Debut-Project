package org.example.goalinproject.teaching_management.dto.request;

import lombok.Data;

@Data
public class ConfirmClassRequest {
    private Long sessionId;
    private boolean accepted;
}
