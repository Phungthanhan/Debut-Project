package org.example.goalinproject.lms.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.lms.dto.request.*;
import org.example.goalinproject.lms.dto.response.*;
import org.example.goalinproject.lms.service.AffiliateGamificationService;
import org.example.goalinproject.lms.service.AffiliateLmsService;
import org.example.goalinproject.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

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
    private final AffiliateProfileRepository profileRepository;
    private final AffiliateKpiRecordRepository kpiRecordRepository;
    private final AffiliateRankRepository rankRepository;
    private final AffiliateLearningPathRepository pathRepository;
    private final AffiliatePathCourseRepository pathCourseRepository;
    private final UserRepository userRepository;
    private final AffiliateGamificationService gamificationService;

    // =========================================================
    // API 3.1: Lấy danh sách Khóa học (Admin)
    // =========================================================
    @Override
    public List<CourseResponse> getAllCourses() {
        return courseRepository.findAll().stream()
                .map(course -> CourseResponse.builder()
                        .id(course.getId())
                        .title(course.getTitle())
                        .description(course.getDescription())
                        .description(course.getDescription())
                        .isMandatory(course.getIsMandatory())
                        .thumbnailUrl(course.getThumbnailUrl())
                        .status(course.getStatus())
                        .categoryId(course.getCategoryId())
                        .completionCondition(course.getCompletionCondition()) // 🔥 THÊM DÒNG NÀY
                        .build())
                .toList();
    }

    // =========================================================
    // API: Tạo Khóa học
    // =========================================================
    @Override
    @Transactional
    public CreateCourseResponse createCourse(CreateCourseRequest request) {
        if (courseRepository.existsByTitleIgnoreCase(request.getTitle())) {
            throw new RuntimeException("Tên khóa học đã tồn tại");
        }

        Integer maxOrder = courseRepository.findMaxOrderIndex();
        int nextOrder = (maxOrder != null) ? maxOrder + 1 : 1;

        AffiliateCourse course = AffiliateCourse.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .isMandatory(request.getIsMandatory() != null ? request.getIsMandatory() : false)
                .thumbnailUrl(request.getThumbnailUrl())
                .orderIndex(nextOrder)
                .status("DRAFT")
                .categoryId(request.getCategoryId()) // 🔥 ĐÃ THÊM: Lưu ID Danh mục vào DB
                .completionCondition(request.getCompletionCondition() != null ? request.getCompletionCondition() : 90)
                .build();

        course = courseRepository.save(course);
        return CreateCourseResponse.builder().id(course.getId()).build();
    }

    // =========================================================
    // API: Cập nhật Khóa học
    // =========================================================
    @Override
    @Transactional
    public void updateCourse(Long courseId, CreateCourseRequest request) {
        AffiliateCourse course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Khóa học không tồn tại"));

        if (!course.getTitle().equalsIgnoreCase(request.getTitle()) &&
                courseRepository.existsByTitleIgnoreCase(request.getTitle())) {
            throw new RuntimeException("Tên khóa học đã tồn tại");
        }

        course.setTitle(request.getTitle());
        course.setDescription(request.getDescription());
        course.setIsMandatory(request.getIsMandatory() != null ? request.getIsMandatory() : false);
        course.setThumbnailUrl(request.getThumbnailUrl());
        course.setCategoryId(request.getCategoryId());
        course.setCompletionCondition(request.getCompletionCondition() != null ? request.getCompletionCondition() : 90);

        courseRepository.save(course);
    }

    // =========================================================
    // API: Xuất bản Khóa học
    // =========================================================
    @Override
    @Transactional
    public void publishCourse(Long courseId) {
        AffiliateCourse course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Khóa học không tồn tại"));
        course.setStatus("PUBLISHED");
        courseRepository.save(course);
    }

    // =========================================================
    // API 3.3: Lấy danh sách Bài giảng của 1 Khóa học
    // =========================================================
    @Override
    public List<LessonResponse> getLessonsByCourse(Long courseId) {
        if (!courseRepository.existsById(courseId)) {
            throw new RuntimeException("Khóa học không tồn tại");
        }

        return lessonRepository.findByCourseIdOrderByOrderIndexAsc(courseId).stream()
                .map(lesson -> LessonResponse.builder()
                        .id(lesson.getId())
                        .title(lesson.getTitle())
                        .videoUrl(lesson.getVideoUrl())
                        .contentType(lesson.getContentType())
                        .content(lesson.getContent())
                        .orderIndex(lesson.getOrderIndex())
                        .build())
                .toList();
    }

    // =========================================================
    // API 3.4: Thêm Bài giảng mới
    // =========================================================
    @Override
    @Transactional
    public CreateLessonResponse createLesson(CreateLessonRequest request) {
        if (!courseRepository.existsById(request.getCourseId())) {
            throw new RuntimeException("Khóa học không tồn tại để thêm bài giảng");
        }

        Integer maxOrder = lessonRepository.findMaxOrderIndexByCourseId(request.getCourseId());

        AffiliateLesson lesson = AffiliateLesson.builder()
                .courseId(request.getCourseId())
                .title(request.getTitle())
                .videoUrl(request.getVideoUrl())
                .contentType(request.getContentType() != null ? request.getContentType() : "VIDEO")
                .content(request.getContent())
                .orderIndex(maxOrder != null ? maxOrder + 1 : 1)
                .build();

        lesson = lessonRepository.save(lesson);

        return CreateLessonResponse.builder().id(lesson.getId()).build();
    }

    // =========================================================
    // API 3.4.1: Cập nhật Bài giảng (Admin)
    // =========================================================
    @Override
    @Transactional
    public void updateLesson(Long lessonId, UpdateLessonRequest request) {
        AffiliateLesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new RuntimeException("Bài giảng không tồn tại"));

        lesson.setTitle(request.getTitle());
        lesson.setContentType(request.getContentType() != null ? request.getContentType() : "VIDEO");
        lesson.setVideoUrl(request.getVideoUrl());
        lesson.setContent(request.getContent());

        lessonRepository.save(lesson);
    }

    // =========================================================
    // API: Xóa Bài giảng
    // =========================================================
    @Override
    @Transactional
    public void deleteLesson(Long lessonId) {
        if (!lessonRepository.existsById(lessonId)) {
            throw new RuntimeException("Bài giảng không tồn tại");
        }
        progressRepository.deleteAllByLessonId(lessonId);
        lessonRepository.deleteById(lessonId);
    }

    // =========================================================
    // API 3.5: Lấy cấu trúc Quiz của Khóa học (Admin)
    // =========================================================
    @Override
    public QuizDetailResponse getQuizByCourse(Long courseId) {
        AffiliateQuiz quiz = quizRepository.findByCourseId(courseId)
                .orElseThrow(() -> new RuntimeException("Khóa học này chưa được cấu hình bài kiểm tra (Quiz)"));

        List<AffiliateQuizQuestion> questions = questionRepository.findByQuizId(quiz.getId());

        if (questions.isEmpty()) {
            return QuizDetailResponse.builder()
                    .passScore(quiz.getPassScore())
                    .timeLimitMinutes(quiz.getTimeLimitMinutes())
                    .totalQuestions(quiz.getTotalQuestions())
                    .targetCategoryIds(quiz.getTargetCategoryIds())
                    .targetLevels(quiz.getTargetLevels())
                    .questions(Collections.emptyList())
                    .build();
        }

        List<Long> questionIds = questions.stream().map(AffiliateQuizQuestion::getId).toList();
        List<AffiliateQuizOption> allOptions = optionRepository.findByQuestionIdIn(questionIds);

        Map<Long, List<QuizOptionResponse>> optionsMap = allOptions.stream()
                .map(o -> QuizOptionResponse.builder()
                        .id(o.getId())
                        .content(o.getContent())
                        .isCorrect(o.getIsCorrect())
                        .questionId(o.getQuestionId())
                        .build())
                .collect(java.util.stream.Collectors.groupingBy(QuizOptionResponse::getQuestionId));

        List<QuizQuestionResponse> questionResponses = questions.stream()
                .map(q -> QuizQuestionResponse.builder()
                        .id(q.getId())
                        .content(q.getContent())
                        .questionType(q.getQuestionType())
                        .options(optionsMap.getOrDefault(q.getId(), Collections.emptyList()))
                        .build())
                .toList();

        return QuizDetailResponse.builder()
                .passScore(quiz.getPassScore())
                .timeLimitMinutes(quiz.getTimeLimitMinutes())
                .totalQuestions(quiz.getTotalQuestions())
                .targetCategoryIds(quiz.getTargetCategoryIds())
                .targetLevels(quiz.getTargetLevels())
                .questions(questionResponses)
                .build();
    }

    // =========================================================
    // API 3.7: Xem chi tiết & tiến độ bài giảng (Affiliate)
    // =========================================================
    @Override
    public CourseProgressDetailResponse getLessonProgressByCourse(Long courseId, Long userId) {
        List<AffiliateLesson> lessons = lessonRepository.findByCourseIdOrderByOrderIndexAsc(courseId);

        if (lessons.isEmpty()) {
            return CourseProgressDetailResponse.builder()
                    .lessons(Collections.emptyList())
                    .isPassed(false)
                    .build();
        }

        List<Long> lessonIds = lessons.stream().map(AffiliateLesson::getId).toList();
        List<AffiliateCourseProgress> progressList = progressRepository.findByUserIdAndLessonIdIn(userId, lessonIds);

        Map<Long, String> progressMap = progressList.stream()
                .collect(java.util.stream.Collectors.toMap(
                        AffiliateCourseProgress::getLessonId,
                        AffiliateCourseProgress::getStatus,
                        (existing, replacement) -> existing
                ));

        List<LessonProgressResponse> lessonResponses = lessons.stream().map(lesson ->
                LessonProgressResponse.builder()
                        .lessonId(lesson.getId())
                        .title(lesson.getTitle())
                        .videoUrl(lesson.getVideoUrl())
                        .contentType(lesson.getContentType())
                        .content(lesson.getContent())
                        .status(progressMap.getOrDefault(lesson.getId(), "NOT_STARTED"))
                        .build()
        ).toList();

        boolean isPassed = false;
        Optional<AffiliateQuiz> optionalQuiz = quizRepository.findByCourseId(courseId);

        if (optionalQuiz.isPresent()) {
            Long quizId = optionalQuiz.get().getId();
            isPassed = attemptRepository.existsByUserIdAndQuizIdAndIsPassedTrue(userId, quizId);
        }

        return CourseProgressDetailResponse.builder()
                .lessons(lessonResponses)
                .isPassed(isPassed)
                .build();
    }

    // =========================================================
    // API 3.8: Đánh dấu hoàn thành bài giảng (Affiliate)
    // =========================================================
    @Override
    @Transactional
    public void markLessonCompleted(Long lessonId, Long userId) {
        if (!lessonRepository.existsById(lessonId)) {
            throw new RuntimeException("Bài giảng không tồn tại!");
        }

        AffiliateCourseProgress progress = progressRepository.findByUserIdAndLessonId(userId, lessonId)
                .orElseGet(() -> AffiliateCourseProgress.builder()
                        .userId(userId)
                        .lessonId(lessonId)
                        .build());

        if ("COMPLETED".equals(progress.getStatus())) {
            return;
        }

        progress.setStatus("COMPLETED");
        progress.setCompletedAt(LocalDateTime.now());
        progressRepository.save(progress);

        // 🌟 ĐÃ FIX: Quét nghiệm thu lộ trình đề phòng đây là bài học cuối cùng (Hỗ trợ khóa học ko có Quiz)
        evaluatePathCompletion(userId);
        gamificationService.addExp(userId, 10, "Hoàn thành bài giảng");
    }

    // =========================================================
    // API 3.9: Bắt đầu làm Quiz (Affiliate)
    // =========================================================
    @Override
    public QuizStartResponse startQuiz(Long courseId) {
        AffiliateQuiz quiz = quizRepository.findByCourseId(courseId)
                .orElseThrow(() -> new RuntimeException("Khóa học chưa có bài kiểm tra"));

        List<AffiliateQuizQuestion> fixedQuestions = questionRepository.findByQuizId(quiz.getId());
        List<AffiliateQuizQuestion> finalQuestionList = new ArrayList<>(fixedQuestions);

        int totalRequired = quiz.getTotalQuestions() != null ? quiz.getTotalQuestions() : 10;
        int missingCount = totalRequired - fixedQuestions.size();

        if (missingCount > 0) {
            List<AffiliateQuizQuestion> bankQuestions = questionRepository.findByQuizIdIsNull();

            if (quiz.getTargetCategoryIds() != null && !quiz.getTargetCategoryIds().trim().isEmpty()) {
                List<Long> targetCats = java.util.Arrays.stream(quiz.getTargetCategoryIds().split(","))
                        .map(Long::valueOf).toList();
                bankQuestions = bankQuestions.stream()
                        .filter(q -> q.getCategoryId() != null && targetCats.contains(q.getCategoryId()))
                        .collect(java.util.stream.Collectors.toList());
            }

            if (quiz.getTargetLevels() != null && !quiz.getTargetLevels().trim().isEmpty()) {
                List<String> targetLvls = Arrays.asList(quiz.getTargetLevels().split(","));
                bankQuestions = bankQuestions.stream()
                        .filter(q -> q.getLevel() != null && targetLvls.contains(q.getLevel()))
                        .collect(java.util.stream.Collectors.toList());
            }

            Collections.shuffle(bankQuestions);
            List<AffiliateQuizQuestion> randomPicks = bankQuestions.stream().limit(missingCount).toList();
            finalQuestionList.addAll(randomPicks);
        }

        Collections.shuffle(finalQuestionList);

        List<QuizStartQuestionResponse> questionResponses = finalQuestionList.stream().map(q -> {
            List<AffiliateQuizOption> options = optionRepository.findByQuestionId(q.getId());
            Collections.shuffle(options);

            List<QuizStartOptionResponse> optionResponses = options.stream().map(o ->
                    QuizStartOptionResponse.builder()
                            .id(o.getId())
                            .content(o.getContent())
                            .build()
            ).toList();

            return QuizStartQuestionResponse.builder()
                    .id(q.getId())
                    .content(q.getContent())
                    .questionType(q.getQuestionType())
                    .options(optionResponses)
                    .build();
        }).toList();

        return QuizStartResponse.builder()
                .quizId(quiz.getId())
                .timeLimit(quiz.getTimeLimitMinutes())
                .questions(questionResponses)
                .build();
    }

    // =========================================================
    // API 3.10: Nộp bài và chấm điểm tự động (ĐÃ VÁ LỖ HỔNG)
    // =========================================================
    @Override
    @Transactional
    public SubmitQuizResponse submitQuiz(Long quizId, SubmitQuizRequest request, Long userId) {

        AffiliateQuiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new RuntimeException("Bài kiểm tra không tồn tại"));

        // 🔥 FIX BẢO MẬT 1: Chặn Hack nhân bản Payload bằng cách lọc QuestionId trùng lặp
        Map<Long, SubmitQuizRequest.AnswerDto> uniqueAnswers = new HashMap<>();
        if (request.getAnswers() != null) {
            for (var ans : request.getAnswers()) {
                uniqueAnswers.put(ans.getQuestionId(), ans); // Nếu cố tình gửi trùng, câu sau sẽ đè câu trước
            }
        }
        List<SubmitQuizRequest.AnswerDto> userAnswers = new ArrayList<>(uniqueAnswers.values());

        // 🔥 FIX BẢO MẬT 2 & 3: Mô phỏng lại logic của startQuiz để biết chính xác hệ thống đã nhả bao nhiêu câu
        List<AffiliateQuizQuestion> fixedQuestions = questionRepository.findByQuizId(quizId);
        int totalRequired = quiz.getTotalQuestions() != null ? quiz.getTotalQuestions() : 10;

        int totalActualQuestions = fixedQuestions.size();
        int missingCount = totalRequired - fixedQuestions.size();

        if (missingCount > 0) {
            List<AffiliateQuizQuestion> bankQuestions = questionRepository.findByQuizIdIsNull();

            // Lọc theo Category
            if (quiz.getTargetCategoryIds() != null && !quiz.getTargetCategoryIds().trim().isEmpty()) {
                List<Long> targetCats = java.util.Arrays.stream(quiz.getTargetCategoryIds().split(","))
                        .map(Long::valueOf).toList();
                bankQuestions = bankQuestions.stream()
                        .filter(q -> q.getCategoryId() != null && targetCats.contains(q.getCategoryId()))
                        .toList();
            }

            // Lọc theo Level
            if (quiz.getTargetLevels() != null && !quiz.getTargetLevels().trim().isEmpty()) {
                List<String> targetLvls = Arrays.asList(quiz.getTargetLevels().split(","));
                bankQuestions = bankQuestions.stream()
                        .filter(q -> q.getLevel() != null && targetLvls.contains(q.getLevel()))
                        .toList();
            }

            // Cộng thêm số lượng câu bốc được thực tế (không vượt quá số lượng còn lại trong ngân hàng)
            totalActualQuestions += Math.min(missingCount, bankQuestions.size());
        }

        if (totalActualQuestions <= 0) {
            throw new RuntimeException("Hệ thống không đủ câu hỏi để tạo bài thi.");
        }

        // --- Bắt đầu chấm điểm ---
        List<Long> questionIds = userAnswers.stream()
                .map(SubmitQuizRequest.AnswerDto::getQuestionId)
                .toList();

        List<AffiliateQuizOption> allCorrectOptions = optionRepository.findByQuestionIdInAndIsCorrectTrue(questionIds);

        Map<Long, Set<Long>> correctMap = allCorrectOptions.stream()
                .collect(java.util.stream.Collectors.groupingBy(
                        AffiliateQuizOption::getQuestionId,
                        java.util.stream.Collectors.mapping(AffiliateQuizOption::getId, java.util.stream.Collectors.toSet())
                ));

        int correctCount = 0;
        for (var answer : userAnswers) {
            Set<Long> correctOptionIds = correctMap.get(answer.getQuestionId());
            List<Long> userSelectedIds = answer.getSelectedOptionIds();

            if (correctOptionIds != null && userSelectedIds != null) {
                Set<Long> userSelectionSet = new HashSet<>(userSelectedIds);
                if (userSelectionSet.equals(correctOptionIds)) {
                    correctCount++;
                }
            }
        }

        // 🔥 CÔNG THỨC TÍNH ĐIỂM (Đã hoàn hảo)
        double rawScore = ((double) correctCount / totalActualQuestions) * 100;

        // Chốt chặn vật lý bảo hiểm kép
        if (rawScore > 100.0) {
            rawScore = 100.0;
        }

        java.math.BigDecimal finalScore = java.math.BigDecimal.valueOf(rawScore)
                .setScale(2, java.math.RoundingMode.HALF_UP);

        boolean isPassed = finalScore.doubleValue() >= quiz.getPassScore();

        // --- Lưu lịch sử Attempt ---
        AffiliateQuizAttempt attempt = AffiliateQuizAttempt.builder()
                .userId(userId)
                .quizId(quizId)
                .score(finalScore)
                .isPassed(isPassed)
                .build();
        attemptRepository.save(attempt);

        // --- Xử lý Pass & Gamification ---
        if (isPassed) {
            AffiliateCourseProgress progress = progressRepository.findFirstByUserIdAndCourseIdAndLessonIdIsNull(userId, quiz.getCourseId());
            boolean isFirstTimePass = false;

            if (progress == null) {
                progress = AffiliateCourseProgress.builder()
                        .userId(userId)
                        .courseId(quiz.getCourseId())
                        .lessonId(null)
                        .status("COMPLETED")
                        .completedAt(LocalDateTime.now())
                        .build();
                isFirstTimePass = true; // Lần đầu tiên thi đậu
            } else {
                if (!"COMPLETED".equals(progress.getStatus())) {
                    isFirstTimePass = true; // Đã từng rớt, nay thi đậu
                }
                progress.setStatus("COMPLETED");
                progress.setCompletedAt(LocalDateTime.now());
            }

            progressRepository.save(progress);
            evaluatePathCompletion(userId);

            if (isFirstTimePass) {
                gamificationService.addExp(userId, 50, "Vượt qua bài kiểm tra");

                if (finalScore.doubleValue() == 100.0) {
                    gamificationService.awardBadge(userId, 2);
                }
            }
        }

        return SubmitQuizResponse.builder()
                .score(finalScore)
                .isPassed(isPassed)
                .build();
    }

    @Override
    @Transactional
    public void saveQuiz(Long courseId, SaveQuizRequest request) {
        AffiliateCourse course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Khóa học không tồn tại"));

        AffiliateQuiz quiz = quizRepository.findByCourseId(courseId)
                .orElseGet(() -> AffiliateQuiz.builder().courseId(courseId).build());

        quiz.setTitle("Bài kiểm tra: " + course.getTitle());
        quiz.setPassScore(request.getPassScore());
        quiz.setTimeLimitMinutes(request.getTimeLimitMinutes());

        if (request.getTotalQuestions() != null) {
            quiz.setTotalQuestions(request.getTotalQuestions());
        }

        if (request.getTargetCategoryIds() != null && !request.getTargetCategoryIds().isEmpty()) {
            String categoryIdsStr = request.getTargetCategoryIds().stream()
                    .map(String::valueOf)
                    .collect(java.util.stream.Collectors.joining(","));
            quiz.setTargetCategoryIds(categoryIdsStr);
        } else {
            quiz.setTargetCategoryIds(null);
        }

        if (request.getTargetLevels() != null && !request.getTargetLevels().isEmpty()) {
            String levelsStr = String.join(",", request.getTargetLevels());
            quiz.setTargetLevels(levelsStr);
        } else {
            quiz.setTargetLevels(null);
        }

        quiz = quizRepository.save(quiz);

        List<AffiliateQuizQuestion> oldQuestions = questionRepository.findByQuizId(quiz.getId());
        if (!oldQuestions.isEmpty()) {
            List<Long> oldQuestionIds = oldQuestions.stream().map(AffiliateQuizQuestion::getId).toList();
            optionRepository.deleteAllByQuestionIdIn(oldQuestionIds);
            questionRepository.deleteAll(oldQuestions);
        }

        if (request.getQuestions() != null) {
            for (SaveQuizRequest.QuestionDto qDto : request.getQuestions()) {
                AffiliateQuizQuestion question = AffiliateQuizQuestion.builder()
                        .quizId(quiz.getId())
                        .content(qDto.getContent())
                        .questionType(qDto.getQuestionType() != null ? qDto.getQuestionType() : "SINGLE_CHOICE")
                        .build();
                question = questionRepository.save(question);

                if (qDto.getOptions() != null) {
                    for (SaveQuizRequest.OptionDto oDto : qDto.getOptions()) {
                        AffiliateQuizOption option = AffiliateQuizOption.builder()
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

    // =========================================================
    // API CỦA TƯỜNG: Ping 10s lưu tiến độ học (Chống tua video)
    // =========================================================
    @Override
    @Transactional
    public void pingLessonProgress(Long lessonId, PingProgressRequest request, Long userId) {

        AffiliateCourseProgress progress = progressRepository.findByUserIdAndLessonId(userId, lessonId)
                .orElseGet(() -> AffiliateCourseProgress.builder()
                        .userId(userId)
                        .lessonId(lessonId)
                        .status("IN_PROGRESS")
                        .accumulatedSeconds(0)
                        .build());

        if ("COMPLETED".equals(progress.getStatus())) {
            return;
        }

        int currentSeconds = progress.getAccumulatedSeconds() != null ? progress.getAccumulatedSeconds() : 0;
        progress.setAccumulatedSeconds(currentSeconds + 10);

        boolean justCompleted = false; // 🌟 ĐÃ FIX: Cờ kiểm tra trạng thái vừa hoàn thành

        if (request.getTotalDurationInSeconds() != null && request.getTotalDurationInSeconds() > 0) {

            // Tìm bài giảng để suy ra khóa học
            org.example.goalinproject.entity.AffiliateLesson lesson = lessonRepository.findById(lessonId)
                    .orElseThrow(() -> new RuntimeException("Bài giảng không tồn tại"));

            // Tìm khóa học để lấy % completion_condition
            org.example.goalinproject.entity.AffiliateCourse course = courseRepository.findById(lesson.getCourseId())
                    .orElseThrow(() -> new RuntimeException("Khóa học không tồn tại"));

            // Lấy phần trăm (nếu null thì fallback về 90)
            int conditionPercent = course.getCompletionCondition() != null ? course.getCompletionCondition() : 90;

            // Tính số giây yêu cầu dựa trên % động
            int requiredSeconds = (int) (request.getTotalDurationInSeconds() * (conditionPercent / 100.0));

            if (progress.getAccumulatedSeconds() >= requiredSeconds) {
                progress.setStatus("COMPLETED");
                progress.setCompletedAt(LocalDateTime.now());
                justCompleted = true;
            }
        }

        progressRepository.save(progress);

        // 🌟 ĐÃ FIX: Gọi nghiệm thu lộ trình nếu bài video này vừa xem xong
        if (justCompleted) {
            evaluatePathCompletion(userId);
            gamificationService.addExp(userId, 10, "Hoàn thành bài giảng (Video)");
        }
    }

    // =========================================================
    // API: LẤY DANH SÁCH KHÓA HỌC (Đã đồng bộ logic Khóa/Mở)
    // =========================================================
    @Override
    public List<AffiliateCourseListResponse> getCoursesForAffiliate(Long currentUserId) {
        AffiliateProfile profile = profileRepository.findByUserId(currentUserId);

        List<AffiliatePathCourse> pathCourses = (profile != null && profile.getLearningPathId() != null)
                ? pathCourseRepository.findByPathIdOrderByOrderIndexAsc(profile.getLearningPathId())
                : Collections.emptyList();

        Long currentLockedFromCourseId = null;
        boolean hasFoundLock = false;

        for (AffiliatePathCourse pc : pathCourses) {
            if (pc.getIsMandatory() && !"COMPLETED".equals(checkCourseStatus(currentUserId, pc.getCourseId()))) {
                currentLockedFromCourseId = pc.getCourseId();
                hasFoundLock = true;
                break;
            }
        }

        List<AffiliateCourse> allPublished = courseRepository.findAll().stream()
                .filter(c -> "PUBLISHED".equals(c.getStatus())).toList();

        List<AffiliateCourseListResponse> response = new ArrayList<>();

        for (AffiliateCourse course : allPublished) {
            boolean isUnlocked = true;

            Optional<AffiliatePathCourse> inPath = pathCourses.stream()
                    .filter(pc -> pc.getCourseId().equals(course.getId())).findFirst();

            if (inPath.isPresent()) {
                if (hasFoundLock && inPath.get().getOrderIndex() > getOrderIndexOfCourse(pathCourses, currentLockedFromCourseId)) {
                    isUnlocked = false;
                }
            }

            int progressInt = calculateCourseProgressInternal(currentUserId, course.getId());
            int safeProgress = Math.max(0, Math.min(100, progressInt));

            response.add(AffiliateCourseListResponse.builder()
                    .id(course.getId())
                    .title(course.getTitle())
                    .thumbnailUrl(course.getThumbnailUrl())
                    .progress(safeProgress + "%")
                    .isUnlocked(isUnlocked)
                    .completionCondition(course.getCompletionCondition() != null ? course.getCompletionCondition() : 90)
                    .build());
        }
        return response;
    }

    // =========================================================
    // HÀM 2: THAY THẾ TÍNH % TIẾN ĐỘ KHÓA HỌC (ÉP VỀ 99%)
    // =========================================================
    private int calculateCourseProgressInternal(Long userId, Long courseId) {
        if (isCourseFullyCompleted(courseId, userId)) {
            return 100;
        }

        long totalLessons = lessonRepository.countByCourseId(courseId);
        if (totalLessons == 0) return 0;

        long completedLessons = progressRepository.countCompletedLessonsByCourse(userId, courseId);
        int progress = (int) ((completedLessons * 100) / totalLessons);

        if (progress >= 100) {
            return 99;
        }

        return progress;
    }

    // =========================================================
    // HÀM HELPER HỖ TRỢ: Kiểm tra hoàn thành 100% (Xem hết + Pass Test)
    // =========================================================
    private boolean isCourseFullyCompleted(Long courseId, Long userId) {
        List<AffiliateLesson> lessons = lessonRepository.findByCourseIdOrderByOrderIndexAsc(courseId);
        boolean allLessonsDone = true;

        if (!lessons.isEmpty()) {
            List<Long> lessonIds = lessons.stream().map(AffiliateLesson::getId).toList();
            long completedCount = progressRepository.countByUserIdAndLessonIdInAndStatus(userId, lessonIds, "COMPLETED");
            allLessonsDone = (completedCount == lessons.size());
        }

        boolean quizPassed = true;
        Optional<AffiliateQuiz> quizOpt = quizRepository.findByCourseId(courseId);
        if (quizOpt.isPresent()) {
            quizPassed = attemptRepository.existsByUserIdAndQuizIdAndIsPassedTrue(userId, quizOpt.get().getId());
        }

        return allLessonsDone && quizPassed;
    }

    // =========================================================
    // API CỦA TƯỜNG (MODULE 5): Dashboard Cá nhân (All-in-One)
    // =========================================================
    @Override
    public AffiliateDashboardResponse getPersonalDashboard(Long userId) {

        // 1. Lấy các thông số cơ bản (Giữ nguyên)
        java.math.BigDecimal highestScore = java.math.BigDecimal.ZERO;
        Optional<AffiliateQuizAttempt> bestAttempt = attemptRepository.findTopByUserIdOrderByScoreDesc(userId);
        if (bestAttempt.isPresent()) {
            highestScore = bestAttempt.get().getScore();
        }

        java.math.BigDecimal currentKpi = java.math.BigDecimal.ZERO;
        String currentRank = "Chưa có hạng";

        Optional<AffiliateKpiRecord> kpiOpt = kpiRecordRepository.findTopByUserIdOrderByIdDesc(userId);
        if (kpiOpt.isPresent() && kpiOpt.get().getCurrentValue() != null) {
            currentKpi = kpiOpt.get().getCurrentValue();
        }

        Optional<AffiliateProfile> profileOpt = profileRepository.findById(userId);
        if (profileOpt.isPresent() && profileOpt.get().getRankId() != null) {
            Optional<AffiliateRank> rankOpt = rankRepository.findById(profileOpt.get().getRankId());
            if (rankOpt.isPresent()) {
                currentRank = rankOpt.get().getName();
            }
        }

        int passedQuizzes = (int) attemptRepository.countByUserIdAndIsPassedTrue(userId);

        // 2. Lọc đếm khóa học bắt buộc theo ĐÚNG LỘ TRÌNH (Learning Path)
        int totalMandatory = 0;
        int completedMandatory = 0;

        if (profileOpt.isPresent() && profileOpt.get().getLearningPathId() != null) {
            List<AffiliatePathCourse> pathCourses = pathCourseRepository.findByPathIdOrderByOrderIndexAsc(profileOpt.get().getLearningPathId());
            for (AffiliatePathCourse pc : pathCourses) {
                if (Boolean.TRUE.equals(pc.getIsMandatory())) {
                    totalMandatory++; // Tổng số khóa bắt buộc
                    if (isCourseFullyCompleted(pc.getCourseId(), userId)) {
                        completedMandatory++; // Đã hoàn thành
                    }
                }
            }
        }

        // 🔥 3. FIX 104%: Tính % Tiến độ chuẩn xác dựa trên số khóa bắt buộc đã hoàn thành
        String overallProgress = "0%";
        if (totalMandatory > 0) {
            // Ví dụ: 4/4 * 100 = 100
            int percentage = (completedMandatory * 100) / totalMandatory;

            // Ép chặt không bao giờ vượt 100% (Cho dù hệ thống có lỗi lặp log)
            percentage = Math.min(100, Math.max(0, percentage));

            overallProgress = percentage + "%";
        }

        return AffiliateDashboardResponse.builder()
                .totalMandatoryCourses(totalMandatory)
                .completedMandatoryCourses(completedMandatory)
                .overallLearningProgress(overallProgress)
                .highestQuizScore(highestScore)
                .passedQuizzesCount(passedQuizzes)
                .currentKpiValue(currentKpi)
                .currentRank(currentRank)
                .build();
    }

    // =========================================================
    // API: TẠO LỘ TRÌNH HỌC TẬP (ADMIN)
    // =========================================================
    @Override
    public LearningPathResponse createLearningPath(CreatePathRequest request) {
        AffiliateLearningPath path = AffiliateLearningPath.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .durationDays(request.getDurationDays() != null ? request.getDurationDays() : 0)
                .status("ACTIVE")
                .build();

        path = pathRepository.save(path);

        return LearningPathResponse.builder()
                .id(path.getId())
                .title(path.getTitle())
                .description(path.getDescription())
                .status(path.getStatus())
                .build();
    }

    // =========================================================
    // API: GẮN KHÓA HỌC VÀO LỘ TRÌNH (ADMIN)
    // =========================================================
    @Override
    public void addCourseToPath(Long pathId, AddCourseToPathRequest request) {
        if (!pathRepository.existsById(pathId)) {
            throw new RuntimeException("Lộ trình học tập không tồn tại!");
        }

        if (!courseRepository.existsById(request.getCourseId())) {
            throw new RuntimeException("Khóa học không tồn tại!");
        }

        Integer maxOrder = pathCourseRepository.findMaxOrderIndexByPathId(pathId);
        int nextOrder = (maxOrder == null) ? 1 : maxOrder + 1;

        AffiliatePathCourse pathCourse = AffiliatePathCourse.builder()
                .pathId(pathId)
                .courseId(request.getCourseId())
                .orderIndex(nextOrder)
                .isMandatory(request.getIsMandatory())
                .build();

        pathCourseRepository.save(pathCourse);
    }

    // =========================================================
    // API USER: LẤY LỘ TRÌNH HỌC TẬP CỦA TÔI
    // =========================================================
    @Override
    public MyLearningPathResponse getMyLearningPath(Long currentUserId) {
        AffiliateProfile profile = profileRepository.findByUserId(currentUserId);

        if (profile == null || profile.getLearningPathId() == null) {
            return null;
        }

        AffiliateLearningPath path = pathRepository.findById(profile.getLearningPathId())
                .orElseThrow(() -> new RuntimeException("Lộ trình học tập không tồn tại"));

        List<AffiliatePathCourse> pathCourses = pathCourseRepository.findByPathIdOrderByOrderIndexAsc(path.getId());
        List<PathCourseDto> courseDtos = new ArrayList<>();

        int completedMandatoryCount = 0;
        int totalMandatory = 0;

        Long currentLockedFromCourseId = null;
        boolean hasFoundLock = false;

        for (AffiliatePathCourse pc : pathCourses) {
            if (pc.getIsMandatory()) totalMandatory++;

            String status = checkCourseStatus(currentUserId, pc.getCourseId());
            if ("COMPLETED".equals(status) && pc.getIsMandatory()) {
                completedMandatoryCount++;
            } else if (pc.getIsMandatory() && !hasFoundLock) {
                currentLockedFromCourseId = pc.getCourseId();
                hasFoundLock = true;
            }
        }

        for (AffiliatePathCourse pc : pathCourses) {
            AffiliateCourse course = courseRepository.findById(pc.getCourseId()).orElse(null);
            if (course == null) continue;

            String courseStatus = checkCourseStatus(currentUserId, course.getId());

            boolean isUnlocked = true;
            if (hasFoundLock && pc.getOrderIndex() > getOrderIndexOfCourse(pathCourses, currentLockedFromCourseId)) {
                isUnlocked = false;
            }

            courseDtos.add(PathCourseDto.builder()
                    .courseId(course.getId())
                    .title(course.getTitle())
                    .thumbnailUrl(course.getThumbnailUrl())
                    .orderIndex(pc.getOrderIndex())
                    .isMandatory(pc.getIsMandatory())
                    .isUnlocked(isUnlocked)
                    .status(courseStatus)
                    .build());
        }

        int progressPercent = (totalMandatory == 0) ? 0 : (completedMandatoryCount * 100) / totalMandatory;
        progressPercent = Math.max(0, Math.min(100, progressPercent));

        // 🌟 ĐÃ FIX: Mapping dữ liệu trả về Frontend
        return MyLearningPathResponse.builder()
                .pathId(path.getId())
                .title(path.getTitle())
                .description(path.getDescription())
                .progressPercent(progressPercent)
                .courses(courseDtos)
                .isCompletedIntro(profile.getIsCompletedIntro())
                .pathDeadlineAt(profile.getPathDeadlineAt())
                .build();
    }

    // =========================================================
    // HÀM PHỤ TRỢ: Lấy thứ tự của 1 khóa học trong lộ trình
    // =========================================================
    private int getOrderIndexOfCourse(List<AffiliatePathCourse> pathCourses, Long courseId) {
        if (courseId == null) return 999;
        for (AffiliatePathCourse pc : pathCourses) {
            if (pc.getCourseId().equals(courseId)) {
                return pc.getOrderIndex();
            }
        }
        return 999;
    }

    // =========================================================
    // HÀM 1: THAY THẾ LOGIC CHECK TRẠNG THÁI KHÓA HỌC
    // =========================================================
    private String checkCourseStatus(Long userId, Long courseId) {
        if (isCourseFullyCompleted(courseId, userId)) {
            return "COMPLETED";
        }

        boolean hasStartedLearning = progressRepository.hasStartedCourse(userId, courseId);
        if (hasStartedLearning) {
            return "IN_PROGRESS";
        }

        return "NOT_STARTED";
    }

    // =========================================================
    // API ADMIN: LẤY DANH SÁCH TẤT CẢ LỘ TRÌNH
    // =========================================================
    @Override
    public List<LearningPathResponse> getAllPaths() {
        return pathRepository.findAll().stream()
                .map(path -> LearningPathResponse.builder()
                        .id(path.getId())
                        .title(path.getTitle())
                        .description(path.getDescription())
                        .status(path.getStatus())
                        .build())
                .toList();
    }

    // =========================================================
    // API ADMIN: LẤY DANH SÁCH KHÓA HỌC CỦA 1 LỘ TRÌNH
    // =========================================================
    @Override
    public List<CourseResponse> getCoursesByPath(Long pathId) {
        if (!pathRepository.existsById(pathId)) {
            throw new RuntimeException("Lộ trình không tồn tại");
        }

        List<AffiliatePathCourse> pathCourses = pathCourseRepository.findByPathIdOrderByOrderIndexAsc(pathId);

        return pathCourses.stream()
                .map(pc -> {
                    AffiliateCourse course = courseRepository.findById(pc.getCourseId()).orElse(null);
                    if (course == null) return null;

                    return CourseResponse.builder()
                            .id(course.getId())
                            .title(course.getTitle())
                            .isMandatory(pc.getIsMandatory())
                            .description(course.getDescription())
                            .thumbnailUrl(course.getThumbnailUrl())
                            .status(course.getStatus())
                            .build();
                })
                .filter(Objects::nonNull)
                .toList();
    }

    // =========================================================
    // API ADMIN: LẤY DANH SÁCH NHÂN SỰ IN-HOUSE ĐỂ ĐIỀU PHỐI
    // =========================================================
    @Override
    public List<AffiliateProfileResponse> getAllAffiliatesWithPaths() {
        List<User> employees = userRepository.findAvailableOperators();

        return employees.stream()
                .map(user -> {
                    AffiliateProfile profile = profileRepository.findByUserId(user.getId());

                    String pathName = "Chưa gán";
                    Long pathId = null;
                    String phone = "N/A";
                    Boolean isCompletedIntro = false;
                    LocalDateTime pathDeadlineAt = null;

                    if (profile != null) {
                        phone = profile.getPhone() != null ? profile.getPhone() : "N/A";
                        isCompletedIntro = profile.getIsCompletedIntro() != null ? profile.getIsCompletedIntro() : false;
                        pathDeadlineAt = profile.getPathDeadlineAt();

                        if (profile.getLearningPathId() != null) {
                            pathId = profile.getLearningPathId();
                            pathName = pathRepository.findById(profile.getLearningPathId())
                                    .map(AffiliateLearningPath::getTitle)
                                    .orElse("Chưa gán");
                        }
                    }

                    String displayName = user.getFullName() != null ? user.getFullName() : user.getEmail();

                    // 🌟 ĐÃ FIX: Mapping dữ liệu xuống Frontend
                    return AffiliateProfileResponse.builder()
                            .userId(user.getId())
                            .fullName(displayName)
                            .phone(phone)
                            .currentPathId(pathId)
                            .currentPathName(pathName)
                            .isCompletedIntro(isCompletedIntro)
                            .pathDeadlineAt(pathDeadlineAt)
                            .build();
                })
                .toList();
    }

    // =========================================================
    // API ADMIN: GÁN HOẶC GỠ LỘ TRÌNH CHO NHÂN SỰ (GÁN LẺ)
    // =========================================================
    @Override
    @Transactional
    public void assignPathToAffiliate(AssignPathRequest request) {
        AffiliateLearningPath path = null;
        if (request.getPathId() != null) {
            path = pathRepository.findById(request.getPathId())
                    .orElseThrow(() -> new RuntimeException("Lộ trình học tập không tồn tại!"));
        }

        AffiliateProfile profile = profileRepository.findByUserId(request.getUserId());
        if (profile == null) {
            User user = userRepository.findById(request.getUserId())
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy Nhân sự này trong hệ thống!"));

            profile = AffiliateProfile.builder()
                    .userId(user.getId())
                    .fullName(user.getFullName() != null ? user.getFullName() : user.getEmail())
                    .isCompletedIntro(false)
                    .build();
        }

        profile.setLearningPathId(request.getPathId());

        if (path != null && path.getDurationDays() != null && path.getDurationDays() > 0) {
            profile.setPathAssignedAt(LocalDateTime.now());
            profile.setPathDeadlineAt(LocalDateTime.now().plusDays(path.getDurationDays()));
        } else {
            profile.setPathAssignedAt(null);
            profile.setPathDeadlineAt(null);
        }

        profileRepository.save(profile);
    }

    // =========================================================
    // API ADMIN: GÁN HOẶC GỠ LỘ TRÌNH HÀNG LOẠT CHO NHÂN SỰ
    // =========================================================
    @Override
    @Transactional
    public void bulkAssignPathToAffiliates(BulkAssignPathRequest request) {
        if (request.getUserIds() == null || request.getUserIds().isEmpty()) {
            throw new RuntimeException("Danh sách Nhân sự trống!");
        }

        AffiliateLearningPath path = null;
        if (request.getPathId() != null) {
            path = pathRepository.findById(request.getPathId())
                    .orElseThrow(() -> new RuntimeException("Lộ trình học tập không tồn tại!"));
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime deadline = (path != null && path.getDurationDays() != null && path.getDurationDays() > 0)
                ? now.plusDays(path.getDurationDays()) : null;

        for (Long userId : request.getUserIds()) {
            AffiliateProfile profile = profileRepository.findByUserId(userId);

            if (profile == null) {
                User user = userRepository.findById(userId).orElse(null);
                if (user != null) {
                    profile = AffiliateProfile.builder()
                            .userId(userId)
                            .fullName(user.getFullName() != null ? user.getFullName() : user.getEmail())
                            .isCompletedIntro(false)
                            .build();
                }
            }

            if (profile != null) {
                profile.setLearningPathId(request.getPathId());

                if (deadline != null) {
                    profile.setPathAssignedAt(now);
                    profile.setPathDeadlineAt(deadline);
                } else {
                    profile.setPathAssignedAt(null);
                    profile.setPathDeadlineAt(null);
                }

                profileRepository.save(profile);
            }
        }
    }

    // =========================================================
    // API ADMIN: XÓA KHÓA HỌC KHỎI LỘ TRÌNH
    // =========================================================
    @Override
    @Transactional
    public void removeCourseFromPath(Long pathId, Long courseId) {
        pathCourseRepository.deleteByPathIdAndCourseId(pathId, courseId);

        List<AffiliatePathCourse> remainingCourses = pathCourseRepository.findByPathIdOrderByOrderIndexAsc(pathId);
        for (int i = 0; i < remainingCourses.size(); i++) {
            remainingCourses.get(i).setOrderIndex(i + 1);
        }
        pathCourseRepository.saveAll(remainingCourses);
    }

    // =========================================================
    // API ADMIN: ĐỔI VỊ TRÍ KHÓA HỌC TRONG LỘ TRÌNH
    // =========================================================
    @Override
    @Transactional
    public void swapCourseOrderInPath(Long pathId, Long courseId, String direction) {
        List<AffiliatePathCourse> pathCourses = pathCourseRepository.findByPathIdOrderByOrderIndexAsc(pathId);

        int currentIndex = -1;
        for (int i = 0; i < pathCourses.size(); i++) {
            if (pathCourses.get(i).getCourseId().equals(courseId)) {
                currentIndex = i;
                break;
            }
        }

        if (currentIndex == -1) return;

        int targetIndex = "UP".equalsIgnoreCase(direction) ? currentIndex - 1 : currentIndex + 1;

        if (targetIndex >= 0 && targetIndex < pathCourses.size()) {
            AffiliatePathCourse currentItem = pathCourses.get(currentIndex);
            AffiliatePathCourse targetItem = pathCourses.get(targetIndex);

            Integer tempOrder = currentItem.getOrderIndex();
            currentItem.setOrderIndex(targetItem.getOrderIndex());
            targetItem.setOrderIndex(tempOrder);

            pathCourseRepository.saveAll(Arrays.asList(currentItem, targetItem));
        }
    }

    @Override
    @Transactional
    public void hideCourse(Long courseId) {
        AffiliateCourse course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Khóa học không tồn tại"));

        // 🌟 BỔ SUNG LOGIC VALIDATE: Kiểm tra xem có người đang học không
        // Bước 1: Lấy tất cả ID bài giảng thuộc khóa học này
        List<AffiliateLesson> lessons = lessonRepository.findByCourseIdOrderByOrderIndexAsc(courseId);

        if (!lessons.isEmpty()) {
            List<Long> lessonIds = lessons.stream().map(AffiliateLesson::getId).toList();

            // Bước 2: Đếm số lượng học viên đã có tiến độ (bấm vào xem video) trong các bài này
            long learnersCount = progressRepository.countByLessonIdIn(lessonIds);

            // Nếu có người học -> Báo lỗi chặn ngay lập tức
            if (learnersCount > 0) {
                throw new RuntimeException("Không thể ẩn! Đang có nhân viên nội bộ tham gia học khóa này.");
            }
        }
        course.setStatus("HIDDEN");
        courseRepository.save(course);
    }

    // =========================================================
    // 🔥 LOGIC AUTOMATION: XỬ LÝ KHI CÓ AFFILIATE MỚI ĐĂNG KÝ
    // =========================================================
    @Override
    @Transactional
    public void handleNewAffiliateRegistration(Long userId) {
        AffiliateProfile profile = profileRepository.findByUserId(userId);

        if (profile == null) {
            profile = AffiliateProfile.builder()
                    .userId(userId)
                    .fullName("CTV Mới Tự Động")
                    .isCompletedIntro(false)
                    .build();
        }

        if (Boolean.FALSE.equals(profile.getIsCompletedIntro()) && profile.getLearningPathId() == null) {
            Optional<AffiliateLearningPath> defaultPathOpt = pathRepository.findByIsDefaultForAffiliateTrue();

            if (defaultPathOpt.isPresent()) {
                AffiliateLearningPath defaultPath = defaultPathOpt.get();
                profile.setLearningPathId(defaultPath.getId());

                if (defaultPath.getDurationDays() != null && defaultPath.getDurationDays() > 0) {
                    profile.setPathAssignedAt(LocalDateTime.now());
                    profile.setPathDeadlineAt(LocalDateTime.now().plusDays(defaultPath.getDurationDays()));
                }
            }
        }

        profileRepository.save(profile);
    }

    // =========================================================
    // 🔥 LOGIC AUTOMATION: NGHIỆM THU VÀ LẬT CỜ HOÀN THÀNH LỘ TRÌNH
    // =========================================================
    @Override
    @Transactional
    public void evaluatePathCompletion(Long userId) {
        AffiliateProfile profile = profileRepository.findByUserId(userId);

        if (profile == null || Boolean.TRUE.equals(profile.getIsCompletedIntro()) || profile.getLearningPathId() == null) {
            return;
        }

        List<AffiliatePathCourse> pathCourses = pathCourseRepository.findByPathIdOrderByOrderIndexAsc(profile.getLearningPathId());
        if (pathCourses.isEmpty()) return;

        boolean isAllCompleted = true;

        for (AffiliatePathCourse pc : pathCourses) {
            // 🌟 ĐÃ FIX: Chỉ bắt buộc check những khóa isMandatory = true
            if (Boolean.FALSE.equals(pc.getIsMandatory())) {
                continue;
            }

            // 🌟 ĐÃ FIX: Dùng chung thước đo với giao diện (Hỗ trợ khóa học KHÔNG CÓ BÀI THI)
            if (!isCourseFullyCompleted(pc.getCourseId(), userId)) {
                isAllCompleted = false;
                break;
            }
        }

        if (isAllCompleted) {
            profile.setIsCompletedIntro(true);
            profileRepository.save(profile);
            System.out.println("🎉 CHÚC MỪNG! User ID: " + userId + " đã hoàn thành Lộ trình! Cờ đã nảy thành TRUE!");
        }
    }

    // =========================================================
    // API ADMIN: GIA HẠN / SỬA DEADLINE CHO 1 NHÂN SỰ
    // =========================================================
    @Override
    @Transactional
    public void extendAffiliateDeadline(Long userId, ExtendDeadlineRequest request) {
        AffiliateProfile profile = profileRepository.findByUserId(userId);

        if (profile == null || profile.getLearningPathId() == null) {
            throw new RuntimeException("Nhân sự này chưa được gán Lộ trình nào!");
        }

        if (Boolean.TRUE.equals(profile.getIsCompletedIntro())) {
            throw new RuntimeException("Nhân sự này đã hoàn thành lộ trình, không cần gia hạn!");
        }

        profile.setPathDeadlineAt(request.getNewDeadline());
        profileRepository.save(profile);
    }
}