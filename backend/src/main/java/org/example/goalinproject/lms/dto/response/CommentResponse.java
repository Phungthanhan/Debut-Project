package org.example.goalinproject.lms.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class CommentResponse {
    private Long id;
    private String content;
    private String userFullName;
    private String userAvatar;
    private List<String> userRoles; // Để Vue check xem có in chữ "Giảng viên" không
    private LocalDateTime createdAt;
    private Long parentId;
    private List<CommentResponse> replies; // Chứa các câu trả lời con
}