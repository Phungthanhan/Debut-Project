package org.example.goalinproject.lms.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.affiliate.dto.response.AffiliateProfileResponse;
import org.example.goalinproject.common.exception.AppException;
import org.example.goalinproject.common.exception.ErrorCode;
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

@Slf4j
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
    private final UserLearningPathRepository userPathRepository;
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
        // 1. TÌM HOẶC TẠO PHIÊN LÀM BÀI TRƯỚC VÀ XÁC ĐỊNH LUỒNG (THI THẬT / ÔN TẬP)
        // ==========================================
        // 🔥 KIỂM TRA: Học viên đã từng hoàn thành bài thi này chưa? (Có bài nào PENDING hoặc COMPLETED không?)
        boolean hasCompletedBefore = attemptRepository.existsByUserIdAndQuizIdAndIsPassedTrue(userId, quiz.getId()) ||
                attemptRepository.existsByUserIdAndQuizIdAndStatus(userId, quiz.getId(), "PENDING");

        AffiliateQuizAttempt attempt = attemptRepository.findFirstByUserIdAndQuizIdAndStatusOrderByIdDesc(userId, quiz.getId(), "IN_PROGRESS")
                .orElseGet(() -> attemptRepository.save(AffiliateQuizAttempt.builder()
                        .userId(userId)
                        .quizId(quiz.getId())
                        .score(BigDecimal.ZERO)
                        .status("IN_PROGRESS")
                        .attemptedAt(LocalDateTime.now())
                        .isPractice(hasCompletedBefore) // Gán cờ chuẩn xác 100%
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

                // 🌟 ĐÃ FIX: LUÔN LUÔN LƯU BÀI LÀM TỰ LUẬN VÀO DB ĐỂ CÓ CÁI HIỂN THỊ Ở TRANG REVIEW
                if (hasText) {
                    essayAnswersToSave.add(AffiliateQuizEssayAnswer.builder()
                            .questionId(q.getId())
                            .answerText(textAns)
                            .build());
                }

                String gradingMode = q.getGradingMode() != null ? q.getGradingMode().trim().toUpperCase() : "MANUAL";

                if ("AUTO".equals(gradingMode) || "AUTO_PASS".equals(gradingMode)) {
                    if (hasText) correctCount++;
                } else {
                    pendingManualCount++;
                    // Đã bỏ hàm add vào essayAnswersToSave ở đây vì đã đưa lên trên cho dùng chung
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
        // 🌟 CHUYỂN ĐỔI LIST CÂU TRẢ LỜI THÀNH CHUỖI JSON ĐỂ LƯU TRỮ (DÙNG CHO REVIEW)
        try {
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            String answersJson = mapper.writeValueAsString(userAnswers);
            attempt.setUserAnswersJson(answersJson);
        } catch (Exception e) {
            log.error("Lỗi parse JSON khi lưu đáp án Quiz", e);
        }

        // 🌟 NẾU LÀ BÀI ÔN TẬP (PRACTICE) -> TỰ ĐỘNG CHỐT COMPLETED, KHÔNG ĐỢI CHẤM TỰ LUẬN
        if (Boolean.TRUE.equals(attempt.getIsPractice())) {
            status = "COMPLETED"; // Ép thành Completed luôn để không rác màn hình Admin
            essayAnswersToSave.clear(); // Xóa sạch không lưu tự luận rác nữa
        }

        // 🌟 Cập nhật Attempt... (Phần còn lại giữ nguyên như cũ)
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
        // 🔥 1. Lấy thông tin Profile và kiểm tra xem có bị bắt buộc học Intro không
        AffiliateProfile profile = profileRepository.findByUserId(currentUserId);
        boolean mustCompleteIntro = false;
        Long defaultPathId = null;

        if (profile != null && Boolean.FALSE.equals(profile.getIsCompletedIntro())) {
            mustCompleteIntro = true;
            // Lấy ID của lộ trình mặc định (Lộ trình Tân thủ)
            defaultPathId = pathRepository.findByIsDefaultForAffiliateTrue()
                    .map(AffiliateLearningPath::getId).orElse(null);
        }

        // 2. Lấy tất cả khóa học thuộc các lộ trình của User
        List<Long> pathIds = userPathRepository.findPathIdsByUserId(currentUserId);

        List<AffiliatePathCourse> pathCourses = new ArrayList<>();
        if (!pathIds.isEmpty()) {
            for (Long pathId : pathIds) {
                pathCourses.addAll(pathCourseRepository.findByPathIdOrderByOrderIndexAsc(pathId));
            }
        }

        // 3. Logic tìm khóa học bị dừng (Khóa tuần tự)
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

        // 4. Lặp qua các khóa học để quyết định Khóa/Mở
        for (AffiliateCourse course : allPublished) {
            boolean isUnlocked = true;

            // 🔥 TÍNH NĂNG MỚI: Nếu chưa xong Intro, khóa TẤT CẢ khóa học KHÔNG thuộc lộ trình Intro
            if (mustCompleteIntro && defaultPathId != null) {
                final Long finalDefaultPathId = defaultPathId;
                boolean isCourseInIntroPath = pathCourses.stream()
                        .anyMatch(pc -> pc.getPathId().equals(finalDefaultPathId) && pc.getCourseId().equals(course.getId()));

                if (!isCourseInIntroPath) {
                    isUnlocked = false; // Bị khóa vì không nằm trong lộ trình tân thủ
                }
            }

            // Logic cũ: Nếu vẫn đang được mở, thì xét tiếp xem có bị khóa tuần tự không
            if (isUnlocked) {
                Optional<AffiliatePathCourse> inPath = pathCourses.stream()
                        .filter(pc -> pc.getCourseId().equals(course.getId())).findFirst();
                if (inPath.isPresent()) {
                    if (hasFoundLock && inPath.get().getOrderIndex() > getOrderIndexOfCourse(pathCourses, currentLockedFromCourseId)) {
                        isUnlocked = false;
                    }
                }
            }

            int progressInt = calculateCourseProgressInternal(currentUserId, course.getId());
            int safeProgress = Math.max(0, Math.min(100, progressInt));

            // 🌟 LOGIC MỚI: Kiểm tra xem khóa này có nằm trong list pathCourses không?
            boolean isInPath = pathCourses.stream()
                    .anyMatch(pc -> pc.getCourseId().equals(course.getId()));

            response.add(AffiliateCourseListResponse.builder()
                    .id(course.getId())
                    .title(course.getTitle())
                    .thumbnailUrl(course.getThumbnailUrl())
                    .progress(safeProgress + "%")
                    .isUnlocked(isUnlocked)
                    .completionCondition(course.getCompletionCondition() != null ? course.getCompletionCondition() : 90)
                    .isInPath(isInPath) // 🌟 GẮN CỜ VÀO ĐÂY CHUYỀN CHO FRONTEND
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

        List<UserLearningPath> userPaths = userPathRepository.findByUserId(userId);
        if (!userPaths.isEmpty()) {
            for (UserLearningPath userPath : userPaths) {
                List<AffiliatePathCourse> pathCourses = pathCourseRepository.findByPathIdOrderByOrderIndexAsc(userPath.getPathId());
                for (AffiliatePathCourse pc : pathCourses) {
                    if (Boolean.TRUE.equals(pc.getIsMandatory())) {
                        totalMandatory++;
                        if (isCourseFullyCompleted(pc.getCourseId(), userId)) {
                            completedMandatory++;
                        }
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
                .isDefaultForAffiliate(path.getIsDefaultForAffiliate())
                .durationDays(path.getDurationDays())
                .build();
    }

    @Override
    public void addCourseToPath(Long pathId, AddCourseToPathRequest request) {
        if (!pathRepository.existsById(pathId)) {
            throw new RuntimeException("Lộ trình học tập không tồn tại!");
        }
        if (userPathRepository.existsByPathIdAndStatusNot(pathId, "CANCELLED")) {
            throw new RuntimeException("Lộ trình này đang có nhân sự theo học. Không thể thêm khóa học để bảo vệ tiến độ!");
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
    public List<MyLearningPathResponse> getMyLearningPaths(Long currentUserId) {
        List<UserLearningPath> userPaths = userPathRepository.findByUserId(currentUserId);
        userPaths = userPaths.stream()
                .filter(p -> !"CANCELLED".equals(p.getStatus()))
                .collect(Collectors.toList());
        if (userPaths.isEmpty()) return Collections.emptyList();

        List<MyLearningPathResponse> responses = new ArrayList<>();
        AffiliateProfile profile = profileRepository.findByUserId(currentUserId);

        // 🔥 THÊM LOGIC: Kiểm tra user có bị bắt buộc học Intro không
        boolean mustCompleteIntro = false;
        Long defaultPathId = null;
        if (profile != null && Boolean.FALSE.equals(profile.getIsCompletedIntro())) {
            mustCompleteIntro = true;
            // Tìm ID của lộ trình mặc định (Intro Path)
            defaultPathId = pathRepository.findByIsDefaultForAffiliateTrue()
                    .map(AffiliateLearningPath::getId).orElse(null);
        }

        for (UserLearningPath up : userPaths) {
            AffiliateLearningPath path = pathRepository.findById(up.getPathId()).orElse(null);
            if (path == null) continue;

            // 🔥 KIỂM TRA: Lộ trình này có đang bị khóa bởi Intro không?
            // (Bị khóa nếu: Cần học Intro + Có lộ trình Intro tồn tại + Lộ trình đang xét KHÔNG PHẢI là Intro)
            boolean isPathLockedByIntro = mustCompleteIntro && defaultPathId != null && !path.getId().equals(defaultPathId);

            List<AffiliatePathCourse> pathCourses = pathCourseRepository.findByPathIdOrderByOrderIndexAsc(path.getId());
            List<PathCourseDto> courseDtos = new ArrayList<>();

            int completedMandatoryCount = 0;
            int totalMandatory = 0;
            Long currentLockedFromCourseId = null;
            boolean hasFoundLock = false;

            // Quét tìm khóa học bị dừng tuần tự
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

                // 🔥 LOGIC KHÓA MỚI:
                if (isPathLockedByIntro) {
                    // Nếu cả lộ trình bị khóa bởi Intro -> Khóa toàn bộ khóa học bên trong
                    isUnlocked = false;
                } else {
                    // Logic cũ: Khóa tuần tự từng bài nếu Lộ trình đã được mở
                    if (hasFoundLock && pc.getOrderIndex() > getOrderIndexOfCourse(pathCourses, currentLockedFromCourseId)) {
                        isUnlocked = false;
                    }
                }

                courseDtos.add(PathCourseDto.builder()
                        .courseId(course.getId()).title(course.getTitle()).thumbnailUrl(course.getThumbnailUrl())
                        .orderIndex(pc.getOrderIndex()).isMandatory(pc.getIsMandatory())
                        .isUnlocked(isUnlocked).status(courseStatus).build());
            }

            int progressPercent = (totalMandatory == 0) ? 0 : (completedMandatoryCount * 100) / totalMandatory;
            progressPercent = Math.max(0, Math.min(100, progressPercent));

            responses.add(MyLearningPathResponse.builder()
                    .pathId(path.getId())
                    .title(path.getTitle())
                    .description(path.getDescription())
                    .progressPercent(progressPercent)
                    .courses(courseDtos)
                    .isCompletedIntro(profile != null ? profile.getIsCompletedIntro() : false)
                    .pathDeadlineAt(up.getDeadlineAt())
                    .build());
        }
        if (defaultPathId != null) {
            Long finalDefaultPathId = defaultPathId;
            responses.sort((r1, r2) -> {
                if (r1.getPathId().equals(finalDefaultPathId)) return -1;
                if (r2.getPathId().equals(finalDefaultPathId)) return 1;
                return 0; // Giữ nguyên thứ tự các lộ trình khác
            });
        }

        return responses;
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
        return pathRepository.findAll().stream()
                .map(path -> LearningPathResponse.builder()
                        .id(path.getId())
                        .title(path.getTitle())
                        .description(path.getDescription())
                        .status(path.getStatus())
                        .isDefaultForAffiliate(path.getIsDefaultForAffiliate())
                        .durationDays(path.getDurationDays())
                        .build())
                .toList();
    }

    @Override
    @Transactional
    public void restoreLearningPath(Long id) {
        AffiliateLearningPath path = pathRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Lộ trình không tồn tại!"));

        if ("ARCHIVED".equals(path.getStatus())) {
            path.setStatus("ACTIVE");
            pathRepository.save(path);
        }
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
        if (employees.isEmpty()) return Collections.emptyList();

        // 🔥 TỐI ƯU: Lấy danh sách ID để gom Profile 1 mẻ
        List<Long> userIds = employees.stream().map(User::getId).toList();

        // Gom toàn bộ Profile của danh sách nhân sự này
        List<AffiliateProfile> profiles = profileRepository.findByUserIdIn(userIds);
        Map<Long, AffiliateProfile> profileMap = profiles.stream()
                .collect(Collectors.toMap(AffiliateProfile::getUserId, p -> p));

        // Lấy toàn bộ lộ trình đang tham gia của các nhân sự này
        List<UserLearningPath> allUserPaths = userPathRepository.findByUserIdIn(userIds);

        allUserPaths = allUserPaths.stream()
                .filter(p -> !"CANCELLED".equals(p.getStatus()))
                .collect(Collectors.toList());

        Map<Long, List<UserLearningPath>> userPathsMap = allUserPaths.stream()
                .collect(Collectors.groupingBy(UserLearningPath::getUserId));

        return employees.stream()
                .map(user -> {
                    // Lấy profile từ Map đã gom (Siêu tốc độ)
                    AffiliateProfile profile = profileMap.get(user.getId());

                    String phone = "N/A";
                    String pathName = "Chưa gán";
                    Long pathId = null;
                    Boolean isCompletedIntro = false;
                    LocalDateTime pathDeadlineAt = null;

                    int totalCourses = 0;
                    int completedCourses = 0;
                    int progress = 0;
                    String quizStatus = null;
                    Boolean isPassed = false;
                    BigDecimal quizScore = null;
                    BigDecimal avgScore = null;
                    List<ActivePathDto> activePathsList = new ArrayList<>();

                    if (profile != null) {
                        // 🔥 LẤY SỐ ĐIỆN THOẠI TỪ PROFILE
                        phone = (profile.getPhone() != null && !profile.getPhone().isEmpty())
                                ? profile.getPhone() : "N/A";
                        isCompletedIntro = profile.getIsCompletedIntro() != null ?
                                profile.getIsCompletedIntro() : false;

                        // Xử lý danh sách lộ trình (Logic đa lộ trình của bạn)
                        List<UserLearningPath> userPaths = userPathsMap.getOrDefault(user.getId(), Collections.emptyList());
                        if (!userPaths.isEmpty()) {
                            List<UserLearningPath> modifiablePaths = new ArrayList<>(userPaths);
                            modifiablePaths.sort((p1, p2) -> p2.getAssignedAt().compareTo(p1.getAssignedAt()));

                            UserLearningPath currentPath = modifiablePaths.get(0);
                            pathId = currentPath.getPathId();
                            pathDeadlineAt = currentPath.getDeadlineAt();
                            pathName = pathRepository.findById(pathId).map(AffiliateLearningPath::getTitle).orElse("Chưa gán");

                            // Tính toán tiến độ lộ trình hiện tại
                            List<AffiliatePathCourse> pathCourses = pathCourseRepository.findByPathIdOrderByOrderIndexAsc(pathId);
                            totalCourses = pathCourses.size();
                            for (AffiliatePathCourse pc : pathCourses) {
                                if (isCourseFullyCompleted(pc.getCourseId(), user.getId())) {
                                    completedCourses++;
                                }
                            }

                            if (totalCourses > 0) {
                                progress = (completedCourses * 100) / totalCourses;
                                progress = Math.min(100, Math.max(0, progress));
                            }

                            // Map vào danh sách Active Paths cho FE
                            // Map vào danh sách Active Paths cho FE
                            for (UserLearningPath up : modifiablePaths) {
                                String name = pathRepository.findById(up.getPathId()).map(AffiliateLearningPath::getTitle).orElse("Chưa gán");

                                // 🔥 BẮT ĐẦU SỬA TỪ ĐÂY: Tính toán Tiến độ Real-time cho từng lộ trình
                                int pathProgress = 0;
                                List<AffiliatePathCourse> pCourses = pathCourseRepository.findByPathIdOrderByOrderIndexAsc(up.getPathId());
                                if (!pCourses.isEmpty()) {
                                    int pTotal = pCourses.size();
                                    int pCompleted = 0;
                                    for (AffiliatePathCourse pc : pCourses) {
                                        if (isCourseFullyCompleted(pc.getCourseId(), user.getId())) {
                                            pCompleted++;
                                        }
                                    }
                                    pathProgress = (pCompleted * 100) / pTotal;
                                    pathProgress = Math.min(100, Math.max(0, pathProgress));
                                }
                                // 🔥 KẾT THÚC ĐOẠN TÍNH TOÁN

                                activePathsList.add(ActivePathDto.builder()
                                        .pathId(up.getPathId())
                                        .pathName(name)
                                        .deadlineAt(up.getDeadlineAt())
                                        // Thay up.getProgress() bằng biến pathProgress vừa tính
                                        .progress(pathProgress)
                                        .build());
                            }
                        }
                    }

                    String displayName = user.getFullName() != null ? user.getFullName() : user.getEmail();
                    return AffiliateProfileResponse.builder()
                            .userId(user.getId())
                            .fullName(displayName)
                            .phone(phone) // 🔥 Gán số điện thoại vào Response
                            .currentPathId(pathId)
                            .currentPathName(pathName)
                            .isCompletedIntro(isCompletedIntro)
                            .pathDeadlineAt(pathDeadlineAt)
                            .progress(progress)
                            .completedCourses(completedCourses)
                            .totalCourses(totalCourses)
                            .activePaths(activePathsList)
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

            long courseCount = pathCourseRepository.countByPathId(request.getPathId());
            if (courseCount == 0) {
                throw new RuntimeException("Lộ trình này chưa có khóa học nào! Vui lòng thêm khóa học trước khi gán cho nhân viên.");
            }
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
            profileRepository.save(profile);
        }

        LocalDateTime deadline = (path.getDurationDays() != null && path.getDurationDays() > 0)
                ? LocalDateTime.now().plusDays(path.getDurationDays()) : null;

        // 🔥 LOGIC MỚI: Kiểm tra xem đã từng gán chưa
        Optional<UserLearningPath> existingPathOpt = userPathRepository.findByUserIdAndPathId(request.getUserId(), request.getPathId());

        if (existingPathOpt.isPresent()) {
            UserLearningPath existingPath = existingPathOpt.get();
            // Nếu lộ trình đang ACTIVE hoặc COMPLETED -> Báo lỗi
            if (!"CANCELLED".equals(existingPath.getStatus())) {
                throw new RuntimeException("Nhân sự này đã và đang tham gia lộ trình này rồi!");
            } else {
                // Nếu là lộ trình đã bị gỡ (CANCELLED) -> KHÔI PHỤC LẠI
                existingPath.setStatus("NOT_STARTED");
                existingPath.setAssignedAt(LocalDateTime.now());
                existingPath.setDeadlineAt(deadline);
                userPathRepository.save(existingPath);
                return; // Xong, thoát hàm
            }
        }

        // Nếu chưa từng gán bao giờ -> TẠO MỚI
        UserLearningPath userPath = UserLearningPath.builder()
                .userId(request.getUserId())
                .pathId(request.getPathId())
                .assignedAt(LocalDateTime.now())
                .deadlineAt(deadline)
                .status("NOT_STARTED")
                .progress(0)
                .build();
        userPathRepository.save(userPath);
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

            long courseCount = pathCourseRepository.countByPathId(request.getPathId());
            if (courseCount == 0) {
                throw new RuntimeException("Lộ trình này đang rỗng! Vui lòng thêm ít nhất 1 khóa học trước khi gán hàng loạt.");
            }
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
                    profileRepository.save(profile);
                }
            }

            // 🔥 TÍNH NĂNG MỚI: Báo lỗi đích danh nhân sự nếu đã có lộ trình
            Optional<UserLearningPath> existingPathOpt = userPathRepository.findByUserIdAndPathId(userId, request.getPathId());

            if (existingPathOpt.isPresent()) {
                UserLearningPath existingPath = existingPathOpt.get();

                // Nếu đang học dở hoặc đã hoàn thành -> BÁO LỖI VÀ CHẶN TOÀN BỘ
                if (!"CANCELLED".equals(existingPath.getStatus())) {
                    String empName = profile != null ? profile.getFullName() : "ID " + userId;
                    throw new RuntimeException("Gán thất bại! Nhân sự [" + empName + "] đã và đang tham gia lộ trình này rồi.");
                } else {
                    // Nếu nhân sự này từng bị Gỡ (CANCELLED) -> Khôi phục lại
                    existingPath.setStatus("NOT_STARTED");
                    existingPath.setAssignedAt(now);
                    existingPath.setDeadlineAt(deadline);
                    userPathRepository.save(existingPath);
                }
            } else {
                // Tạo mới nếu chưa từng tồn tại
                UserLearningPath userPath = UserLearningPath.builder()
                        .userId(userId)
                        .pathId(request.getPathId())
                        .assignedAt(now)
                        .deadlineAt(deadline)
                        .status("NOT_STARTED")
                        .progress(0)
                        .build();
                userPathRepository.save(userPath);
            }
        }
    }

    @Override
    @Transactional
    public void removeCourseFromPath(Long pathId, Long courseId) {
        if (userPathRepository.existsByPathIdAndStatusNot(pathId, "CANCELLED")) {
            throw new RuntimeException("Lộ trình này đang có nhân sự theo học. Không thể gỡ khóa học để bảo vệ dữ liệu!");
        }
        pathCourseRepository.deleteByPathIdAndCourseId(pathId, courseId);

        List<AffiliatePathCourse> remainingCourses = pathCourseRepository.findByPathIdOrderByOrderIndexAsc(pathId);
        for (int i = 0; i < remainingCourses.size(); i++) remainingCourses.get(i).setOrderIndex(i + 1);
        pathCourseRepository.saveAll(remainingCourses);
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

        if (Boolean.FALSE.equals(profile.getIsCompletedIntro())) {
            Optional<AffiliateLearningPath> defaultPathOpt = pathRepository.findByIsDefaultForAffiliateTrue();
            if (defaultPathOpt.isPresent()) {
                AffiliateLearningPath defaultPath = defaultPathOpt.get();
                boolean exists = userPathRepository.existsByUserIdAndPathId(userId, defaultPath.getId());
                if (!exists) {
                    UserLearningPath defaultUserPath = UserLearningPath.builder()
                            .userId(userId)
                            .pathId(defaultPath.getId())
                            .assignedAt(LocalDateTime.now())
                            .deadlineAt(defaultPath.getDurationDays() > 0 ? LocalDateTime.now().plusDays(defaultPath.getDurationDays()) : null)
                            .status("NOT_STARTED")
                            .progress(0)
                            .build();
                    userPathRepository.save(defaultUserPath);
                }
            }
        }
        profileRepository.save(profile);
    }

    @Override
    @Transactional
    public void evaluatePathCompletion(Long userId) {
        List<UserLearningPath> userPaths = userPathRepository.findByUserIdAndStatusNot(userId, "COMPLETED");
        if (userPaths.isEmpty()) return;

        for (UserLearningPath userPath : userPaths) {
            List<AffiliatePathCourse> pathCourses = pathCourseRepository.findByPathIdOrderByOrderIndexAsc(userPath.getPathId());
            if (pathCourses.isEmpty()) continue;

            int totalMandatory = 0;
            int completedMandatory = 0;

            for (AffiliatePathCourse pc : pathCourses) {
                if (Boolean.FALSE.equals(pc.getIsMandatory())) continue;

                // 🌟 BỎ QUA KHÓA ẨN TRONG TÍNH TOÁN TIẾN ĐỘ
                AffiliateCourse course = courseRepository.findById(pc.getCourseId()).orElse(null);
                if (course == null || "HIDDEN".equals(course.getStatus())) continue;

                totalMandatory++;
                if (isCourseFullyCompleted(pc.getCourseId(), userId)) {
                    completedMandatory++;
                }
            }

            int currentProgress = (totalMandatory == 0) ? 0 : (completedMandatory * 100) / totalMandatory;
            userPath.setProgress(Math.max(0, Math.min(100, currentProgress)));

            // Cập nhật trạng thái
            if (totalMandatory > 0 && completedMandatory == totalMandatory) {
                userPath.setStatus("COMPLETED");

                // Giữ lại logic cờ chung (nếu cần)
                AffiliateProfile profile = profileRepository.findByUserId(userId);
                if (profile != null && Boolean.FALSE.equals(profile.getIsCompletedIntro())) {
                    profile.setIsCompletedIntro(true);
                    profileRepository.save(profile);
                }

                // 🔥 BỘ QUÉT LUẬT HOÀN THÀNH LỘ TRÌNH
                List<AffiliateBadge> pathBadges = affiliateBadgeRepository.findByTriggerType(BadgeTrigger.PATH_COMPLETED);
                for (AffiliateBadge badge : pathBadges) {
                    String targetPath = badge.getTriggerValue();
                    boolean isEligible = (targetPath == null || targetPath.trim().isEmpty() || targetPath.equals(String.valueOf(userPath.getPathId())));
                    if (isEligible) {
                        boolean alreadyHas = userBadgeRepository.existsByUserIdAndBadgeId(userId, badge.getId());
                        if (!alreadyHas) {
                            gamificationService.manuallyAwardBadge(userId, badge.getId());
                        }
                    }
                }
            } else if (currentProgress > 0) {
                userPath.setStatus("IN_PROGRESS");
            }

            userPathRepository.save(userPath);
        }
    }

    @Override
    @Transactional
    public void extendAffiliateDeadline1(Long userId, ExtendDeadlineRequest request) {
        UserLearningPath userPath = userPathRepository.findByUserIdAndPathId(userId, request.getPathId())
                .orElseThrow(() -> new RuntimeException("Nhân sự này chưa được gán Lộ trình này!"));

        if ("COMPLETED".equals(userPath.getStatus())) {
            throw new RuntimeException("Nhân sự này đã hoàn thành lộ trình, không cần gia hạn!");
        }

        userPath.setDeadlineAt(request.getNewDeadline());
        userPathRepository.save(userPath);
    }

    public AdminLmsDashboardResponse getAdminDashboardStats() {
        long totalLearners = profileRepository.count();
        long activeCourses = courseRepository.countByStatus("PUBLISHED");
        long totalBadges = userBadgeRepository.count();
        long totalAssigned = userPathRepository.countDistinctUsersWithPaths();
        long completed = profileRepository.countByIsCompletedIntroTrue();

        double completionRate = 0.0;
        if (totalAssigned > 0) {
            completionRate = ((double) completed / totalAssigned) * 100.0;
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
        AffiliateCourse course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy khóa học"));
        if (!"DRAFT".equals(course.getStatus())) {
            throw new AppException(ErrorCode.ACTION_NOT_ALLOWED);
        }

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

        if (userPathRepository.existsByPathIdAndStatusNot(id, "CANCELLED")) {
            throw new RuntimeException("Lộ trình này đang có nhân sự theo học. Bạn KHÔNG THỂ SỬA để đảm bảo tính toàn vẹn dữ liệu học tập!");
        }

        Boolean isDefault = request.getIsDefaultForAffiliate() != null ? request.getIsDefaultForAffiliate() : false;

        if (isDefault) {
            pathRepository.findByIsDefaultForAffiliateTrue().ifPresent(oldDefault -> {
                if (!oldDefault.getId().equals(id)) {
                    oldDefault.setIsDefaultForAffiliate(false); // Tước quyền
                    pathRepository.save(oldDefault); // Lưu lại ngầm bên dưới
                }
            });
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
                .durationDays(path.getDurationDays())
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

        // 🔥 CHẶN XÓA/ẨN LỘ TRÌNH MẶC ĐỊNH
        // Nếu lộ trình này đang là Onboarding mặc định, tuyệt đối không cho phép ẩn/xóa.
        if (Boolean.TRUE.equals(path.getIsDefaultForAffiliate())) {
            throw new RuntimeException("Đây là lộ trình MẶC ĐỊNH cho nhân viên mới. Để đảm bảo quy trình Onboarding không bị gián đoạn, bạn phải thiết lập một lộ trình khác làm mặc định trước khi thực hiện thao tác này!");
        }

        // 🔥 LOGIC XÓA THÔNG MINH (Chỉ chạy khi đã vượt qua chốt chặn trên)
        // Kiểm tra xem đã có ai được gán lộ trình này chưa
        if (userPathRepository.existsByPathId(id)) {
            // CÓ NGƯỜI HỌC -> XÓA MỀM (ARCHIVED)
            path.setStatus("ARCHIVED");
            pathRepository.save(path);
            return;
        }

        // CHƯA CÓ AI HỌC -> XÓA CỨNG (HARD DELETE)
        List<AffiliatePathCourse> pathCourses = pathCourseRepository.findByPathIdOrderByOrderIndexAsc(id);
        if (!pathCourses.isEmpty()) {
            pathCourseRepository.deleteAll(pathCourses);
        }
        pathRepository.delete(path);
    }

    @Override
    @Transactional
    public void reorderCoursesInPath(Long pathId, List<Long> courseIds) {
        if (userPathRepository.existsByPathIdAndStatusNot(pathId, "CANCELLED")) {
            throw new RuntimeException("Lộ trình này đang có người học. Không thể thay đổi thứ tự khóa học!");
        }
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

    @Override
    @Transactional
    public void updateCourseStatus(Long courseId, String status) {
        // 1. Tìm khóa học (Dùng RESOURCE_NOT_FOUND đã có trong ErrorCode của bạn)
        AffiliateCourse course = courseRepository.findById(courseId)
                .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND));

        // 2. Nếu chuyển sang trạng thái HIDDEN, thực hiện kiểm tra ràng buộc mới
        if ("HIDDEN".equals(status)) {

            // 🌟 ĐIỀU KIỆN 1 (GIỮ LẠI): Đang nằm trong lộ trình -> TUYỆT ĐỐI CẤM ẨN
            List<AffiliatePathCourse> pathCourses = pathCourseRepository.findByCourseId(courseId);
            if (pathCourses != null && !pathCourses.isEmpty()) {
                // Ném lỗi 409 Forbidden Action. (Admin sẽ nhận được thông báo không cho phép)
                throw new AppException(ErrorCode.ACTION_NOT_ALLOWED);
            }

            // 🌟 ĐIỀU KIỆN 2 (ĐÃ XÓA BỎ): Bỏ block check "Đã có người học".
            // Từ giờ: Khóa học lẻ (Public) dù có 1000 người học rồi thì Admin vẫn ấn nút ẨN được bình thường.
            // Lịch sử điểm, Quiz, Chứng chỉ của học viên vẫn nằm nguyên trong Database không bị mất đi đâu cả!
        }

        // 3. Cập nhật và lưu
        course.setStatus(status);
        courseRepository.save(course);
    }

        @Override
        @Transactional
        public void unassignPath (Long userId, Long pathId){
            userPathRepository.findByUserIdAndPathId(userId, pathId).ifPresent(userPath -> {
                userPath.setStatus("CANCELLED");
                userPathRepository.save(userPath);
            });
        }

        // =========================================================
        // 🔥 API MỚI: LẤY HỒ SƠ ĐÀO TẠO 360 ĐỘ CỦA NHÂN SỰ
        // =========================================================
        @Override
        public EmployeeTrainingProfileResponse getEmployeeTrainingProfile (Long userId){
            // 1. Lấy thông tin Gamification (Điểm, Hạng, Quiz) - Tái sử dụng logic cũ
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

            // 2. Lấy danh sách Huy Hiệu (Badges)
            List<EmployeeTrainingProfileResponse.BadgeDto> badgeDtos = new ArrayList<>();
            List<AffiliateUserBadge> userBadges = userBadgeRepository.findByUserIdOrderByEarnedAtDesc(userId);
            if (userBadges != null && !userBadges.isEmpty()) {
                for (AffiliateUserBadge ub : userBadges) {
                    affiliateBadgeRepository.findById(ub.getBadgeId()).ifPresent(badge -> {
                        badgeDtos.add(EmployeeTrainingProfileResponse.BadgeDto.builder()
                                .badgeId(Long.valueOf(badge.getId()))
                                .name(badge.getName())
                                .description(badge.getDescription())
                                .iconUrl(badge.getIconUrl())
                                .earnedAt(ub.getEarnedAt())
                                .build());
                    });
                }
            }

            // 3. Lấy danh sách Chứng chỉ (Certificates)
            List<EmployeeTrainingProfileResponse.CertificateDto> certDtos = new ArrayList<>();
            // 🔥 SỬ DỤNG HÀM TỪ REPO CỦA BẠN: Sắp xếp ngày cấp mới nhất lên đầu
            List<LmsCertificate> certificates = certificateRepository.findByUserIdOrderByIssuedAtDesc(userId);
            if (certificates != null && !certificates.isEmpty()) {
                for (LmsCertificate cert : certificates) {
                    String cName = courseRepository.findById(cert.getCourseId())
                            .map(AffiliateCourse::getTitle).orElse("Khóa học không xác định");

                    certDtos.add(EmployeeTrainingProfileResponse.CertificateDto.builder()
                            .certificateId(cert.getId())
                            .courseId(cert.getCourseId())
                            .courseName(cName)
                            .certificateUrl(cert.getPdfUrl()) // 🔥 Dùng getPdfUrl() theo chuẩn DB của bạn
                            .certificateCode(cert.getCertificateCode())
                            .issuedAt(cert.getIssuedAt())
                            .build());
                }
            }

            // 4. Đóng gói và trả về
            return EmployeeTrainingProfileResponse.builder()
                    .currentRank(currentRank)
                    .currentKpi(currentKpi)
                    .highestQuizScore(highestScore)
                    .passedQuizzesCount(passedQuizzes)
                    .badges(badgeDtos)
                    .certificates(certDtos)
                    .build();
        }

    // =========================================================
    // 🌟 API MỚI: XEM LẠI BÀI THI & FEEDBACK CHUYÊN GIA
    // =========================================================
    @Override
    public QuizReviewResponse getQuizReviewDetail(Long courseId, Long userId) {
        AffiliateQuiz quiz = quizRepository.findByCourseId(courseId)
                .orElseThrow(() -> new RuntimeException("Khóa học chưa có bài kiểm tra"));

        AffiliateCourse course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Khóa học không tồn tại"));

        // Chỉ lấy bài thi THẬT (Không lấy bài Practice), ưu tiên bài mới nộp nhất
        AffiliateQuizAttempt attempt = attemptRepository.findFirstByUserIdAndQuizIdAndIsPracticeFalseAndStatusInOrderByIdDesc(
                        userId, quiz.getId(), Arrays.asList("PENDING", "COMPLETED"))
                .orElseThrow(() -> new RuntimeException("Không tìm thấy bài thi gốc của bạn."));

        // ==========================================
        // 🌟 TÁI TẠO LẠI CHÍNH XÁC ĐỀ THI BẰNG HẠT GIỐNG RANDOM (SEED) TỪ ATTEMPT ID
        // ==========================================
        final Long attemptIdForSeed = attempt.getId();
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

            // Dùng ID bài nộp làm hạt giống để bốc đúng các câu cũ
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

        // Kéo các Option cho danh sách câu hỏi này
        List<Long> questionIds = finalQuestionList.stream().map(AffiliateQuizQuestion::getId).toList();
        List<AffiliateQuizOption> allOptions = optionRepository.findByQuestionIdIn(questionIds);

        // Kéo Tự luận đã lưu (Nếu có)
        List<AffiliateQuizEssayAnswer> essayAnswers = essayAnswerRepository.findByAttemptId(attempt.getId());
        Map<Long, AffiliateQuizEssayAnswer> essayMap = essayAnswers.stream()
                .collect(Collectors.toMap(AffiliateQuizEssayAnswer::getQuestionId, e -> e));

        // Phục hồi lại cục userAnswersJson
        Map<Long, SubmitQuizRequest.AnswerDto> userSelectionMap = new HashMap<>();
        try {
            if (attempt.getUserAnswersJson() != null && !attempt.getUserAnswersJson().isEmpty()) {
                com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
                SubmitQuizRequest.AnswerDto[] savedAnswers = mapper.readValue(attempt.getUserAnswersJson(), SubmitQuizRequest.AnswerDto[].class);
                for (var ans : savedAnswers) {
                    userSelectionMap.put(ans.getQuestionId(), ans);
                }
            }
        } catch (Exception e) {
            log.error("Lỗi đọc JSON User Answers", e);
        }

        // Đóng gói DTO
        List<QuizReviewResponse.QuestionReviewDto> questionReviews = finalQuestionList.stream().map(q -> {
            SubmitQuizRequest.AnswerDto userAns = userSelectionMap.get(q.getId());
            AffiliateQuizEssayAnswer essayAns = essayMap.get(q.getId());

            // Tái tạo lại thứ tự ngẫu nhiên của Đáp án giống hệt lúc thi
            List<AffiliateQuizOption> qOptions = allOptions.stream()
                    .filter(o -> o.getQuestionId().equals(q.getId()))
                    .collect(Collectors.toList());
            qOptions.sort(Comparator.comparing(AffiliateQuizOption::getId));
            Collections.shuffle(qOptions, new Random(attemptIdForSeed + q.getId()));

            List<QuizReviewResponse.OptionReviewDto> opts = qOptions.stream()
                    .map(o -> QuizReviewResponse.OptionReviewDto.builder()
                            .id(o.getId())
                            .content(o.getContent())
                            .isCorrect(o.getIsCorrect())
                            .build())
                    .toList();

            return QuizReviewResponse.QuestionReviewDto.builder()
                    .id(q.getId())
                    .content(q.getContent())
                    .questionType(q.getQuestionType())
                    .gradingMode(q.getGradingMode()) // 🌟 TRUYỀN XUỐNG FRONTEND
                    .options(opts)
                    .userSelectedOptionIds(userAns != null ? userAns.getSelectedOptionIds() : Collections.emptyList())
                    .userTextAnswer(essayAns != null ? essayAns.getAnswerText() : (userAns != null ? userAns.getTextAnswer() : null))
                    .build();
        }).toList();

        return QuizReviewResponse.builder()
                .quizId(quiz.getId())
                .status(attempt.getStatus())
                .isPassed(attempt.getIsPassed())
                .totalScore(attempt.getScore())
                .expertFeedback(attempt.getFeedback())
                .questions(questionReviews)
                .build();
    }

}
