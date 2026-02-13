package org.example.goalinproject.class_service_management.dto.response;

import lombok.*;

import java.time.LocalDateTime;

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
}
