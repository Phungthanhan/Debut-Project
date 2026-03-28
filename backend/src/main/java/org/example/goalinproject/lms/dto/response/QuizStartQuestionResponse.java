package org.example.goalinproject.lms.dto.response;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class QuizStartQuestionResponse {
    private Long id;
    private String content;
    private List<QuizStartOptionResponse> options;
}