package org.example.goalinproject.disc.test.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class HollandSessionResponse {
    private Long hollandAttemptId;
    private String status; // "IN_PROGRESS" hoặc "COMPLETED"
}
