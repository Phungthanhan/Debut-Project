package org.example.goalinproject.disc.admin.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateDiscOptionRequest {

    // [QUAN TRỌNG] Thêm trường này để Backend biết đang sửa option nào
    // Nếu null -> Backend hiểu là thêm mới (Insert)
    // Nếu có giá trị -> Backend tìm trong DB để sửa (Update)
    private Long id;

    @NotBlank(message = "Nội dung không được để trống")
    private String content;

    @NotBlank(message = "Nhóm tính cách (D, I, S, C) là bắt buộc")
    private String discFactor;

    @NotNull(message = "Trọng số là bắt buộc")
    private Integer weight;
}