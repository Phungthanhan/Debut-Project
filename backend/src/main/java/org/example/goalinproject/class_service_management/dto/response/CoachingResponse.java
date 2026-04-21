package org.example.goalinproject.class_service_management.dto.response;

import lombok.*;
import org.example.goalinproject.class_service_management.enums.EOperatorStatus;
import org.example.goalinproject.entity.CoachingSlot;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CoachingResponse {
    private Long id;
    private String title;
    private String description;
    private Long studentId;
    private Long instructorId;
    private String status;
    private Double cost;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String meetingLink;
    private Boolean isPaid;
    private LocalDateTime createdAt;
    private Long operatorId;
    private EOperatorStatus operatorStatus;
    private String googleEventId;
    private List<CoachingSlot> slots;
    private Long createdBy;
    private Long feedbackFormId;
    private String instructorName;
    private String instructorEmail;
    private String operatorName;
    private String operatorEmail;
    private String studentName;
    private String studentEmail;
}
