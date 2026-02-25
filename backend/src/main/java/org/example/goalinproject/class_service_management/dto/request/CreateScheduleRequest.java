package org.example.goalinproject.class_service_management.dto.request;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CreateScheduleRequest {
    private String title;          // VD: "Buổi 1: Nhập môn"
    private String meetingUrl;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
}
