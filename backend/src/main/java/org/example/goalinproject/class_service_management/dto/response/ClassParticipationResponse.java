package org.example.goalinproject.class_service_management.dto.response;

import lombok.Builder;
import lombok.Data;
import org.example.goalinproject.enrollment.enums.ParticipationStatus;

import java.time.LocalDateTime;

@Data
@Builder
public class ClassParticipationResponse {
    private Long id;

    // Các trường phẳng (Flat) cho Frontend dễ dùng
    private Long studentId;
    private String studentName;
    private String studentEmail;
    private String studentAvatar;
    private String studentPhone;

    private ParticipationStatus status;
    private LocalDateTime createdAt;
}
