package org.example.goalinproject.crm.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LeadResponseDto {
    private Long id;
    private Long studentId;
    private Long classId;
    private String studentName;
    private String studentEmail;
    private String currentStage;
    private Integer totalScore;
    private String leadType;
    private Long assignedTo;
    private String createdAt;
}