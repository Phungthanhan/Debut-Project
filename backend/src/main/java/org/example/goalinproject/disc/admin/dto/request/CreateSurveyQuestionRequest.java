package org.example.goalinproject.disc.admin.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import java.util.List;

@Data
public class CreateSurveyQuestionRequest {

    @NotBlank(message = "Nội dung câu hỏi không được để trống")
    private String questionText;

    @NotBlank(message = "Loại câu hỏi không được để trống")
    // Ép buộc chỉ nhận 1 trong 3 loại này
    @Pattern(regexp = "^(TEXT|SINGLE_CHOICE|MULTIPLE_CHOICE)$", message = "Loại câu hỏi chỉ hỗ trợ: TEXT, SINGLE_CHOICE, MULTIPLE_CHOICE")
    private String questionType;

    private Integer orderIndex;

    // Danh sách đáp án. (Chỉ bắt buộc nếu là câu hỏi trắc nghiệm)
    private List<String> optionsJson;
}
