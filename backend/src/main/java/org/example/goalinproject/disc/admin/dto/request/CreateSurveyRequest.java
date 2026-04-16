package org.example.goalinproject.disc.admin.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateSurveyRequest {

    @NotBlank(message = "Tiêu đề Survey không được để trống")
    private String title;

    private Boolean isActive; // Cho phép tạo ra nhưng chưa bật ngay
}
