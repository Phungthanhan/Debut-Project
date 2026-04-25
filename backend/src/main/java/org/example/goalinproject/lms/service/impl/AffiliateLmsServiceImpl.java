package org.example.goalinproject.lms.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.affiliate.dto.response.AffiliateProfileResponse;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.lms.dto.request.*;
import org.example.goalinproject.lms.dto.response.*;
import org.example.goalinproject.lms.enums.BadgeTrigger;
import org.example.goalinproject.lms.service.AffiliateGamificationService;
import org.example.goalinproject.lms.service.AffiliateLmsService;
import org.example.goalinproject.lms.service.CertificateService;
import org.example.goalinproject.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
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
    private final AffiliateProfileRepository profileRepository;
    private final AffiliateKpiRecordRepository kpiRecordRepository;
    private final AffiliateRankRepository rankRepository;
    private final AffiliateLearningPathRepository pathRepository;
    private final AffiliatePathCourseRepository pathCourseRepository;
    private final AffiliateQuizEssayAnswerRepository essayAnswerRepository;
    private final AffiliateUserBadgeRepository userBadgeRepository;
    private final UserRepository userRepository;
    private final AffiliateGamificationService gamificationService;
    private final LmsCertificateRepository certificateRepository;
    // 🔥 THÊM DÒNG NÀY ĐỂ GỌI API CHỨNG CHỈ
    private final CertificateService certificateService;
    private final AffiliateBadgeRepository affiliateBadgeRepository;

    @Override
    public List<CourseResponse> getAllCourses() {
        return courseRepository.findAll().stream()
                .map(course -> CourseResponse.builder()
                        .id(course.getId())
                        .title(course.getTitle())
                        .description(course.getDescription())
                        .isMandatory(course.getIsMandatory())
                        .thumbnailUrl(course.getThumbnailUrl())
                        .status(course.getStatus())
                        .categoryId(course.getCategoryId())
                        .completionCondition(course.getCompletionCondition()) // 🔥 Logic của đồng đội
                        .certificateConfig(course.getCertificateConfig())
                        .certificateTemplateUrl(course.getCertificateTemplateUrl())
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
                .categoryId(request.getCategoryId()) // 🔥 Logic của đồng đội
                .completionCondition(request.getCompletionCondition() != null ? request.getCompletionCondition() : 90)
                .build();

        course = courseRepository.save(course);
        return CreateCourseResponse.builder().id(course.getId()).build();
    }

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
    // API: Ẩn Khóa học (Logic của đồng đội)
    // =========================================================
    @Override
    @Transactional
    public void hideCourse(Long courseId) {
        AffiliateCourse course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Khóa học không tồn tại"));

        List<AffiliateLesson> lessons = lessonRepository.findByCourseIdOrderByOrderIndexAsc(courseId);

        if (!lessons.isEmpty()) {
            List<Long> lessonIds = lessons.stream().map(AffiliateLesson::getId).toList();
            long learnersCount = progressRepository.countByLessonIdIn(lessonIds);

            if (learnersCount > 0) {
                throw new RuntimeException("Không thể ẩn! Đang có nhân viên nội bộ tham gia học khóa này.");
            }
        }
        course.setStatus("HIDDEN");
        courseRepository.save(course);
    }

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
                        .attachmentUrl(lesson.getAttachmentUrl())
                        .build())
                .toList();
    }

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
                .attachmentUrl(request.getAttachmentUrl()) // 🔥 THÊM DÒNG NÀY ĐỂ LƯU VÀO DB
                .orderIndex(maxOrder != null ? maxOrder + 1 : 1)
                .build();

        lesson = lessonRepository.save(lesson);

        return CreateLessonResponse.builder().id(lesson.getId()).build();
    }

    @Override
    @Transactional
    public void updateLesson(Long lessonId, UpdateLessonRequest request) {
        AffiliateLesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new RuntimeException("Bài giảng không tồn tại"));

        lesson.setTitle(request.getTitle());
        lesson.setContentType(request.getContentType() != null ? request.getContentType() : "VIDEO");
        lesson.setVideoUrl(request.getVideoUrl());
        lesson.setContent(request.getContent());
        lesson.setAttachmentUrl(request.getAttachmentUrl()); // 🔥 THÊM DÒNG NÀY VÀO ĐỂ CẬP NHẬT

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
                    .targetQuestionTypes(quiz.getTargetQuestionTypes())
                    .targetEssayCount(quiz.getTargetEssayCount())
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
                .collect(Collectors.groupingBy(QuizOptionResponse::getQuestionId));

        List<QuizQuestionResponse> questionResponses = questions.stream()
                .map(q -> QuizQuestionResponse.builder()
                        .id(q.getId())
                        .content(q.getContent())
                        .questionType(q.getQuestionType())
                        // 🌟 LOGIC CỦA CHÚNG TA: Trả về chế độ chấm và cờ khóa từ kho
                        .gradingMode(q.getGradingMode())
                        .explanation(q.getExplanation())
                        .isFromBank(q.getIsFromBank() != null ? q.getIsFromBank() : false)
                        .options(optionsMap.getOrDefault(q.getId(), Collections.emptyList()))
                        .build())
                .toList();

        return QuizDetailResponse.builder()
                .passScore(quiz.getPassScore())
                .timeLimitMinutes(quiz.getTimeLimitMinutes())
                .totalQuestions(quiz.getTotalQuestions())
                .targetCategoryIds(quiz.getTargetCategoryIds())
                .targetLevels(quiz.getTargetLevels())
                .targetQuestionTypes(quiz.getTargetQuestionTypes())
                .targetEssayCount(quiz.getTargetEssayCount())
                .questions(questionResponses)
                .build();
    }

    @Override
    public CourseProgressDetailResponse getLessonProgressByCourse(Long courseId, Long userId) {
        List<AffiliateLesson> lessons = lessonRepository.findByCourseIdOrderByOrderIndexAsc(courseId);

        if (lessons.isEmpty()) {
            return CourseProgressDetailResponse.builder()
                    .lessons(Collections.emptyList())
                    .isPassed(false)
                    .isPending(false)
                    .build();
        }

        List<Long> lessonIds = lessons.stream().map(AffiliateLesson::getId).toList();
        List<AffiliateCourseProgress> progressList = progressRepository.findByUserIdAndLessonIdIn(userId, lessonIds);

        Map<Long, String> progressMap = progressList.stream()
                .collect(Collectors.toMap(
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
                        .attachmentUrl(lesson.getAttachmentUrl())
                        .status(progressMap.getOrDefault(lesson.getId(), "NOT_STARTED"))
                        .build()
        ).toList();

        boolean isPassed = false;
        boolean isPending = false;

        Optional<AffiliateQuiz> optionalQuiz = quizRepository.findByCourseId(courseId);
        if (optionalQuiz.isPresent()) {
            Long quizId = optionalQuiz.get().getId();
            isPassed = attemptRepository.existsByUserIdAndQuizIdAndIsPassedTrue(userId, quizId);
            isPending = attemptRepository.existsByUserIdAndQuizIdAndStatus(userId, quizId, "PENDING");
        }

        return CourseProgressDetailResponse.builder()
                .lessons(lessonResponses)
                .isPassed(isPassed)
                .isPending(isPending)
                .build();
    }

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
                        .status("IN_PROGRESS")
                        .accumulatedSeconds(0)
                        .build());

        if ("COMPLETED".equals(progress.getStatus())) {
            return;
        }

        progress.setStatus("COMPLETED");
        progress.setCompletedAt(LocalDateTime.now());
        progressRepository.save(progress);

        // 🔥 Logic của đồng đội
        evaluatePathCompletion(userId);
        gamificationService.addExp(userId, 10, "Hoàn thành bài giảng");
        // 🔥 THÊM MỚI: TỰ ĐỘNG CẤP CHỨNG CHỈ (Cho khóa học không có Quiz)
        AffiliateLesson lesson = lessonRepository.findById(lessonId).orElse(null);
        if (lesson != null && isCourseFullyCompleted(lesson.getCourseId(), userId)) {
            try {
                certificateService.issueCertificate(userId, lesson.getCourseId());
                System.out.println("🎓 CẤP CHỨNG CHỈ THÀNH CÔNG (Click Done): User ID " + userId + " - Khóa " + lesson.getCourseId());
            } catch (Exception e) {
                // Đã cấp rồi thì bỏ qua
            }
        }
    }

    // =========================================================
    // 🌟 PHASE 11.3: LOGIC BỐC ĐỀ CẢI TIẾN (FIX LỖI F5 & TIMER)
    // =========================================================
    @Override
    @Transactional
    public QuizStartResponse startQuiz(Long courseId, Long userId) {
        AffiliateQuiz quiz = quizRepository.findByCourseId(courseId)
                .orElseThrow(() -> new RuntimeException("Khóa học chưa có bài kiểm tra"));

        AffiliateCourse course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Khóa học không tồn tại"));

        // ==========================================
        // 1. TÌM HOẶC TẠO PHIÊN LÀM BÀI TRƯỚC
        // ==========================================
        AffiliateQuizAttempt attempt = attemptRepository.findFirstByUserIdAndQuizIdAndStatusOrderByIdDesc(userId, quiz.getId(), "IN_PROGRESS")
                .orElseGet(() -> attemptRepository.save(AffiliateQuizAttempt.builder()
                        .userId(userId)
                        .quizId(quiz.getId())
                        .score(BigDecimal.ZERO)
                        .status("IN_PROGRESS")
                        .attemptedAt(LocalDateTime.now())
                        .build()));

        LocalDateTime startTime = attempt.getAttemptedAt();
        if (startTime == null) {
            startTime = LocalDateTime.now();
            attempt.setAttemptedAt(startTime);
            attempt = attemptRepository.save(attempt);
        }

        // 🌟 BÍ QUYẾT FIX LỖI LAMBDA (EFFECTIVELY FINAL):
        // Rút ID ra một biến không đổi để truyền vào vòng lặp Stream bên dưới
        final Long attemptIdForSeed = attempt.getId();

        // ==========================================
        // 2. TÍNH TOÁN THỜI GIAN THỰC TẾ CÒN LẠI
        // ==========================================
        int timeLimitMinutes = quiz.getTimeLimitMinutes() != null ? quiz.getTimeLimitMinutes() : 60;
        long passedSeconds = java.time.Duration.between(startTime, LocalDateTime.now()).getSeconds();
        long remainingSeconds = (timeLimitMinutes * 60L) - passedSeconds;

        if (remainingSeconds <= 0) {
            remainingSeconds = 0; // Đã hết giờ thực tế
        }

        // ==========================================
        // 3. LẤY & LỌC CÂU HỎI TỪ NGÂN HÀNG
        // ==========================================
        List<AffiliateQuizQuestion> fixedQuestions = questionRepository.findByQuizId(quiz.getId());
        List<AffiliateQuizQuestion> finalQuestionList = new ArrayList<>(fixedQuestions);

        Set<String> fixedQuestionContents = fixedQuestions.stream()
                .map(AffiliateQuizQuestion::getContent)
                .collect(Collectors.toSet());

        int totalRequired = quiz.getTotalQuestions() != null ? quiz.getTotalQuestions() : 10;
        int missingCount = totalRequired - fixedQuestions.size();

        if (missingCount > 0) {
            List<AffiliateQuizQuestion> bankQuestions = questionRepository.findByQuizIdIsNullAndDeletedAtIsNull();

            // Ép sắp xếp cố định để thuật toán Random hoạt động ổn định
            bankQuestions.sort(Comparator.comparing(AffiliateQuizQuestion::getId));

            bankQuestions = bankQuestions.stream()
                    .filter(q -> !fixedQuestionContents.contains(q.getContent()))
                    .collect(Collectors.toList());

            if (course.getCategoryId() != null) {
                bankQuestions = bankQuestions.stream()
                        .filter(q -> q.getCategoryId() != null && q.getCategoryId().equals(course.getCategoryId()))
                        .collect(Collectors.toList());
            }

            if (quiz.getTargetLevels() != null && !quiz.getTargetLevels().trim().isEmpty()) {
                List<String> targetLvls = Arrays.asList(quiz.getTargetLevels().split(","));
                bankQuestions = bankQuestions.stream()
                        .filter(q -> q.getLevel() != null && targetLvls.contains(q.getLevel()))
                        .collect(Collectors.toList());
            }

            if (quiz.getTargetQuestionTypes() != null && !quiz.getTargetQuestionTypes().trim().isEmpty()) {
                List<String> targetTypes = Arrays.asList(quiz.getTargetQuestionTypes().split(","));
                bankQuestions = bankQuestions.stream()
                        .filter(q -> q.getQuestionType() != null && targetTypes.contains(q.getQuestionType()))
                        .collect(Collectors.toList());
            }

            int targetEssayCount = quiz.getTargetEssayCount() != null ? quiz.getTargetEssayCount() : 0;
            int neededRandomEssays = Math.min(targetEssayCount, missingCount);

            List<AffiliateQuizQuestion> bankEssays = new ArrayList<>();
            List<AffiliateQuizQuestion> bankOthers = new ArrayList<>();

            for (var q : bankQuestions) {
                if ("ESSAY".equals(q.getQuestionType())) bankEssays.add(q);
                else bankOthers.add(q);
            }

            // Dùng biến final đã chốt ở trên làm Hạt giống (Seed)
            Random seededRandom = new Random(attemptIdForSeed);
            Collections.shuffle(bankEssays, seededRandom);
            Collections.shuffle(bankOthers, seededRandom);

            int actualEssayPicks = Math.min(neededRandomEssays, bankEssays.size());
            finalQuestionList.addAll(bankEssays.stream().limit(actualEssayPicks).toList());

            int remainingMissingCount = missingCount - actualEssayPicks;
            if (remainingMissingCount > 0) {
                finalQuestionList.addAll(bankOthers.stream().limit(remainingMissingCount).toList());
            }
        }

        // Trộn tổng bộ đề cũng bằng Seeded Random
        Collections.shuffle(finalQuestionList, new Random(attemptIdForSeed + 1));

        List<QuizStartQuestionResponse> questionResponses = finalQuestionList.stream().map(q -> {
            List<AffiliateQuizOption> options = optionRepository.findByQuestionId(q.getId());

            // Ép sắp xếp đáp án trước khi trộn
            options.sort(Comparator.comparing(AffiliateQuizOption::getId));

            // 🌟 SỬ DỤNG BIẾN FINAL TRONG LAMBDA Ở ĐÂY
            Collections.shuffle(options, new Random(attemptIdForSeed + q.getId()));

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
                .remainingSeconds(remainingSeconds) // Trả số giây còn lại xuống cho Frontend
                .questions(questionResponses)
                .build();
    }

    // =========================================================
    // API: Nộp bài và chấm điểm (Hỗ trợ chấm thủ công PENDING)
    // =========================================================
    @Override
    @Transactional
    public SubmitQuizResponse submitQuiz(Long quizId, SubmitQuizRequest request, Long userId) {

        AffiliateQuiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new RuntimeException("Bài kiểm tra không tồn tại"));

        // ==========================================
        // 🛡️ ANTI-CHEAT: CHỐNG HACK TIMER VÀ TÌM PHIÊN LÀM BÀI
        // ==========================================
        AffiliateQuizAttempt attempt = attemptRepository.findFirstByUserIdAndQuizIdAndStatusOrderByIdDesc(userId, quizId, "IN_PROGRESS")
                .orElseThrow(() -> new RuntimeException("Không tìm thấy phiên làm bài (hoặc đã bị hủy). Vui lòng F5 tải lại trang!"));

        LocalDateTime startTime = attempt.getAttemptedAt();
        int timeLimit = quiz.getTimeLimitMinutes() != null ? quiz.getTimeLimitMinutes() : 60;

        // Server cho phép độ trễ mạng (buffer) tối đa 2 phút so với giờ đếm ngược
        if (startTime.plusMinutes(timeLimit).plusMinutes(2).isBefore(LocalDateTime.now())) {
            // Nếu quá giờ: Đánh trượt luôn bản ghi này trong DB trước khi ném lỗi
            attempt.setStatus("COMPLETED");
            attempt.setScore(BigDecimal.ZERO);
            attempt.setObjectiveScore(BigDecimal.ZERO);
            attempt.setIsPassed(false);
            attemptRepository.save(attempt);
            throw new RuntimeException("Lỗi bảo mật: Đã quá thời gian nộp bài! Hệ thống từ chối ghi nhận kết quả.");
        }

        // ==========================================
        // 💯 CHẤM ĐIỂM
        // ==========================================
        Map<Long, SubmitQuizRequest.AnswerDto> uniqueAnswers = new HashMap<>();
        if (request.getAnswers() != null) {
            for (var ans : request.getAnswers()) {
                uniqueAnswers.put(ans.getQuestionId(), ans);
            }
        }
        List<SubmitQuizRequest.AnswerDto> userAnswers = new ArrayList<>(uniqueAnswers.values());

        int totalActualQuestions = userAnswers.size();
        if (totalActualQuestions == 0) throw new RuntimeException("Dữ liệu bài thi không hợp lệ");

        List<Long> questionIds = userAnswers.stream().map(SubmitQuizRequest.AnswerDto::getQuestionId).toList();
        List<AffiliateQuizQuestion> questions = questionRepository.findAllById(questionIds);
        Map<Long, AffiliateQuizQuestion> questionMap = questions.stream().collect(Collectors.toMap(AffiliateQuizQuestion::getId, q -> q));

        List<AffiliateQuizOption> allCorrectOptions = optionRepository.findByQuestionIdInAndIsCorrectTrue(questionIds);
        Map<Long, Set<Long>> correctMap = allCorrectOptions.stream()
                .collect(Collectors.groupingBy(
                        AffiliateQuizOption::getQuestionId,
                        Collectors.mapping(AffiliateQuizOption::getId, Collectors.toSet())
                ));

        int correctCount = 0;
        int pendingManualCount = 0;
        List<AffiliateQuizEssayAnswer> essayAnswersToSave = new ArrayList<>();

        for (var answer : userAnswers) {
            AffiliateQuizQuestion q = questionMap.get(answer.getQuestionId());
            if (q == null) continue;

            if ("ESSAY".equals(q.getQuestionType())) {
                String textAns = answer.getTextAnswer();
                boolean hasText = textAns != null && !textAns.trim().isEmpty();

                String gradingMode = q.getGradingMode() != null ? q.getGradingMode().trim().toUpperCase() : "AUTO_PASS";

                if ("AUTO".equals(gradingMode) || "AUTO_PASS".equals(gradingMode)) {
                    if (hasText) correctCount++;
                } else {
                    pendingManualCount++;
                    essayAnswersToSave.add(AffiliateQuizEssayAnswer.builder()
                            .questionId(q.getId())
                            .answerText(textAns)
                            .build());
                }
            } else {
                Set<Long> correctOptionIds = correctMap.get(answer.getQuestionId());
                List<Long> userSelectedIds = answer.getSelectedOptionIds();

                if (correctOptionIds != null && userSelectedIds != null) {
                    Set<Long> userSelectionSet = new HashSet<>(userSelectedIds);
                    if (userSelectionSet.equals(correctOptionIds)) {
                        correctCount++;
                    }
                }
            }
        }

        double rawScore = ((double) correctCount / totalActualQuestions) * 100;
        if (rawScore > 100.0) rawScore = 100.0;
        BigDecimal finalScore = BigDecimal.valueOf(rawScore).setScale(2, RoundingMode.HALF_UP);

        boolean hasPending = pendingManualCount > 0;
        String status = hasPending ? "PENDING" : "COMPLETED";
        boolean isPassed = !hasPending && (finalScore.doubleValue() >= quiz.getPassScore());

        // 🌟 ĐÃ FIX: Không tạo mới attempt bằng builder nữa, mà cập nhật thẳng vào attempt IN_PROGRESS
        attempt.setScore(finalScore);
        attempt.setObjectiveScore(finalScore);
        attempt.setEssayScore(BigDecimal.ZERO);
        attempt.setIsPassed(isPassed);
        attempt.setStatus(status);

        attempt = attemptRepository.save(attempt); // Ghi đè xuống Database

        if (!essayAnswersToSave.isEmpty()) {
            for (var ea : essayAnswersToSave) ea.setAttemptId(attempt.getId());
            essayAnswerRepository.saveAll(essayAnswersToSave);
        }

        // ==========================================
        // 🏆 XỬ LÝ GAMIFICATION & CHỨNG CHỈ
        // ==========================================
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
                isFirstTimePass = true;
            } else {
                if (!"COMPLETED".equals(progress.getStatus())) {
                    isFirstTimePass = true;
                }
                progress.setStatus("COMPLETED");
                progress.setCompletedAt(LocalDateTime.now());
            }

            progressRepository.save(progress);
            evaluatePathCompletion(userId);

            if (isFirstTimePass) {
                gamificationService.addExp(userId, 50, "Vượt qua bài kiểm tra");

                if (finalScore.doubleValue() == 100.0) {
                    List<AffiliateBadge> perfectBadges = affiliateBadgeRepository.findByTriggerType(BadgeTrigger.PERFECT_QUIZ);
                    for (AffiliateBadge badge : perfectBadges) {
                        String targetCourse = badge.getTriggerValue();
                        boolean isEligible = (targetCourse == null || targetCourse.trim().isEmpty() || targetCourse.equals(String.valueOf(quiz.getCourseId())));

                        if (isEligible) {
                            boolean alreadyHas = userBadgeRepository.existsByUserIdAndBadgeId(userId, badge.getId());
                            if (!alreadyHas) {
                                gamificationService.manuallyAwardBadge(userId, badge.getId());
                            }
                        }
                    }
                }
            }

            if (isCourseFullyCompleted(quiz.getCourseId(), userId)) {
                try {
                    certificateService.issueCertificate(userId, quiz.getCourseId());
                } catch (Exception e) {
                    System.out.println("⚠️ Bỏ qua cấp chứng chỉ: " + e.getMessage());
                }
            }
        }

        return SubmitQuizResponse.builder()
                .score(finalScore)
                .totalCorrect(correctCount)
                .isPassed(isPassed)
                .status(status)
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
        quiz.setTargetEssayCount(request.getTargetEssayCount());

        if (request.getTotalQuestions() != null) {
            quiz.setTotalQuestions(request.getTotalQuestions());
        }

        // 🌟 KHÔNG CÒN LƯU targetCategoryIds CỦA QUIZ NỮA (Lấy theo course)
        quiz.setTargetCategoryIds(null);

        if (request.getTargetLevels() != null && !request.getTargetLevels().isEmpty()) {
            quiz.setTargetLevels(String.join(",", request.getTargetLevels()));
        } else {
            quiz.setTargetLevels(null);
        }

        if (request.getTargetQuestionTypes() != null && !request.getTargetQuestionTypes().isEmpty()) {
            quiz.setTargetQuestionTypes(String.join(",", request.getTargetQuestionTypes()));
        } else {
            quiz.setTargetQuestionTypes(null);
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
                        .explanation(qDto.getExplanation())
                        .gradingMode(qDto.getGradingMode())
                        .isFromBank(qDto.getIsFromBank() != null ? qDto.getIsFromBank() : false)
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

        boolean justCompleted = false;

        if (request.getTotalDurationInSeconds() != null && request.getTotalDurationInSeconds() > 0) {
            AffiliateLesson lesson = lessonRepository.findById(lessonId)
                    .orElseThrow(() -> new RuntimeException("Bài giảng không tồn tại"));

            AffiliateCourse course = courseRepository.findById(lesson.getCourseId())
                    .orElseThrow(() -> new RuntimeException("Khóa học không tồn tại"));

            int conditionPercent = course.getCompletionCondition() != null ? course.getCompletionCondition() : 90;
            int requiredSeconds = (int) (request.getTotalDurationInSeconds() * (conditionPercent / 100.0));

            if (progress.getAccumulatedSeconds() >= requiredSeconds) {
                progress.setStatus("COMPLETED");
                progress.setCompletedAt(LocalDateTime.now());
                justCompleted = true;
            }
        }
        progressRepository.save(progress);

        if (justCompleted) {
            evaluatePathCompletion(userId);
            gamificationService.addExp(userId, 10, "Hoàn thành bài giảng (Video)");
            // 🔥 THÊM MỚI: TỰ ĐỘNG CẤP CHỨNG CHỈ (Cho khóa học không có Quiz)
            AffiliateLesson completedLesson = lessonRepository.findById(lessonId).orElse(null);
            if (completedLesson != null && isCourseFullyCompleted(completedLesson.getCourseId(), userId)) {
                try {
                    certificateService.issueCertificate(userId, completedLesson.getCourseId());
                    System.out.println("🎓 CẤP CHỨNG CHỈ THÀNH CÔNG (Xem hết Video): User ID " + userId + " - Khóa " + completedLesson.getCourseId());
                } catch (Exception e) {
                    // Đã cấp rồi thì bỏ qua
                }
            }
        }
    }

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
        Map<String, Long> learningStats = progressRepository.getLearningProgressStats(userId);
        long totalLessons = learningStats.getOrDefault("total_lessons", 0L);
        long completedLessons = learningStats.getOrDefault("completed_lessons", 0L);

        BigDecimal highestScore = BigDecimal.ZERO;
        Optional<AffiliateQuizAttempt> bestAttempt = attemptRepository.findTopByUserIdOrderByScoreDesc(userId);
        if (bestAttempt.isPresent()) {
            highestScore = bestAttempt.get().getScore();
        }

        BigDecimal currentKpi = BigDecimal.ZERO;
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

        int totalMandatory = 0;
        int completedMandatory = 0;

        if (profileOpt.isPresent() && profileOpt.get().getLearningPathId() != null) {
            List<AffiliatePathCourse> pathCourses = pathCourseRepository.findByPathIdOrderByOrderIndexAsc(profileOpt.get().getLearningPathId());
            for (AffiliatePathCourse pc : pathCourses) {
                if (Boolean.TRUE.equals(pc.getIsMandatory())) {
                    totalMandatory++;
                    if (isCourseFullyCompleted(pc.getCourseId(), userId)) {
                        completedMandatory++;
                    }
                }
            }
        }

        String overallProgress = "0%";
        if (totalMandatory > 0) {
            int percentage = (completedMandatory * 100) / totalMandatory;
            percentage = Math.min(100, Math.max(0, percentage));
            overallProgress = percentage + "%";
        }

        return AffiliateDashboardResponse.builder()
                .totalMandatoryCourses(totalMandatory).completedMandatoryCourses(completedMandatory).overallLearningProgress(overallProgress)
                .highestQuizScore(highestScore).passedQuizzesCount(passedQuizzes).currentKpiValue(currentKpi).currentRank(currentRank).build();
    }

    @Override
    @Transactional // Bắt buộc phải có Transactional để update nhiều bảng
    public LearningPathResponse createLearningPath(CreatePathRequest request) {
        Boolean isDefault = request.getIsDefaultForAffiliate() != null ? request.getIsDefaultForAffiliate() : false;

        if (isDefault) {
            Optional<AffiliateLearningPath> existingDefault = pathRepository.findByIsDefaultForAffiliateTrue();
            if (existingDefault.isPresent()) {
                throw new RuntimeException("Đã có lộ trình mặc định cho newbie. Vui lòng tắt lộ trình cũ trước khi tạo mới!");
            }
        }

        AffiliateLearningPath path = AffiliateLearningPath.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .durationDays(request.getDurationDays() != null ? request.getDurationDays() : 0)
                .isDefaultForAffiliate(isDefault) // 🌟 Lưu vào DB
                .status("ACTIVE")
                .build();

        path = pathRepository.save(path);
        return LearningPathResponse.builder()
                .id(path.getId())
                .title(path.getTitle())
                .description(path.getDescription())
                .status(path.getStatus())
                .isDefaultForAffiliate(path.getIsDefaultForAffiliate())
                .build();
    }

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

    @Override
    public MyLearningPathResponse getMyLearningPath(Long currentUserId) {
        AffiliateProfile profile = profileRepository.findByUserId(currentUserId);
        if (profile == null || profile.getLearningPathId() == null) return null;

        AffiliateLearningPath path = pathRepository.findById(profile.getLearningPathId()).orElseThrow(() -> new RuntimeException("Lộ trình học tập không tồn tại"));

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

            courseDtos.add(PathCourseDto.builder().courseId(course.getId()).title(course.getTitle()).thumbnailUrl(course.getThumbnailUrl()).orderIndex(pc.getOrderIndex()).isMandatory(pc.getIsMandatory()).isUnlocked(isUnlocked).status(courseStatus).build());
        }

        int progressPercent = (totalMandatory == 0) ? 0 : (completedMandatoryCount * 100) / totalMandatory;
        progressPercent = Math.max(0, Math.min(100, progressPercent));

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

    private int getOrderIndexOfCourse(List<AffiliatePathCourse> pathCourses, Long courseId) {
        if (courseId == null) return 999;
        for (AffiliatePathCourse pc : pathCourses) {
            if (pc.getCourseId().equals(courseId)) return pc.getOrderIndex();
        }
        return 999;
    }

    private String checkCourseStatus(Long userId, Long courseId) {
        if (isCourseFullyCompleted(courseId, userId)) {
            return "COMPLETED";
        }
        boolean hasStartedLearning = progressRepository.hasStartedCourse(userId, courseId);
        if (hasStartedLearning) return "IN_PROGRESS";
        return "NOT_STARTED";
    }

    @Override
    public List<LearningPathResponse> getAllPaths() {
        return pathRepository.findAll().stream().map(path -> LearningPathResponse.builder()
                .id(path.getId())
                .title(path.getTitle())
                .description(path.getDescription())
                .status(path.getStatus())
                .isDefaultForAffiliate(path.getIsDefaultForAffiliate())
                .build()).toList();
    }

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

    @Override
    public List<AffiliateProfileResponse> getAllAffiliatesWithPaths1() {
        List<User> employees = userRepository.findLmsEligibleUsers();

        return employees.stream()
                .map(user -> {
                    AffiliateProfile profile = profileRepository.findByUserId(user.getId());
                    String pathName = "Chưa gán";
                    Long pathId = null;
                    String phone = "N/A";
                    Boolean isCompletedIntro = false;
                    LocalDateTime pathDeadlineAt = null;

                    // 🌟 KHAI BÁO CÁC BIẾN MỚI CHO BÁO CÁO TIẾN ĐỘ
                    int totalCourses = 0;
                    int completedCourses = 0;
                    int progress = 0;
                    String quizStatus = null;
                    Boolean isPassed = false;
                    BigDecimal quizScore = null;
                    BigDecimal avgScore = null;

                    if (profile != null) {
                        phone = profile.getPhone() != null ? profile.getPhone() : "N/A";
                        isCompletedIntro = profile.getIsCompletedIntro() != null ? profile.getIsCompletedIntro() : false;
                        pathDeadlineAt = profile.getPathDeadlineAt();

                        if (profile.getLearningPathId() != null) {
                            pathId = profile.getLearningPathId();
                            pathName = pathRepository.findById(profile.getLearningPathId())
                                    .map(AffiliateLearningPath::getTitle)
                                    .orElse("Chưa gán");

                            // 🔥 LOGIC TÍNH TIẾN ĐỘ & LẤY ĐIỂM QUIZ
                            List<AffiliatePathCourse> pathCourses = pathCourseRepository.findByPathIdOrderByOrderIndexAsc(pathId);
                            totalCourses = pathCourses.size();

                            for (AffiliatePathCourse pc : pathCourses) {
                                // 1. Đếm số khóa đã hoàn thành
                                if (isCourseFullyCompleted(pc.getCourseId(), user.getId())) {
                                    completedCourses++;
                                }

                                // 2. Check xem khóa học có Quiz không để lấy điểm nộp bài
                                Optional<AffiliateQuiz> quizOpt = quizRepository.findByCourseId(pc.getCourseId());
                                if (quizOpt.isPresent()) {
                                    // Lấy bài nộp điểm cao nhất của User này (Dùng hàm có sẵn của bạn)
                                    Optional<AffiliateQuizAttempt> bestAttempt = attemptRepository.findTopByUserIdOrderByScoreDesc(user.getId());
                                    if (bestAttempt.isPresent()) {
                                        quizStatus = bestAttempt.get().getStatus();
                                        isPassed = bestAttempt.get().getIsPassed();
                                        quizScore = bestAttempt.get().getScore();
                                        avgScore = bestAttempt.get().getScore(); // Tạm lấy điểm cao nhất làm điểm TB
                                    }
                                }
                            }

                            // 3. Tính % tiến độ
                            if (totalCourses > 0) {
                                progress = (completedCourses * 100) / totalCourses;
                                progress = Math.min(100, Math.max(0, progress)); // Đảm bảo luôn nằm trong khoảng 0-100
                            }
                        }
                    }

                    String displayName = user.getFullName() != null ? user.getFullName() : user.getEmail();

                    return AffiliateProfileResponse.builder()
                            .userId(user.getId())
                            .fullName(displayName)
                            .phone(phone)
                            .currentPathId(pathId)
                            .currentPathName(pathName)
                            .isCompletedIntro(isCompletedIntro)
                            .pathDeadlineAt(pathDeadlineAt)
                            // 🌟 NHỒI CÁC BIẾN VÀO RESPONSE
                            .progress(progress)
                            .completedCourses(completedCourses)
                            .totalCourses(totalCourses)
                            .avgScore(avgScore)
                            .quizStatus(quizStatus)
                            .isPassed(isPassed)
                            .quizScore(quizScore)
                            .build();
                })
                .toList();
    }

    @Override
    @Transactional
    public void assignPathToAffiliate1(AssignPathRequest request) {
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

    @Override
    @Transactional
    public void bulkAssignPathToAffiliates1(BulkAssignPathRequest request) {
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

    @Override
    @Transactional
    public void removeCourseFromPath(Long pathId, Long courseId) {
        pathCourseRepository.deleteByPathIdAndCourseId(pathId, courseId);

        List<AffiliatePathCourse> remainingCourses = pathCourseRepository.findByPathIdOrderByOrderIndexAsc(pathId);
        for (int i = 0; i < remainingCourses.size(); i++) remainingCourses.get(i).setOrderIndex(i + 1);
        pathCourseRepository.saveAll(remainingCourses);
    }

    @Override
    @Transactional
    public void swapCourseOrderInPath(Long pathId, Long courseId, String direction) {
        List<AffiliatePathCourse> pathCourses = pathCourseRepository.findByPathIdOrderByOrderIndexAsc(pathId);

        int currentIndex = -1;
        for (int i = 0; i < pathCourses.size(); i++) {
            if (pathCourses.get(i).getCourseId().equals(courseId)) { currentIndex = i; break; }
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

    @Override
    @Transactional
    public void evaluatePathCompletion(Long userId) {
        AffiliateProfile profile = profileRepository.findByUserId(userId);
        if (profile == null || profile.getLearningPathId() == null) {
            return;
        }

        List<AffiliatePathCourse> pathCourses = pathCourseRepository.findByPathIdOrderByOrderIndexAsc(profile.getLearningPathId());
        if (pathCourses.isEmpty()) return;

        boolean isAllCompleted = true;

        for (AffiliatePathCourse pc : pathCourses) {
            if (Boolean.FALSE.equals(pc.getIsMandatory())) {
                continue;
            }

            if (!isCourseFullyCompleted(pc.getCourseId(), userId)) {
                isAllCompleted = false;
                break;
            }
        }

        if (isAllCompleted) {
            profile.setIsCompletedIntro(true);
            profileRepository.save(profile);
            System.out.println("🎉 CHÚC MỪNG! User ID: " + userId + " đã hoàn thành Lộ trình! Cờ đã nảy thành TRUE!");

            // 🔥 BỘ QUÉT LUẬT HOÀN THÀNH LỘ TRÌNH
            List<AffiliateBadge> pathBadges = affiliateBadgeRepository.findByTriggerType(BadgeTrigger.PATH_COMPLETED);
            for (AffiliateBadge badge : pathBadges) {
                String targetPath = badge.getTriggerValue();
                boolean isEligible = (targetPath == null || targetPath.trim().isEmpty() || targetPath.equals(String.valueOf(profile.getLearningPathId())));

                if (isEligible) {
                    // 🌟 KIỂM TRA TRƯỚC KHI GỌI HÀM ĐỂ KHÔNG BỊ ROLLBACK DATABASE
                    boolean alreadyHas = userBadgeRepository.existsByUserIdAndBadgeId(userId, badge.getId());
                    if (!alreadyHas) {
                        gamificationService.manuallyAwardBadge(userId, badge.getId());
                    }
                }
            }
        }
    }

    @Override
    @Transactional
    public void extendAffiliateDeadline1(Long userId, ExtendDeadlineRequest request) {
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

    public AdminLmsDashboardResponse getAdminDashboardStats() {
        // 1. Tổng học viên
        long totalLearners = profileRepository.count();

        // 2. Tổng khóa học đang Active (PUBLISHED)
        long activeCourses = courseRepository.countByStatus("PUBLISHED");

        // 3. Tổng huy hiệu đã cấp phát
        long totalBadges = userBadgeRepository.count();

        // 4. Tỷ lệ hoàn thành lộ trình toàn công ty
        long totalAssigned = profileRepository.countByLearningPathIdIsNotNull();
        long completed = profileRepository.countByIsCompletedIntroTrue();

        double completionRate = 0.0;
        if (totalAssigned > 0) {
            completionRate = ((double) completed / totalAssigned) * 100.0;
            // Làm tròn 1 chữ số thập phân (VD: 78.5)
            completionRate = Math.round(completionRate * 10.0) / 10.0;
        }

        return AdminLmsDashboardResponse.builder()
                .totalLearners(totalLearners)
                .activeCourses(activeCourses)
                .completionRate(completionRate)
                .totalBadgesAwarded(totalBadges)
                .build();
    }

    @Override
    @Transactional
    public void deleteCourse(Long courseId) {
        // 1. Kiểm tra khóa học có tồn tại không
        org.example.goalinproject.entity.AffiliateCourse course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy khóa học"));
        lessonRepository.deleteByCourseId(courseId);

        quizRepository.findByCourseId(courseId).ifPresent(quiz -> {
            quizRepository.delete(quiz);
        });

        certificateRepository.deleteByCourseId(courseId);

        courseRepository.delete(course);
    }

    @Override
    @Transactional
    public LearningPathResponse updateLearningPath(Long id, CreatePathRequest request) {
        AffiliateLearningPath path = pathRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Lộ trình không tồn tại!"));

        Boolean isDefault = request.getIsDefaultForAffiliate() != null ? request.getIsDefaultForAffiliate() : false;

        // 🌟 Nếu lộ trình này được set là Mặc định, phải tắt các mặc định cũ (khác ID hiện tại)
        if (isDefault) {
            Optional<AffiliateLearningPath> existingDefault = pathRepository.findByIsDefaultForAffiliateTrue();
            if (existingDefault.isPresent() && !existingDefault.get().getId().equals(id)) {
                throw new RuntimeException("Đã có một lộ trình khác đang làm mặc định cho newbie. Vui lòng tắt lộ trình đó trước!");
            }
        }

        path.setTitle(request.getTitle());
        path.setDescription(request.getDescription());
        path.setDurationDays(request.getDurationDays() != null ? request.getDurationDays() : 0);
        path.setIsDefaultForAffiliate(isDefault); // 🌟 Lưu vào DB

        path = pathRepository.save(path);
        return LearningPathResponse.builder()
                .id(path.getId())
                .title(path.getTitle())
                .description(path.getDescription())
                .status(path.getStatus())
                .isDefaultForAffiliate(path.getIsDefaultForAffiliate())
                .build();
    }
    // ==========================================
    // API XÓA LỘ TRÌNH (XÓA RẤT CẨN THẬN)
    // ==========================================
    @Override
    @Transactional
    public void deleteLearningPath(Long id) {
        AffiliateLearningPath path = pathRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Lộ trình không tồn tại!"));

        // 1. Xóa các khóa học đã được gán vào lộ trình này
        List<AffiliatePathCourse> pathCourses = pathCourseRepository.findByPathIdOrderByOrderIndexAsc(id);
        if (!pathCourses.isEmpty()) {
            pathCourseRepository.deleteAll(pathCourses);
        }

        // 2. Gỡ liên kết lộ trình khỏi hồ sơ nhân sự (Ai đang học lộ trình này sẽ bị gán về null)
        List<AffiliateProfile> profiles = profileRepository.findByLearningPathId(id); // 💡 XEM LƯU Ý BÊN DƯỚI
        if (!profiles.isEmpty()) {
            for (AffiliateProfile profile : profiles) {
                profile.setLearningPathId(null);
                profile.setPathAssignedAt(null);
                profile.setPathDeadlineAt(null);
            }
            profileRepository.saveAll(profiles);
        }

        // 3. Cuối cùng mới xóa Lộ trình
        pathRepository.delete(path);
    }
    @Override
    @Transactional
    public void reorderCoursesInPath(Long pathId, List<Long> courseIds) {
        // 1. Lấy toàn bộ bản ghi khóa học của lộ trình này
        List<AffiliatePathCourse> pathCourses = pathCourseRepository.findByPathIdOrderByOrderIndexAsc(pathId);

        if (pathCourses.isEmpty() || courseIds == null || courseIds.isEmpty()) {
            return;
        }

        // 2. Lặp qua danh sách ID mới nhận từ Frontend
        for (int i = 0; i < courseIds.size(); i++) {
            final int currentIndex = i;
            Long currentCourseId = courseIds.get(i);

            // 3. Tìm bản ghi tương ứng và cập nhật Order Index (i + 1)
            pathCourses.stream()
                    .filter(pc -> pc.getCourseId().equals(currentCourseId))
                    .findFirst()
                    .ifPresent(pc -> pc.setOrderIndex(currentIndex + 1));
        }

        // 4. Lưu toàn bộ sự thay đổi xuống DB
        pathCourseRepository.saveAll(pathCourses);
    }
    // =========================================================
    // API: Hủy bài thi (Khi người dùng bấm nút Thoát)
    // =========================================================
    @Override
    @Transactional
    public void cancelQuizAttempt(Long quizId, Long userId) {
        // Tìm bản ghi đang thi dở
        Optional<AffiliateQuizAttempt> attemptOpt = attemptRepository.findFirstByUserIdAndQuizIdAndStatusOrderByIdDesc(userId, quizId, "IN_PROGRESS");

        if (attemptOpt.isPresent()) {
            AffiliateQuizAttempt attempt = attemptOpt.get();
            // Chốt sổ, đánh trượt bản ghi này
            attempt.setStatus("COMPLETED");
            attempt.setScore(BigDecimal.ZERO);
            attempt.setObjectiveScore(BigDecimal.ZERO);
            attempt.setEssayScore(BigDecimal.ZERO);
            attempt.setIsPassed(false);

            attemptRepository.save(attempt);
        }
    }
}