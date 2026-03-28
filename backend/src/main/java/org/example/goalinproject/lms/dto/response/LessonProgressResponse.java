package org.example.goalinproject.lms.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LessonProgressResponse {
    @JsonProperty("lesson_id")
    private Long lessonId;

    private String status;
}
