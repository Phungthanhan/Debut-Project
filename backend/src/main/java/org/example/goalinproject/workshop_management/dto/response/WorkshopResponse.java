package org.example.goalinproject.workshop_management.dto.response;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class WorkshopResponse {
    private Long id;
    private String title;
    private String status;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private String meetingUrl;
    private BigDecimal price;
    private Long confirmedBy;
    private Long operatorId;
    private String operatorStatus;
    private String googleEventId;
    private Long feedbackFormId;
    private Long instructorId;
    private Boolean isAdminCreated;
    private String instructorName;
    private String instructorEmail;
    private String operatorName;
    private String operatorEmail;
}
