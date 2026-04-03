package org.example.goalinproject.lms.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import java.util.List;

@Data
public class CreateQuestionBankRequest {

    @NotBlank(message = "Nội dung câu hỏi không được để trống")
    private String content;

    private String questionType = "SINGLE_CHOICE";

    private String level; // Ví dụ: "EASY", "MEDIUM", "HARD"

    
    private List<OptionDto> options;

    private Long categoryId;
    private String gradingMode;

    // 🌟 ĐÃ SỬA: Thêm trường hứng dữ liệu Giải thích/Đáp án mẫu từ Frontend
    private String explanation;

    @Data
    public static class OptionDto {
        @NotBlank(message = "Nội dung đáp án không được để trống")
        private String content;
        private Boolean isCorrect;
    }
}