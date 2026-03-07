package org.example.goalinproject.disc.admin.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.example.goalinproject.disc.enums.AccessLevel;
import org.example.goalinproject.disc.enums.DiscTargetType;

@Data
public class UpdateDiscTestRequest {

    @NotBlank(message = "Tiêu đề không được để trống")
    private String title;

    private String description;

    @NotNull(message = "Đối tượng mục tiêu (targetType) là bắt buộc")
    private DiscTargetType targetType;

    // --- CÁC TRƯỜNG THÊM MỚI ---
    private Boolean hasHollandTest;
    private Long linkedSurveyId;
}