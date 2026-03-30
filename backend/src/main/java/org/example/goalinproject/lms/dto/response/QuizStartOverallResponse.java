package org.example.goalinproject.lms.dto.response;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class QuizStartOverallResponse {
    private Long quizId;
    private Integer timeLimit; // phút
    private List<QuizStartMappingResponse> questions; // danh sách câu hỏi
}