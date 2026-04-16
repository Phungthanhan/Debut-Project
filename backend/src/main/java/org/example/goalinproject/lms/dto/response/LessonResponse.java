package org.example.goalinproject.lms.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

// Thêm @JsonProperty để map đúng tên biến với Frontend
@Data
@Builder
public class LessonResponse {
    private Long id;
    private String title;

    @JsonProperty("video_url")
    private String videoUrl;

    @JsonProperty("content_type") // 🔥 THÊM DÒNG NÀY
    private String contentType;   // 🔥 THÊM DÒNG NÀY

    @JsonProperty("order_index")
    private Integer orderIndex;

    private String content;

    private String attachmentUrl;
}
