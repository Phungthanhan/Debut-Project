package org.example.goalinproject.lms.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AffiliateCourseListResponse {
    private Long id;
    private String title;
    private String progress; // Trả về dạng chuỗi "50%"
    // Thêm trường này để khóa/mở giao diện
    private Boolean isUnlocked;
    @JsonProperty("thumbnail_url")
    private String thumbnailUrl; // 🔥 THÊM DÒNG NÀY ĐỂ VUE LẤY ĐƯỢC ẢNH

    @JsonProperty("completion_condition") // Để Frontend map cho chuẩn
    private Integer completionCondition;

    private Boolean isInPath; // 🌟 THÊM CỜ NÀY
}
