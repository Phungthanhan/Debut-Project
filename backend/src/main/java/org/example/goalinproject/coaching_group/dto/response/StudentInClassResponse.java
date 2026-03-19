package org.example.goalinproject.coaching_group.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class StudentInClassResponse {
    private Long studentId;      // ID của User/Học sinh
    private String studentName;  // Tên hiển thị (FullName)
    private String targetType;   // VD: TARGET_9_11 hoặc TARGET_12
    private String discType;     // Nhóm tính cách: D, I, S, C (Có thể null nếu chưa test)
    private Long classId;
}
