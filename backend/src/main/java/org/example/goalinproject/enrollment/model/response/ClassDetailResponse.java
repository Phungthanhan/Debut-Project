package org.example.goalinproject.enrollment.model.response;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class ClassDetailResponse {
    private ClassResponse basicInfo; // Tái sử dụng ClassResponse
    private String description;

    // Lịch học chi tiết từng buổi
    private List<ScheduleDto> schedules;

    @Data
    @Builder
    public static class ScheduleDto {
        private Long id;
        private java.time.LocalDateTime startTime;
        private java.time.LocalDateTime endTime;
        private String content;
    }
}