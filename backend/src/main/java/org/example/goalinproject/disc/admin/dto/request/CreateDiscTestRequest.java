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

    // @NotBlank: Kiểm tra chuỗi không được null và không được rỗng
    @NotBlank(message = "Mã bài test (code) không được để trống")
    private String code;

    @NotBlank(message = "Tiêu đề (title) không được để trống")
    private String title;

    private String description;

    // @NotNull: Dùng cho Object (Enum, Integer, BigDecimal...)
    @NotNull(message = "Đối tượng mục tiêu (targetType) là bắt buộc")
    private DiscTargetType targetType;

    @NotNull(message = "Cấp độ truy cập (accessLevel) là bắt buộc")
    private AccessLevel accessLevel;

    // @Min: Đảm bảo giá tiền không âm
    @Min(value = 0, message = "Giá (price) không được nhỏ hơn 0")
    private BigDecimal price;

    private Integer version = 1; // Mặc định là 1
}