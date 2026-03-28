package org.example.goalinproject.lms.service;

import org.example.goalinproject.lms.dto.request.CreateCourseRequest;
import org.example.goalinproject.lms.dto.request.CreateLessonRequest;
import org.example.goalinproject.lms.dto.request.SaveQuizRequest;
import org.example.goalinproject.lms.dto.request.SubmitQuizRequest;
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
}
