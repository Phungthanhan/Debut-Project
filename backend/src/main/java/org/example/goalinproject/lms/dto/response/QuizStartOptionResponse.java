package org.example.goalinproject.lms.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class QuizStartOptionResponse {
    private Long id;
    private String content;
    // Tuyệt đối KHÔNG có trường isCorrect ở đây
}
