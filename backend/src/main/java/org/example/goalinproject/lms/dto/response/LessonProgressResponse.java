package org.example.goalinproject.lms.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LessonProgressResponse {
    @JsonProperty("lesson_id")
    private Long lessonId;

    private String status; // "NOT_STARTED", "IN_PROGRESS", "COMPLETED"

    // 🔥 THÊM CÁC TRƯỜNG NÀY VÀO
    private String title;

    @JsonProperty("video_url")
    private String videoUrl;

    @JsonProperty("content_type")
    private String contentType;

    private String content;

    private String attachmentUrl;
}