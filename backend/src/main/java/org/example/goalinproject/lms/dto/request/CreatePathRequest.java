package org.example.goalinproject.lms.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreatePathRequest {
    @NotBlank(message = "Tên lộ trình không được để trống")
    private String title;
    private String description;
    private Integer durationDays;
    private Boolean isDefaultForAffiliate;
}