package org.example.goalinproject.lms.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CourseResponse {
    private Long id;
    private String title;
    private String description; // 🔥 THÊM DÒNG NÀY

    @JsonProperty("is_mandatory")
    private Boolean isMandatory;

    @JsonProperty("thumbnail_url")
    private String thumbnailUrl; // 🔥 THÊM DÒNG NÀY

    private String status; // 🔥 THÊM DÒNG NÀY

    @JsonProperty("category_id") // 🔥 Bổ sung dòng này
    private Long categoryId;

    @JsonProperty("completion_condition")
    private Integer completionCondition;

    // Thêm 2 dòng này vào class CourseResponse
    private String certificateTemplateUrl;
    private String certificateConfig;
}