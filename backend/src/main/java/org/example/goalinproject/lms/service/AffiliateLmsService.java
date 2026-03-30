package org.example.goalinproject.lms.service;

import org.example.goalinproject.lms.dto.request.*;
import org.example.goalinproject.lms.dto.response.*;

import java.util.List;

public interface AffiliateLmsService {
    List<CourseResponse> getAllCourses();
    CreateCourseResponse createCourse(CreateCourseRequest request);
    // Bổ sung vào interface
    List<LessonResponse> getLessonsByCourse(Long courseId);
    CreateLessonResponse createLesson(CreateLessonRequest request);
    QuizDetailResponse getQuizByCourse(Long courseId);
    List<AffiliateCourseListResponse> getCoursesForAffiliate(Long userId);
    List<LessonProgressResponse> getLessonProgressByCourse(Long courseId, Long userId);
    void markLessonCompleted(Long lessonId, Long userId);
    QuizStartResponse startQuiz(Long courseId);
    SubmitQuizResponse submitQuiz(Long quizId, SubmitQuizRequest request, Long userId);
    void saveQuiz(Long courseId, SaveQuizRequest request);
    // 🔥 CÁC HÀM MỚI BỔ SUNG:
    void pingLessonProgress(Long lessonId, PingProgressRequest request, Long userId);
    AffiliateDashboardResponse getPersonalDashboard(Long userId);
    void updateLesson(Long lessonId, org.example.goalinproject.lms.dto.request.UpdateLessonRequest request);
    void publishCourse(Long courseId);
    void updateCourse(Long courseId, org.example.goalinproject.lms.dto.request.CreateCourseRequest request);
    void deleteLesson(Long lessonId);
}
