package org.example.goalinproject.class_service_management.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.example.goalinproject.enrollment.enums.EClassType;

@Data
public class FeedbackFormRequest {
    private String code;
    private String name;
    @NotNull(message = "Loại lớp học không được để trống")
    private EClassType appliesTo;
    private Integer version;
    private Boolean isEvaluateInstructor;
}
