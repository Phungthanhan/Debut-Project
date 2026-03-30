package org.example.goalinproject.lms.dto.response;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class QuizStartMappingResponse {
    private Long id; // question_id
    private String content; // nội dung câu hỏi
    private String questionType;
    // Tái sử dụng QuizStartOptionResponse cũ
    private List<QuizStartOptionResponse> options;
}