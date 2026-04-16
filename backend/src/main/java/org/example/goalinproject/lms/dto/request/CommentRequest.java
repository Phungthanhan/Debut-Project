package org.example.goalinproject.lms.dto.request;

import lombok.Data;

@Data
public class CommentRequest {
    private Long lessonId;
    private String content;
    private Long parentId; // Sẽ null nếu là câu hỏi mới. Có ID nếu là bấm nút Reply.
}