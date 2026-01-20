package org.example.goalinproject.disc.admin.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateDiscOptionRequest {

    @NotBlank(message = "Nội dung không được để trống")
    private String content;

    @NotBlank(message = "Nhóm tính cách (D, I, S, C) là bắt buộc")
    private String discFactor;

    @NotNull(message = "Trọng số là bắt buộc")
    private Integer weight;
}
