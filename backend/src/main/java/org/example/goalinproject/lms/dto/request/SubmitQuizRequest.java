package org.example.goalinproject.lms.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import java.util.List;

@Data
public class SubmitQuizRequest {
    @NotEmpty(message = "Danh sách câu trả lời không được để trống")
    private List<AnswerDto> answers;

    @Data
    public static class AnswerDto {
        @JsonProperty("question_id")
        private Long questionId;



        // 🌟 SỬA TÊN BIẾN TẠI ĐÂY: Đổi từ selectedOptionId thành List
        @JsonProperty("selected_option_ids")
        private List<Long> selectedOptionIds;
    }
}
