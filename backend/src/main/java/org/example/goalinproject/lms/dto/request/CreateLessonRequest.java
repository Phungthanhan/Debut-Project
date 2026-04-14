package org.example.goalinproject.lms.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateLessonRequest {
    @NotNull(message = "ID khóa học không được để trống")
    @JsonProperty("course_id")
    private Long courseId;

    @NotBlank(message = "Tiêu đề bài giảng không được để trống")
    private String title;

    @JsonProperty("video_url")
    private String videoUrl;

    @JsonProperty("content_type")
    private String contentType; // Ví dụ: "VIDEO", "PDF", "TEXT"

    // Thêm đoạn này vào dưới cùng
    @JsonProperty("content")
    private String content; // Chứa mã HTML của bài viết

    // Thêm dòng này vào cả 2 file CreateLessonRequest và UpdateLessonRequest
    private String attachmentUrl;
}
