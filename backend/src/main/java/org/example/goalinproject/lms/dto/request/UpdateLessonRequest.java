package org.example.goalinproject.lms.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UpdateLessonRequest {
    @NotBlank(message = "Tiêu đề bài giảng không được để trống")
    private String title;

    @JsonProperty("video_url")
    private String videoUrl;

    @JsonProperty("content_type")
    private String contentType;

    private String content; // Nội dung bài giảng chữ

    private String attachmentUrl;
}