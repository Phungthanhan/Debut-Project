package org.example.goalinproject.class_service_management.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CreateScheduleRequest {
    @NotBlank(message = "Tên buổi học không được để trống")
    @Pattern(regexp = "^[^<>]*$", message = "Tên buổi học không được chứa ký tự < hoặc > để chống mã độc!")
    private String title;

    // Pattern bắt buộc bắt đầu bằng link google meet, cho phép rỗng (nếu ko bắt buộc)
    @Pattern(regexp = "^(https?://meet\\.google\\.com/[a-zA-Z0-9-]+)?$", message = "Link Google Meet không hợp lệ!")
    private String meetingUrl;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
}
