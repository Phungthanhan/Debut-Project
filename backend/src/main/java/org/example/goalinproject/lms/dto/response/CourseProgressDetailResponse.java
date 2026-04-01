package org.example.goalinproject.lms.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class CourseProgressDetailResponse {
    private List<LessonProgressResponse> lessons;

    @JsonProperty("is_passed")
    private Boolean isPassed;
}
