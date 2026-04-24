package org.example.goalinproject.workshop_management.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class WorkshopProposalResponse {
    private Long id;
    private String topic;
    private String description;
    private String status;
    private LocalDateTime createdAt;
    private Long instructorId;
    private String instructorName;
    private String instructorAvatar;
    private String thumbnailUrl;
    private String materialsUrl;
    private String outline;
    private Long approvedClassId;
    private Long feedbackFormId;
    private String feedbackFormName;
    private String rejectionReason;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private String meetingUrl;
    private Double duration;
    private Boolean isInstructorConfirmed;
    private Boolean isAdminCreated;
    private String zaloGroupLink;
    private Integer maxParticipants;
    private List<Integer> targetStudentGrades;
    private String conversionCtaLink;
}
