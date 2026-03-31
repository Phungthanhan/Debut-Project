package org.example.goalinproject.lms.dto.response;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class QuestionBankResponse {
    private Long id;
    private String content;
    private String questionType;
    private String level;
    // Tái sử dụng lại DTO Option cũ của bạn
    private Long categoryId;
    private List<QuizOptionResponse> options;

}