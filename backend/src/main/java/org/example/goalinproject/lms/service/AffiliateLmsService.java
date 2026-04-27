package org.example.goalinproject.lms.service;

import org.example.goalinproject.affiliate.dto.response.AffiliateProfileResponse;
import org.example.goalinproject.lms.dto.request.*;
import org.example.goalinproject.lms.dto.response.*;

import java.util.List;

public interface AffiliateLmsService {
    List<CourseResponse> getAllCourses();
    CreateCourseResponse createCourse(CreateCourseRequest request);
    void unassignPath(Long userId, Long pathId);
    // Bổ sung vào interface
    List<LessonResponse> getLessonsByCourse(Long courseId);
    CreateLessonResponse createLesson(CreateLessonRequest request);
    QuizDetailResponse getQuizByCourse(Long courseId);
    List<AffiliateCourseListResponse> getCoursesForAffiliate(Long userId);
    void updateCourseStatus(Long courseId, String status);
    void restoreLearningPath(Long id);
    CourseProgressDetailResponse getLessonProgressByCourse(Long courseId, Long userId);

    void markLessonCompleted(Long lessonId, Long userId);
    QuizStartResponse startQuiz(Long courseId, Long userId);
    SubmitQuizResponse submitQuiz(Long quizId, SubmitQuizRequest request, Long userId);
    void saveQuiz(Long courseId, SaveQuizRequest request);

    // 🔥 CÁC HÀM MỚI BỔ SUNG:
    void pingLessonProgress(Long lessonId, PingProgressRequest request, Long userId);
    AffiliateDashboardResponse getPersonalDashboard(Long userId);
    void updateLesson(Long lessonId, org.example.goalinproject.lms.dto.request.UpdateLessonRequest request);
    void publishCourse(Long courseId);
    void updateCourse(Long courseId, org.example.goalinproject.lms.dto.request.CreateCourseRequest request);
    void deleteCourse(Long courseId);
    void deleteLesson(Long lessonId);
    LearningPathResponse createLearningPath(org.example.goalinproject.lms.dto.request.CreatePathRequest request);
    void addCourseToPath(Long pathId, org.example.goalinproject.lms.dto.request.AddCourseToPathRequest request);
    List<MyLearningPathResponse> getMyLearningPaths(Long currentUserId);
    List<LearningPathResponse> getAllPaths();
    List<CourseResponse> getCoursesByPath(Long pathId);
    LearningPathResponse updateLearningPath(Long id, CreatePathRequest request);
    void deleteLearningPath(Long id);
    EmployeeTrainingProfileResponse getEmployeeTrainingProfile(Long userId);
    void removeCourseFromPath(Long pathId, Long courseId);

    // Thêm hàm này vào AffiliateLmsService.java
    void handleNewAffiliateRegistration(Long userId);

    void evaluatePathCompletion(Long userId);
    void reorderCoursesInPath(Long pathId, List<Long> courseIds);
    AdminLmsDashboardResponse getAdminDashboardStats();

    List<AffiliateProfileResponse> getAllAffiliatesWithPaths1();

    void assignPathToAffiliate1(AssignPathRequest request);

    void bulkAssignPathToAffiliates1(BulkAssignPathRequest request);

    void extendAffiliateDeadline1(Long userId, ExtendDeadlineRequest request);

    void cancelQuizAttempt(Long quizId, Long userId);

    // =========================================================
    // 🌟 API MỚI: XEM LẠI BÀI THI & FEEDBACK CHUYÊN GIA
    // =========================================================
    QuizReviewResponse getQuizReviewDetail(Long courseId, Long userId);
}