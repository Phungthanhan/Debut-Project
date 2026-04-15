package org.example.goalinproject.lms.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AdminCourseQAResponse {
    private Long courseId;
    private String courseTitle;
    private long totalQuestions;
    private long pendingQuestions; // Số câu chưa trả lời
}