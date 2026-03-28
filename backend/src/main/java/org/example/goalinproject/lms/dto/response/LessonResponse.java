package org.example.goalinproject.lms.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LessonResponse {
    private Long id;

    private String title;

    @JsonProperty("video_url")
    private String videoUrl;

    // Thêm order_index để FE biết đường sắp xếp danh sách phát
    @JsonProperty("order_index")
    private Integer orderIndex;
}
