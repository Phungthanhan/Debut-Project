package org.example.goalinproject.workshop_management.dto.request;

import lombok.Data;

import java.util.List;

@Data
public class WorkshopRuleRequest {
    private String zaloGroupLink;
    private Integer maxParticipants;
    private List<Integer> targetStudentGrades;
    private String conversionCtaLink;
}
