package org.example.goalinproject.lms.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.entity.AffiliateCourse;
import org.example.goalinproject.entity.AffiliateCourseProgress;
import org.example.goalinproject.entity.AffiliateLesson;
import org.example.goalinproject.entity.AffiliateQuiz;
import org.example.goalinproject.lms.dto.request.CreateCourseRequest;
import org.example.goalinproject.lms.dto.request.SaveQuizRequest;
import org.example.goalinproject.lms.dto.response.*;
import org.example.goalinproject.lms.service.AffiliateLmsService;
import org.example.goalinproject.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AffiliateLmsServiceImpl implements AffiliateLmsService {

    private final AffiliateCourseRepository courseRepository;
    private final AffiliateLessonRepository lessonRepository;
    private final AffiliateQuizRepository quizRepository;
    private final AffiliateQuizQuestionRepository questionRepository;
    private final AffiliateQuizOptionRepository optionRepository;
    private final AffiliateCourseProgressRepository progressRepository;
    private final AffiliateQuizAttemptRepository attemptRepository;

    // =========================================================
    // API 3.1: Lấy danh sách Khóa học (Admin)
    // =========================================================
    @Override
    public List<CourseResponse> getAllCourses() {
        return courseRepository.findAll().stream()
                .map(course -> CourseResponse.builder()
                        .id(course.getId())
                        .title(course.getTitle())
                        .isMandatory(course.getIsMandatory())
                        .build())
                .toList();
    }

    // =========================================================
    // API 3.2: Tạo Khóa học mới (Admin)
    // =========================================================
    @Override
    @Transactional
    public CreateCourseResponse createCourse(CreateCourseRequest request) {
        if (courseRepository.existsByTitleIgnoreCase(request.getTitle())) {
            throw new RuntimeException("Tên khóa học đã tồn tại");
        }

        AffiliateCourse course = AffiliateCourse.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                // Nếu Frontend không gửi lên, mặc định là false
                .isMandatory(request.getIsMandatory() != null ? request.getIsMandatory() : false)
                .build();

        course = courseRepository.save(course);

        return CreateCourseResponse.builder()
                .id(course.getId())
                .build();
    }

    // =========================================================
    // API 3.3: Lấy danh sách Bài giảng của 1 Khóa học
    // =========================================================
    @Override
    public java.util.List<org.example.goalinproject.lms.dto.response.LessonResponse> getLessonsByCourse(Long courseId) {
        // Kiểm tra xem khóa học có tồn tại không
        if (!courseRepository.existsById(courseId)) {
            throw new RuntimeException("Khóa học không tồn tại");
        }

        return lessonRepository.findByCourseIdOrderByOrderIndexAsc(courseId).stream()
                .map(lesson -> org.example.goalinproject.lms.dto.response.LessonResponse.builder()
                        .id(lesson.getId())
                        .title(lesson.getTitle())
                        .videoUrl(lesson.getVideoUrl())
                        .orderIndex(lesson.getOrderIndex())
                        .build())
                .toList();
    }

    // =========================================================
    // API 3.4: Thêm Bài giảng mới
    // =========================================================
    @Override
    @Transactional
    public org.example.goalinproject.lms.dto.response.CreateLessonResponse createLesson(org.example.goalinproject.lms.dto.request.CreateLessonRequest request) {
        // Kiểm tra khóa học gốc
        if (!courseRepository.existsById(request.getCourseId())) {
            throw new RuntimeException("Khóa học không tồn tại để thêm bài giảng");
        }

        // Tự động gán bài giảng mới xuống cuối danh sách
        Integer maxOrder = lessonRepository.findMaxOrderIndexByCourseId(request.getCourseId());
        if (maxOrder == null) maxOrder = 0;

        org.example.goalinproject.entity.AffiliateLesson lesson = org.example.goalinproject.entity.AffiliateLesson.builder()
                .courseId(request.getCourseId())
                .title(request.getTitle())
                .videoUrl(request.getVideoUrl())
                .contentType(request.getContentType() != null ? request.getContentType() : "VIDEO")
                .orderIndex(maxOrder + 1)
                .build();

        lesson = lessonRepository.save(lesson);

        return org.example.goalinproject.lms.dto.response.CreateLessonResponse.builder()
                .id(lesson.getId())
                .build();
    }

    // =========================================================
    // API 3.5: Lấy cấu trúc Quiz của Khóa học (Admin)
    // =========================================================
    @Override
    public QuizDetailResponse getQuizByCourse(Long courseId) {
        org.example.goalinproject.entity.AffiliateQuiz quiz = quizRepository.findByCourseId(courseId)
                .orElseThrow(() -> new RuntimeException("Khóa học này chưa được cấu hình bài kiểm tra (Quiz)"));

        // 1. Lấy tất cả câu hỏi cố định (ghim)
        java.util.List<org.example.goalinproject.entity.AffiliateQuizQuestion> questions =
                questionRepository.findByQuizId(quiz.getId());

        if (questions.isEmpty()) {
            return org.example.goalinproject.lms.dto.response.QuizDetailResponse.builder()
                    .passScore(quiz.getPassScore())
                    .timeLimitMinutes(quiz.getTimeLimitMinutes())
                    .questions(java.util.Collections.emptyList())
                    .build();
        }

        // 2. Lấy tất cả đáp án của các câu hỏi này (Gộp chung để tránh lỗi N+1 Query)
        java.util.List<Long> questionIds = questions.stream().map(q -> q.getId()).toList();
        java.util.List<org.example.goalinproject.entity.AffiliateQuizOption> allOptions =
                optionRepository.findByQuestionIdIn(questionIds);

        // 3. Gom nhóm đáp án theo ID câu hỏi
        java.util.Map<Long, java.util.List<org.example.goalinproject.lms.dto.response.QuizOptionResponse>> optionsMap =
                allOptions.stream()
                        .map(o -> org.example.goalinproject.lms.dto.response.QuizOptionResponse.builder()
                                .id(o.getId())
                                .content(o.getContent())
                                .isCorrect(o.getIsCorrect())
                                .questionId(o.getQuestionId())
                                .build())
                        .collect(java.util.stream.Collectors.groupingBy(o -> o.getQuestionId()));

        // 4. Lắp ráp dữ liệu
        java.util.List<org.example.goalinproject.lms.dto.response.QuizQuestionResponse> questionResponses = questions.stream()
                .map(q -> org.example.goalinproject.lms.dto.response.QuizQuestionResponse.builder()
                        .id(q.getId())
                        .content(q.getContent())
                        .questionType(q.getQuestionType())
                        .options(optionsMap.getOrDefault(q.getId(), java.util.Collections.emptyList()))
                        .build())
                .toList();

        return org.example.goalinproject.lms.dto.response.QuizDetailResponse.builder()
                .passScore(quiz.getPassScore())
                .timeLimitMinutes(quiz.getTimeLimitMinutes())
                .questions(questionResponses)
                .build();
    }

    // =========================================================
    // API 3.6: Danh sách Khóa học & Tiến độ (Dành cho CTV)
    // =========================================================
    @Override
    public List<AffiliateCourseListResponse> getCoursesForAffiliate(Long userId) {
        // ... Logic giữ nguyên ...
        java.util.List<org.example.goalinproject.entity.AffiliateCourse> courses = courseRepository.findAll();
        java.util.List<org.example.goalinproject.entity.AffiliateLesson> allLessons = lessonRepository.findAll();

        java.util.Map<Long, java.util.List<Long>> lessonsByCourse = allLessons.stream()
                .collect(java.util.stream.Collectors.groupingBy(
                        org.example.goalinproject.entity.AffiliateLesson::getCourseId,
                        java.util.stream.Collectors.mapping(org.example.goalinproject.entity.AffiliateLesson::getId, java.util.stream.Collectors.toList())
                ));

        java.util.List<org.example.goalinproject.entity.AffiliateCourseProgress> userProgress =
                progressRepository.findByUserIdAndStatus(userId, "COMPLETED");

        java.util.Set<Long> completedLessonIds = userProgress.stream()
                .map(p -> p.getLessonId())
                .collect(java.util.stream.Collectors.toSet());

        return courses.stream().map(c -> {
            java.util.List<Long> courseLessons = lessonsByCourse.getOrDefault(c.getId(), java.util.Collections.emptyList());
            int totalLessons = courseLessons.size();
            long completedCount = courseLessons.stream().filter(id -> completedLessonIds.contains(id)).count();

            String progressStr = "0%";
            if (totalLessons > 0) {
                int percentage = (int) ((completedCount * 100.0) / totalLessons);
                progressStr = percentage + "%";
            }

            return org.example.goalinproject.lms.dto.response.AffiliateCourseListResponse.builder()
                    .id(c.getId())
                    .title(c.getTitle())
                    .progress(progressStr)
                    .build();
        }).toList();
    }

    // =========================================================
    // API 3.7: Xem chi tiết & tiến độ bài giảng (Affiliate)
    // =========================================================
    @Override
    public List<LessonProgressResponse> getLessonProgressByCourse(Long courseId, Long userId) {
        // ... Logic giữ nguyên ...
        List<AffiliateLesson> lessons = lessonRepository.findByCourseIdOrderByOrderIndexAsc(courseId);
        if (lessons.isEmpty()) return Collections.emptyList();

        List<Long> lessonIds = lessons.stream().map(l -> l.getId()).toList();
        List<AffiliateCourseProgress> progressList = progressRepository.findByUserIdAndLessonIdIn(userId, lessonIds);

        Map<Long, String> progressMap = progressList.stream()
                .collect(java.util.stream.Collectors.toMap(
                        p -> p.getLessonId(),
                        p -> p.getStatus()
                ));

        return lessons.stream().map(lesson -> LessonProgressResponse.builder()
                .lessonId(lesson.getId())
                .status(progressMap.getOrDefault(lesson.getId(), "NOT_STARTED"))
                .build()
        ).toList();
    }

    // =========================================================
    // API 3.8: Đánh dấu hoàn thành bài giảng (Affiliate)
    // =========================================================
    @Override
    @Transactional
    public void markLessonCompleted(Long lessonId, Long userId) {
        // ... Logic giữ nguyên ...
        if (!lessonRepository.existsById(lessonId)) {
            throw new RuntimeException("Bài giảng không tồn tại!");
        }

        AffiliateCourseProgress progress = progressRepository.findByUserIdAndLessonId(userId, lessonId)
                .orElseGet(() -> AffiliateCourseProgress.builder()
                        .userId(userId)
                        .lessonId(lessonId)
                        .build());

        if ("COMPLETED".equals(progress.getStatus())) return;

        progress.setStatus("COMPLETED");
        progress.setCompletedAt(LocalDateTime.now());
        progressRepository.save(progress);
    }

    // =========================================================
    // API 3.9: Bắt đầu làm Quiz (Affiliate)
    // =========================================================
    @Override
    public org.example.goalinproject.lms.dto.response.QuizStartResponse startQuiz(Long courseId) {
        // (Lưu ý: Chỗ này sau sẽ cập nhật thêm thuật toán bốc đề Random, hiện tại tạm giữ nguyên để code chạy)
        org.example.goalinproject.entity.AffiliateQuiz quiz = quizRepository.findByCourseId(courseId)
                .orElseThrow(() -> new RuntimeException("Khóa học chưa có bài kiểm tra"));

        java.util.List<org.example.goalinproject.entity.AffiliateQuizQuestion> questions =
                questionRepository.findByQuizId(quiz.getId());

        java.util.List<Long> questionIds = questions.stream().map(q -> q.getId()).toList();
        java.util.List<org.example.goalinproject.entity.AffiliateQuizOption> allOptions =
                optionRepository.findByQuestionIdIn(questionIds);

        java.util.Map<Long, java.util.List<org.example.goalinproject.lms.dto.response.QuizStartOptionResponse>> optionsMap =
                allOptions.stream()
                        .map(o -> org.example.goalinproject.lms.dto.response.QuizStartOptionResponse.builder()
                                .id(o.getId())
                                .content(o.getContent())
                                .build())
                        .collect(java.util.stream.Collectors.groupingBy(o -> {
                            return allOptions.stream().filter(opt -> opt.getId().equals(o.getId())).findFirst().get().getQuestionId();
                        }));

        java.util.List<org.example.goalinproject.lms.dto.response.QuizStartQuestionResponse> questionResponses = questions.stream()
                .map(q -> org.example.goalinproject.lms.dto.response.QuizStartQuestionResponse.builder()
                        .id(q.getId())
                        .content(q.getContent())
                        .options(optionsMap.getOrDefault(q.getId(), java.util.Collections.emptyList()))
                        .build())
                .toList();

        return org.example.goalinproject.lms.dto.response.QuizStartResponse.builder()
                .quizId(quiz.getId())
                .timeLimit(quiz.getTimeLimitMinutes())
                .questions(questionResponses)
                .build();
    }

    // =========================================================
    // API 3.10: Nộp bài và chấm điểm tự động
    // =========================================================
    @Override
    @Transactional
    public org.example.goalinproject.lms.dto.response.SubmitQuizResponse submitQuiz(
            Long quizId,
            org.example.goalinproject.lms.dto.request.SubmitQuizRequest request,
            Long userId) {
        // ... Logic giữ nguyên ...
        org.example.goalinproject.entity.AffiliateQuiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new RuntimeException("Bài kiểm tra không tồn tại"));

        java.util.List<Long> questionIds = request.getAnswers().stream()
                .map(org.example.goalinproject.lms.dto.request.SubmitQuizRequest.AnswerDto::getQuestionId)
                .toList();

        long totalQuestions = questionIds.size();
        if (totalQuestions == 0) throw new RuntimeException("Bài nộp không có câu trả lời nào");

        java.util.List<org.example.goalinproject.entity.AffiliateQuizOption> correctOptions =
                optionRepository.findByQuestionIdInAndIsCorrectTrue(questionIds);

        java.util.Map<Long, Long> correctAnswersMap = correctOptions.stream()
                .collect(java.util.stream.Collectors.toMap(
                        org.example.goalinproject.entity.AffiliateQuizOption::getQuestionId,
                        org.example.goalinproject.entity.AffiliateQuizOption::getId
                ));

        int correctCount = 0;
        for (org.example.goalinproject.lms.dto.request.SubmitQuizRequest.AnswerDto answer : request.getAnswers()) {
            Long actualCorrectId = correctAnswersMap.get(answer.getQuestionId());
            if (actualCorrectId != null && actualCorrectId.equals(answer.getSelectedOptionId())) {
                correctCount++;
            }
        }

        java.math.BigDecimal score = java.math.BigDecimal.valueOf(correctCount)
                .divide(java.math.BigDecimal.valueOf(totalQuestions), 4, java.math.RoundingMode.HALF_UP)
                .multiply(java.math.BigDecimal.valueOf(100));

        boolean isPassed = score.compareTo(java.math.BigDecimal.valueOf(quiz.getPassScore())) >= 0;

        org.example.goalinproject.entity.AffiliateQuizAttempt attempt = org.example.goalinproject.entity.AffiliateQuizAttempt.builder()
                .userId(userId)
                .quizId(quizId)
                .score(score)
                .isPassed(isPassed)
                .build();
        attemptRepository.save(attempt);

        return org.example.goalinproject.lms.dto.response.SubmitQuizResponse.builder()
                .score(score.setScale(2, java.math.RoundingMode.HALF_UP))
                .isPassed(isPassed)
                .build();
    }

    // =========================================================
    // API 3.11: LƯU CẤU HÌNH BÀI THI & CÂU HỎI CỐ ĐỊNH (UPDATE)
    // =========================================================
    @Override
    @Transactional
    public void saveQuiz(Long courseId, SaveQuizRequest request) {

        AffiliateCourse course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Khóa học không tồn tại"));

        // 1. Tìm Quiz cũ, nếu chưa có thì tạo mới
        AffiliateQuiz quiz = quizRepository.findByCourseId(courseId)
                .orElseGet(() -> AffiliateQuiz.builder().courseId(courseId).build());

        // Cập nhật thông tin cơ bản
        quiz.setTitle("Bài kiểm tra: " + course.getTitle());
        quiz.setPassScore(request.getPassScore());
        quiz.setTimeLimitMinutes(request.getTimeLimitMinutes());

        // 🌟 CẬP NHẬT LUẬT BỐC ĐỀ
        quiz.setTotalQuestions(request.getTotalQuestions() != null ? request.getTotalQuestions() : 10);

        // Chuyển List<Long> targetCategoryIds thành chuỗi "1,2,3"
        if (request.getTargetCategoryIds() != null && !request.getTargetCategoryIds().isEmpty()) {
            String catIds = request.getTargetCategoryIds().stream()
                    .map(String::valueOf).collect(Collectors.joining(","));
            quiz.setTargetCategoryIds(catIds);
        } else {
            quiz.setTargetCategoryIds(null);
        }

        // Chuyển List<String> targetLevels thành chuỗi "EASY,MEDIUM"
        if (request.getTargetLevels() != null && !request.getTargetLevels().isEmpty()) {
            quiz.setTargetLevels(String.join(",", request.getTargetLevels()));
        } else {
            quiz.setTargetLevels(null);
        }

        // Lưu bản ghi cấu hình Quiz
        quiz = quizRepository.save(quiz);

        // 2. Xóa sạch Câu hỏi và Đáp án cố định cũ (Tránh rác DB)
        List<org.example.goalinproject.entity.AffiliateQuizQuestion> oldQuestions = questionRepository.findByQuizId(quiz.getId());
        if (!oldQuestions.isEmpty()) {
            List<Long> oldQuestionIds = oldQuestions.stream().map(q -> q.getId()).toList();
            // Đảm bảo bạn đã có hàm deleteAllByQuestionIdIn trong OptionRepository nhé!
            optionRepository.deleteAllByQuestionIdIn(oldQuestionIds);
            questionRepository.deleteAll(oldQuestions);
        }

        // 3. Insert Câu hỏi và Đáp án CỐ ĐỊNH mới
        if (request.getQuestions() != null && !request.getQuestions().isEmpty()) {
            for (SaveQuizRequest.QuestionDto qDto : request.getQuestions()) {
                org.example.goalinproject.entity.AffiliateQuizQuestion question = org.example.goalinproject.entity.AffiliateQuizQuestion.builder()
                        .quizId(quiz.getId()) // Gắn chặt câu hỏi này vào Quiz hiện tại
                        .content(qDto.getContent())
                        .questionType(qDto.getQuestionType() != null ? qDto.getQuestionType() : "SINGLE_CHOICE")
                        .build();
                question = questionRepository.save(question);

                if (qDto.getOptions() != null) {
                    for (SaveQuizRequest.OptionDto oDto : qDto.getOptions()) {
                        org.example.goalinproject.entity.AffiliateQuizOption option = org.example.goalinproject.entity.AffiliateQuizOption.builder()
                                .questionId(question.getId())
                                .content(oDto.getContent())
                                .isCorrect(oDto.getIsCorrect() != null ? oDto.getIsCorrect() : false)
                                .build();
                        optionRepository.save(option);
                    }
                }
            }
        }
    }
}