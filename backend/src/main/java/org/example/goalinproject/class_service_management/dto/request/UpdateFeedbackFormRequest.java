package org.example.goalinproject.class_service_management.dto.request;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateFeedbackFormRequest {
    @NotNull(message = "Vui lòng chọn Form Feedback!")
    private Long feedbackFormId;
}
