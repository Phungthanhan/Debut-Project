package org.example.goalinproject.enrollment.dto.response;

import lombok.Builder;
import lombok.Data;
import org.example.goalinproject.enrollment.enums.EClassType;

import java.time.LocalDateTime;

@Data
@Builder
public class MyClassResponse {
    private Long packageId;
    private Long classId;
    private Long packageId;
    private String title;
    private String thumbnail;
    private String instructorName;
    private EClassType classTypeName;
    private Long participationId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private LocalDateTime nextSession; // Buổi học tới
    private Integer rescheduleCount;
    private String participationStatus; // registered, studying...
    private Integer progressPercent;    // % hoàn thành
    private Boolean isRated;
}