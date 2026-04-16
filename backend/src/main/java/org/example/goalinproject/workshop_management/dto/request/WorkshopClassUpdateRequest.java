package org.example.goalinproject.workshop_management.dto.request;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class WorkshopClassUpdateRequest {
    private LocalDateTime startDate;

    private LocalDateTime endDate;

    private BigDecimal price;

    private String meetingUrl;

    private Boolean isCustomMeetingLink;

    private Integer maxStudents;

    private Long operatorId;

    private String googleEventId;

    private Long feedbackFormId;

}
