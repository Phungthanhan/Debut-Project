package org.example.goalinproject.disc.admin.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class CreateDiscQuestionRequest {

    @NotBlank(message = "Mã câu hỏi không được để trống")
    private String code; // VD: Q01

    @NotBlank(message = "Nội dung câu hỏi không được để trống")
    private String content;

    @NotNull(message = "Thứ tự câu hỏi là bắt buộc")
    private Integer orderIndex;

    private Boolean required = true; // Mặc định là bắt buộc

    @NotEmpty(message = "Phải có ít nhất 1 đáp án")
    @Valid // Quan trọng: Để Spring validate luôn cả các phần tử bên trong List
    private List<CreateDiscOptionRequest> options;
}
