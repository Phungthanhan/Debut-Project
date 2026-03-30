package org.example.goalinproject.lms.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AddCourseToPathRequest {
    @NotNull(message = "ID Khóa học không được để trống")
    private Long courseId;

    // Mặc định ném vào lộ trình là bắt buộc phải học
    private Boolean isMandatory = true;
}