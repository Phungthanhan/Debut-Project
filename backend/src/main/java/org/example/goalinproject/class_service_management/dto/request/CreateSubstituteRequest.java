package org.example.goalinproject.class_service_management.dto.request;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class CreateSubstituteRequest {
    private Long classId;
    private Long scheduleId; // Nếu null thì thay cả lớp, nếu có thì thay 1 buổi
    private Long originalInstructorId; // Người bị ốm/bùng
    private String reason;
    private String adminNote;
    private Double bonusRate; // 1.0, 1.2...
    private LocalDateTime expiresAt; // Hạn chót để nhận kèo
    private Double minScore; // Điểm uy tín tối thiểu để lọc (VD: 80)
}