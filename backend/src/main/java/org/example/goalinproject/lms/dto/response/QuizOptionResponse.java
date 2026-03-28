package org.example.goalinproject.lms.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class QuizOptionResponse {
    private Long id;
    private String content;

    @JsonProperty("is_correct")
    private Boolean isCorrect;

    @JsonIgnore // Ẩn trường này đi khi trả về JSON, chỉ dùng để map nội bộ
    private Long questionId;
}