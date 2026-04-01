package org.example.goalinproject.lms.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateCourseRequest {

    @JsonProperty("category_id") // 🔥 Bổ sung dòng này
    private Long categoryId;
    @NotBlank(message = "Tên khóa học không được để trống")
    private String title;

    private String description;

    @JsonProperty("is_mandatory")
    private Boolean isMandatory;

    // 🔥 Bổ sung trường nhận link ảnh
    @JsonProperty("thumbnail_url")
    private String thumbnailUrl;
}