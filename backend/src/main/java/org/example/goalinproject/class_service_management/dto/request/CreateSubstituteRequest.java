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
    private LocalDateTime expiresAt; // Hạn chót để nhận kèo
    private Double minScore; // Điểm uy tín tối thiểu để lọc (VD: 80)
    // 🔥 THÊM TRƯỜNG MỚI: Dùng để chỉ định đích danh giảng viên thay thế
    private Long targetInstructorId;
}