package org.example.goalinproject.lms.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class QuizStartQuestionResponse {
    private Long id;
    private String content;
    // 🌟 THÊM 2 DÒNG NÀY VÀO LÀ HẾT BÁO LỖI NGAY:
    @JsonProperty("question_type")
    private String questionType;
    private List<QuizStartOptionResponse> options;
}