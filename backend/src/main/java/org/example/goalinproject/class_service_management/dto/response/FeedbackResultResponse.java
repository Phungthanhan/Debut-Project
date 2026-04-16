package org.example.goalinproject.class_service_management.dto.response;

import lombok.Data;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

@Data
@SuperBuilder
public class FeedbackResultResponse {
    private Long id;              // ID bài làm (Response ID)
    private String studentName;   // Tên học viên
    private String className;     // Tên lớp học
    private String formName;      // Tên Form đã dùng
    private Double averageRating; // Điểm trung bình (nếu có tính toán)
    private LocalDateTime submittedAt;
}
