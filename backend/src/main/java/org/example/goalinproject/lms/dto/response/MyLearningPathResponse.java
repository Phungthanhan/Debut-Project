package org.example.goalinproject.lms.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class MyLearningPathResponse {
    private Long pathId;
    private String title;
    private String description;
    private Integer progressPercent; // Tính tổng % hoàn thành lộ trình
    private List<PathCourseDto> courses;
    private Boolean isCompletedIntro;
    private LocalDateTime pathDeadlineAt;
}