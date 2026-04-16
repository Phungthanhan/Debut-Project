package org.example.goalinproject.lms.service;

import org.example.goalinproject.lms.dto.request.CommentRequest;
import org.example.goalinproject.lms.dto.response.AdminCommentResponse;
import org.example.goalinproject.lms.dto.response.AdminCourseQAResponse;
import org.example.goalinproject.lms.dto.response.CommentResponse;

import java.util.List;

public interface LessonCommentService {
    CommentResponse addComment(Long userId, CommentRequest request);


    // 🌟 Thêm tham số userId để biết ai đang xem
    List<CommentResponse> getCommentsByLesson(Long lessonId, Long userId);

    // 🌟 MÀN HÌNH 1: Thống kê số lượng câu hỏi theo Khóa học
    List<AdminCourseQAResponse> getCourseQASummary();

    // 🌟 MÀN HÌNH 2: Lấy câu hỏi chi tiết của 1 Khóa học
    List<AdminCommentResponse> getQuestionsByCourseForAdmin(Long courseId);

    // 🌟 XÓA ÂM THẦM
    void deleteComment(Long id);
}
