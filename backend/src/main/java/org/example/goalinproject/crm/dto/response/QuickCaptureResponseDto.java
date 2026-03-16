package org.example.goalinproject.crm.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class QuickCaptureResponseDto {
    private Long leadId;
    private Integer totalScore;
    private String leadType; // HOT, WARM, COLD
    private Long assignedTo;
}