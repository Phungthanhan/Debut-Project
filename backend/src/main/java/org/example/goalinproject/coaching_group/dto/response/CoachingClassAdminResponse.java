package org.example.goalinproject.coaching_group.dto.response;

import lombok.Builder;
import lombok.Data;
import org.example.goalinproject.class_service_management.enums.EOperatorStatus;

import java.time.LocalDateTime;

@Data
@Builder
public class CoachingClassAdminResponse {
    private Long id;
    private String title;
    private Long blueprintId;
    private Long instructorId;
    private String instructorName;
    private Integer capacity;
    private Long enrolledCount;
    private LocalDateTime startDate;
    private String status;
    private Long operatorId;
    private String operatorName;
    private EOperatorStatus operatorStatus;
    private String meetingUrl;
}