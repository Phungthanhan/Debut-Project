package org.example.goalinproject.disc.admin.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateDiscOptionRequest {

    @NotBlank(message = "Nội dung đáp án không được để trống")
    private String content;

    @NotBlank(message = "Nhóm tính cách (D, I, S, C) là bắt buộc")
    // Bạn có thể validate kỹ hơn bằng Pattern nếu muốn: @Pattern(regexp = "[DISC]")
    private String discFactor;

    @NotNull(message = "Trọng số là bắt buộc")
    private Integer weight;
}
