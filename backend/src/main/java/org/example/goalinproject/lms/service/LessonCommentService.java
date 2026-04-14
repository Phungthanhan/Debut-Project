package org.example.goalinproject.lms.service;

import org.example.goalinproject.lms.dto.request.CommentRequest;
import org.example.goalinproject.lms.dto.response.AdminCommentResponse;
import org.example.goalinproject.lms.dto.response.CommentResponse;

import java.util.List;

public interface LessonCommentService {
    CommentResponse addComment(Long userId, CommentRequest request);

    List<CommentResponse> getCommentsByLesson(Long lessonId);

    List<AdminCommentResponse> getAllQuestionsForAdmin();
}
