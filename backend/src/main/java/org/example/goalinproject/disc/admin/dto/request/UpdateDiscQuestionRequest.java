package org.example.goalinproject.disc.admin.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateDiscQuestionRequest {

    @NotBlank(message = "Nội dung câu hỏi không được để trống")
    private String content;

    @NotNull(message = "Thứ tự câu hỏi là bắt buộc")
    private Integer orderIndex;

    private Boolean required;

    // (Optional) Nếu bạn muốn cho sửa cả mã câu hỏi thì thêm field này
    private String code;
}
