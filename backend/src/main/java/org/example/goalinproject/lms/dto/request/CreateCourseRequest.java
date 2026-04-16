package org.example.goalinproject.lms.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateCourseRequest {

    @JsonProperty("completion_condition")
    private Integer completionCondition;
    @NotNull(message = "Danh mục không được để trống")

    // 2. Dùng @JsonProperty để map đúng tên biến JSON với Frontend
    @JsonProperty("category_id")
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