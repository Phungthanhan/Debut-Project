package org.example.goalinproject.disc.admin.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class CreateHollandQuestionRequest {

    @NotBlank(message = "Nội dung câu hỏi không được để trống")
    private String content;

    @NotBlank(message = "Nhóm RIASEC không được để trống")
    // Validation cực kỳ quan trọng: Chỉ cho phép nhập 1 ký tự thuộc tập R, I, A, S, E, C
    @Pattern(regexp = "^[RIASEC]$", message = "riasecCategory chỉ được là R, I, A, S, E, hoặc C")
    private String riasecCategory;
}
