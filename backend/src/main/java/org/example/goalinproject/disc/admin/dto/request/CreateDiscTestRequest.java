package org.example.goalinproject.disc.admin.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.example.goalinproject.disc.enums.AccessLevel;
import org.example.goalinproject.disc.enums.DiscTargetType;

import java.math.BigDecimal;

@Data
public class CreateDiscTestRequest {

    @NotBlank(message = "Mã bài test (code) không được để trống")
    private String code;

    @NotBlank(message = "Tiêu đề (title) không được để trống")
    private String title;

    private String description;

    @NotNull(message = "Đối tượng mục tiêu (targetType) là bắt buộc")
    private DiscTargetType targetType;

    @NotNull(message = "Cấp độ truy cập (accessLevel) là bắt buộc")
    private AccessLevel accessLevel;

    @Min(value = 0, message = "Giá (price) không được nhỏ hơn 0")
    private BigDecimal price;

    private Integer version = 1;

    // --- CÁC TRƯỜNG THÊM MỚI ---
    private Boolean hasHollandTest = false; // Mặc định là false nếu không truyền
    private Long linkedSurveyId;            // ID của bộ Survey động
}