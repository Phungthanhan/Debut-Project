package org.example.goalinproject.analytics.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserAlertResponse {
    private Long userId;
    private String email;
    private Long failedAttempts;
}