package org.example.goalinproject.teaching_management.dto.request;

import lombok.Data;

@Data
public class CancelClassRequest {
    private Long sessionId;
    private String reason;
}
