package org.example.goalinproject.disc.admin.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SurveyDetailDto {
    private Long questionId;
    private String questionText;  // <-- Đây là cái bạn đang thiếu
    private Object answerContent; // Câu trả lời của user (String hoặc List<String>)
}
