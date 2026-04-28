package org.example.goalinproject.class_service_management.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CoachingCreateRequest {
    private String title;         // Tiêu đề buổi coaching
    private String description;   // Mô tả/Ghi chú
    private Long studentId;       // ID học viên
    private Long instructorId;
    private Long operatorId;
    private Long feedbackFormId;
    private Long classTypeId;
}
