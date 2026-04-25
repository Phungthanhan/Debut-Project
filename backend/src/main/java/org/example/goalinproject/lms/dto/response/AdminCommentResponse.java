package org.example.goalinproject.lms.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class AdminCommentResponse {
    private Long commentId;
    private String userFullName;
    private String userAvatar;
    private String content;           // Nội dung câu hỏi
    private LocalDateTime createdAt;

    // Ngữ cảnh (Context)
    private Long lessonId;
    private String lessonTitle;
    private Long courseId;
    private String courseTitle;

    // Trạng thái Admin quan tâm
    private boolean isAnswered;       // Đã có người trả lời chưa?

    private Long lockedByUserId;
}