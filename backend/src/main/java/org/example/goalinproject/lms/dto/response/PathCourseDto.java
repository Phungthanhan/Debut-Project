package org.example.goalinproject.lms.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PathCourseDto {
    private Long courseId;
    private String title;
    private String thumbnailUrl;
    private Integer orderIndex;
    private Boolean isMandatory;
    private Boolean isUnlocked;  // 🔥 Cờ quyết định frontend vẽ ổ khóa hay vẽ nút Play
    private String status;       // Trạng thái: COMPLETED, IN_PROGRESS, NOT_STARTED
}