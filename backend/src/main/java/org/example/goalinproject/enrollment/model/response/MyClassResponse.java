package org.example.goalinproject.enrollment.model.response;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class MyClassResponse {
    private Long classId;
    private String title;
    private String thumbnail;
    private String instructorName;

    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private LocalDateTime nextSession; // Buổi học tới

    private String participationStatus; // registered, studying...
    private Integer progressPercent;    // % hoàn thành
    private Boolean isRated;
}