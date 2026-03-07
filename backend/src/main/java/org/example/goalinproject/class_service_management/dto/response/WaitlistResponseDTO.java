package org.example.goalinproject.class_service_management.dto.response;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class WaitlistResponseDTO {
    private Long id;              // Waitlist ID
    private Long studentId;
    private String studentName;   // Lấy từ StudentProfile để FE hiển thị
    private String studentEmail;
    private String status;
    private LocalDateTime createdAt;
}