package org.example.goalinproject.lms.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.lms.dto.request.*;
import org.example.goalinproject.lms.dto.response.*;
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
    private final AffiliateQuizAttemptRepository quizAttemptRepository;
    private final AffiliateQuizEssayAnswerRepository essayAnswerRepository;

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
                        .build())
                .toList();
    }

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
                .build();

        course = courseRepository.save(course);
        return CreateCourseResponse.builder().id(course.getId()).build();
    }

    @Override
    @Transactional
    public void updateCourse(Long courseId, CreateCourseRequest request) {
        org.example.goalinproject.entity.AffiliateCourse course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Khóa học không tồn tại"));

        if (!course.getTitle().equalsIgnoreCase(request.getTitle()) &&
                courseRepository.existsByTitleIgnoreCase(request.getTitle())) {
            throw new RuntimeException("Tên khóa học đã tồn tại");
        }

        course.setTitle(request.getTitle());
        course.setDescription(request.getDescription());
        course.setIsMandatory(request.getIsMandatory() != null ? request.getIsMandatory() : false);
        course.setThumbnailUrl(request.getThumbnailUrl());

        courseRepository.save(course);
    }

    @Override
    @Transactional
    public void publishCourse(Long courseId) {
        AffiliateCourse course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Khóa học không tồn tại"));
        course.setStatus("PUBLISHED");
        courseRepository.save(course);
    }

    @Override
    public java.util.List<org.example.goalinproject.lms.dto.response.LessonResponse> getLessonsByCourse(Long courseId) {
        if (!courseRepository.existsById(courseId)) {
            throw new RuntimeException("Khóa học không tồn tại");
        }

        return lessonRepository.findByCourseIdOrderByOrderIndexAsc(courseId).stream()
                .map(lesson -> org.example.goalinproject.lms.dto.response.LessonResponse.builder()
                        .id(lesson.getId())
                        .title(lesson.getTitle())
                        .videoUrl(lesson.getVideoUrl())
                        .contentType(lesson.getContentType())
                        .content(lesson.getContent())
                        .orderIndex(lesson.getOrderIndex())
                        .build())
                .toList();
    }

    @Override
    @Transactional
    public org.example.goalinproject.lms.dto.response.CreateLessonResponse createLesson(org.example.goalinproject.lms.dto.request.CreateLessonRequest request) {
        if (!courseRepository.existsById(request.getCourseId())) {
            throw new RuntimeException("Khóa học không tồn tại để thêm bài giảng");
        }

        Integer maxOrder = lessonRepository.findMaxOrderIndexByCourseId(request.getCourseId());

        org.example.goalinproject.entity.AffiliateLesson lesson = org.example.goalinproject.entity.AffiliateLesson.builder()
                .courseId(request.getCourseId())
                .title(request.getTitle())
                .videoUrl(request.getVideoUrl())
                .contentType(request.getContentType() != null ? request.getContentType() : "VIDEO")
                .content(request.getContent())
                .orderIndex(maxOrder != null ? maxOrder + 1 : 1)
                .build();

        lesson = lessonRepository.save(lesson);

        return org.example.goalinproject.lms.dto.response.CreateLessonResponse.builder()
                .id(lesson.getId())
                .build();
    }

    @Override
    @Transactional
    public void updateLesson(Long lessonId, org.example.goalinproject.lms.dto.request.UpdateLessonRequest request) {
        AffiliateLesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new RuntimeException("Bài giảng không tồn tại"));

        lesson.setTitle(request.getTitle());
        lesson.setContentType(request.getContentType() != null ? request.getContentType() : "VIDEO");
        lesson.setVideoUrl(request.getVideoUrl());
        lesson.setContent(request.getContent());

        lessonRepository.save(lesson);
    }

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
        org.example.goalinproject.entity.AffiliateQuiz quiz = quizRepository.findByCourseId(courseId)
                .orElseThrow(() -> new RuntimeException("Khóa học này chưa được cấu hình bài kiểm tra (Quiz)"));

        java.util.List<org.example.goalinproject.entity.AffiliateQuizQuestion> questions =
                questionRepository.findByQuizId(quiz.getId());

        if (questions.isEmpty()) {
            return org.example.goalinproject.lms.dto.response.QuizDetailResponse.builder()
                    .passScore(quiz.getPassScore())
                    .timeLimitMinutes(quiz.getTimeLimitMinutes())
                    .totalQuestions(quiz.getTotalQuestions())
                    .targetCategoryIds(quiz.getTargetCategoryIds())
                    .targetLevels(quiz.getTargetLevels())
                    .targetQuestionTypes(quiz.getTargetQuestionTypes())
                    .targetEssayCount(quiz.getTargetEssayCount())
                    .questions(java.util.Collections.emptyList())
                    .build();
        }

        java.util.List<Long> questionIds = questions.stream().map(q -> q.getId()).toList();
        java.util.List<org.example.goalinproject.entity.AffiliateQuizOption> allOptions =
                optionRepository.findByQuestionIdIn(questionIds);

        java.util.Map<Long, java.util.List<org.example.goalinproject.lms.dto.response.QuizOptionResponse>> optionsMap =
                allOptions.stream()
                        .map(o -> org.example.goalinproject.lms.dto.response.QuizOptionResponse.builder()
                                .id(o.getId())
                                .content(o.getContent())
                                .isCorrect(o.getIsCorrect())
                                .questionId(o.getQuestionId())
                                .build())
                        .collect(java.util.stream.Collectors.groupingBy(o -> o.getQuestionId()));

        java.util.List<org.example.goalinproject.lms.dto.response.QuizQuestionResponse> questionResponses = questions.stream()
                .map(q -> org.example.goalinproject.lms.dto.response.QuizQuestionResponse.builder()
                        .id(q.getId())
                        .content(q.getContent())
                        .questionType(q.getQuestionType())
                        // 🌟 ĐÃ FIX LỖI: Trả về chế độ chấm và đáp án mẫu để Frontend không bị reset về AUTO_PASS
                        .gradingMode(q.getGradingMode())
                        .explanation(q.getExplanation())
                        // 🌟 TRẢ VỀ CỜ TỪ KHO ĐỂ FRONTEND KHÓA CÁC Ô INPUT (Không cho sửa)
                        .isFromBank(q.getIsFromBank())
                        .options(optionsMap.getOrDefault(q.getId(), java.util.Collections.emptyList()))
                        .build())
                .toList();

        return org.example.goalinproject.lms.dto.response.QuizDetailResponse.builder()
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
    public org.example.goalinproject.lms.dto.response.CourseProgressDetailResponse getLessonProgressByCourse(Long courseId, Long userId) {
        List<org.example.goalinproject.entity.AffiliateLesson> lessons = lessonRepository.findByCourseIdOrderByOrderIndexAsc(courseId);
        if (lessons.isEmpty()) return org.example.goalinproject.lms.dto.response.CourseProgressDetailResponse.builder().lessons(java.util.Collections.emptyList()).isPassed(false).isPending(false).build();

        List<Long> lessonIds = lessons.stream().map(org.example.goalinproject.entity.AffiliateLesson::getId).toList();
        List<org.example.goalinproject.entity.AffiliateCourseProgress> progressList = progressRepository.findByUserIdAndLessonIdIn(userId, lessonIds);
        Map<Long, String> progressMap = progressList.stream().collect(java.util.stream.Collectors.toMap(org.example.goalinproject.entity.AffiliateCourseProgress::getLessonId, org.example.goalinproject.entity.AffiliateCourseProgress::getStatus, (existing, replacement) -> existing));

        List<org.example.goalinproject.lms.dto.response.LessonProgressResponse> lessonResponses = lessons.stream().map(lesson ->
                org.example.goalinproject.lms.dto.response.LessonProgressResponse.builder()
                        .lessonId(lesson.getId()).title(lesson.getTitle()).videoUrl(lesson.getVideoUrl()).contentType(lesson.getContentType()).content(lesson.getContent())
                        .status(progressMap.getOrDefault(lesson.getId(), "NOT_STARTED")).build()
        ).toList();

        boolean isPassed = false;
        boolean isPending = false;

        java.util.Optional<org.example.goalinproject.entity.AffiliateQuiz> optionalQuiz = quizRepository.findByCourseId(courseId);
        if (optionalQuiz.isPresent()) {
            Long quizId = optionalQuiz.get().getId();
            isPassed = attemptRepository.existsByUserIdAndQuizIdAndIsPassedTrue(userId, quizId);
            isPending = attemptRepository.existsByUserIdAndQuizIdAndStatus(userId, quizId, "PENDING");
        }

        return org.example.goalinproject.lms.dto.response.CourseProgressDetailResponse.builder()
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

        AffiliateCourseProgress progress =
                progressRepository.findByUserIdAndLessonId(userId, lessonId)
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
    }

    // =========================================================
// 🌟 PHASE 11.2: SỬA LỖI RANDOM TRÙNG CÂU HỎI ĐÃ GHIM
// =========================================================
    @Override
    public org.example.goalinproject.lms.dto.response.QuizStartResponse startQuiz(Long courseId) {
        org.example.goalinproject.entity.AffiliateQuiz quiz = quizRepository.findByCourseId(courseId)
                .orElseThrow(() -> new RuntimeException("Khóa học chưa có bài kiểm tra"));

        List<org.example.goalinproject.entity.AffiliateQuizQuestion> fixedQuestions = questionRepository.findByQuizId(quiz.getId());
        List<org.example.goalinproject.entity.AffiliateQuizQuestion> finalQuestionList = new ArrayList<>(fixedQuestions);

        // 🌟 CHỐT CHẶN: Lấy danh sách nội dung (content) của các câu đã ghim để lát nữa đem đi đối chiếu
        java.util.Set<String> fixedQuestionContents = fixedQuestions.stream()
                .map(org.example.goalinproject.entity.AffiliateQuizQuestion::getContent)
                .collect(java.util.stream.Collectors.toSet());

        int totalRequired = quiz.getTotalQuestions() != null ? quiz.getTotalQuestions() : 10;
        int missingCount = totalRequired - fixedQuestions.size();

        if (missingCount > 0) {
            // Lấy tất cả câu hỏi từ ngân hàng
            List<org.example.goalinproject.entity.AffiliateQuizQuestion> bankQuestions = questionRepository.findByQuizIdIsNull();

            // 🌟 BỘ LỌC CHỐNG TRÙNG LẶP: Đá văng các câu trong ngân hàng mà ĐÃ CÓ MẶT trong danh sách cố định
            bankQuestions = bankQuestions.stream()
                    .filter(q -> !fixedQuestionContents.contains(q.getContent()))
                    .collect(java.util.stream.Collectors.toList());

            // Lọc Chủ đề & Độ khó
            if (quiz.getTargetCategoryIds() != null && !quiz.getTargetCategoryIds().trim().isEmpty()) {
                List<Long> targetCats = java.util.Arrays.stream(quiz.getTargetCategoryIds().split(",")).map(Long::valueOf).toList();
                bankQuestions = bankQuestions.stream().filter(q -> q.getCategoryId() != null && targetCats.contains(q.getCategoryId())).collect(java.util.stream.Collectors.toList());
            }
            if (quiz.getTargetLevels() != null && !quiz.getTargetLevels().trim().isEmpty()) {
                List<String> targetLvls = java.util.Arrays.asList(quiz.getTargetLevels().split(","));
                bankQuestions = bankQuestions.stream().filter(q -> q.getLevel() != null && targetLvls.contains(q.getLevel())).collect(java.util.stream.Collectors.toList());
            }

            // Lọc Loại câu hỏi
            if (quiz.getTargetQuestionTypes() != null && !quiz.getTargetQuestionTypes().trim().isEmpty()) {
                List<String> targetTypes = java.util.Arrays.asList(quiz.getTargetQuestionTypes().split(","));
                bankQuestions = bankQuestions.stream()
                        .filter(q -> q.getQuestionType() != null && targetTypes.contains(q.getQuestionType()))
                        .collect(java.util.stream.Collectors.toList());
            }

            int targetEssayCount = quiz.getTargetEssayCount() != null ? quiz.getTargetEssayCount() : 0;
            int neededRandomEssays = Math.min(targetEssayCount, missingCount);

            List<org.example.goalinproject.entity.AffiliateQuizQuestion> bankEssays = new ArrayList<>();
            List<org.example.goalinproject.entity.AffiliateQuizQuestion> bankOthers = new ArrayList<>();

            for (var q : bankQuestions) {
                if ("ESSAY".equals(q.getQuestionType())) bankEssays.add(q);
                else bankOthers.add(q);
            }

            java.util.Collections.shuffle(bankEssays);
            java.util.Collections.shuffle(bankOthers);

            int actualEssayPicks = Math.min(neededRandomEssays, bankEssays.size());
            List<org.example.goalinproject.entity.AffiliateQuizQuestion> randomEssays = bankEssays.stream().limit(actualEssayPicks).toList();
            finalQuestionList.addAll(randomEssays);

            int remainingMissingCount = missingCount - actualEssayPicks;
            if (remainingMissingCount > 0) {
                List<org.example.goalinproject.entity.AffiliateQuizQuestion> randomOthers = bankOthers.stream().limit(remainingMissingCount).toList();
                finalQuestionList.addAll(randomOthers);
            }
        }

        java.util.Collections.shuffle(finalQuestionList);

        List<org.example.goalinproject.lms.dto.response.QuizStartQuestionResponse> questionResponses = finalQuestionList.stream().map(q -> {
            List<org.example.goalinproject.entity.AffiliateQuizOption> options = optionRepository.findByQuestionId(q.getId());
            java.util.Collections.shuffle(options);

            List<org.example.goalinproject.lms.dto.response.QuizStartOptionResponse> optionResponses = options.stream().map(o ->
                    org.example.goalinproject.lms.dto.response.QuizStartOptionResponse.builder().id(o.getId()).content(o.getContent()).build()
            ).toList();

            return org.example.goalinproject.lms.dto.response.QuizStartQuestionResponse.builder()
                    .id(q.getId())
                    .content(q.getContent())
                    .questionType(q.getQuestionType())
                    .options(optionResponses)
                    .build();
        }).toList();

        return org.example.goalinproject.lms.dto.response.QuizStartResponse.builder()
                .quizId(quiz.getId())
                .timeLimit(quiz.getTimeLimitMinutes())
                .questions(questionResponses)
                .build();
    }

    @Override
    @Transactional
    public org.example.goalinproject.lms.dto.response.SubmitQuizResponse submitQuiz(
            Long quizId,
            org.example.goalinproject.lms.dto.request.SubmitQuizRequest request,
            Long userId) {

        org.example.goalinproject.entity.AffiliateQuiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new RuntimeException("Bài kiểm tra không tồn tại"));

        java.util.List<org.example.goalinproject.lms.dto.request.SubmitQuizRequest.AnswerDto> userAnswers = request.getAnswers();
        int totalActualQuestions = userAnswers.size();
        if (totalActualQuestions == 0) throw new RuntimeException("Dữ liệu bài thi không hợp lệ");

        java.util.List<Long> questionIds = userAnswers.stream().map(org.example.goalinproject.lms.dto.request.SubmitQuizRequest.AnswerDto::getQuestionId).toList();
        java.util.List<org.example.goalinproject.entity.AffiliateQuizQuestion> questions = questionRepository.findAllById(questionIds);
        java.util.Map<Long, org.example.goalinproject.entity.AffiliateQuizQuestion> questionMap = questions.stream().collect(java.util.stream.Collectors.toMap(org.example.goalinproject.entity.AffiliateQuizQuestion::getId, q -> q));

        java.util.List<org.example.goalinproject.entity.AffiliateQuizOption> allCorrectOptions = optionRepository.findByQuestionIdInAndIsCorrectTrue(questionIds);
        java.util.Map<Long, java.util.Set<Long>> correctMap = allCorrectOptions.stream().collect(java.util.stream.Collectors.groupingBy(org.example.goalinproject.entity.AffiliateQuizOption::getQuestionId, java.util.stream.Collectors.mapping(org.example.goalinproject.entity.AffiliateQuizOption::getId, java.util.stream.Collectors.toSet())));

        int correctCount = 0;
        int pendingManualCount = 0;
        java.util.List<org.example.goalinproject.entity.AffiliateQuizEssayAnswer> essayAnswersToSave = new java.util.ArrayList<>();

        for (var answer : userAnswers) {
            org.example.goalinproject.entity.AffiliateQuizQuestion q = questionMap.get(answer.getQuestionId());
            if (q == null) continue;

            if ("ESSAY".equals(q.getQuestionType())) {
                String textAns = answer.getTextAnswer();
                boolean hasText = textAns != null && !textAns.trim().isEmpty();

                String gradingMode = q.getGradingMode() != null ? q.getGradingMode().trim().toUpperCase() : "AUTO_PASS";

                if ("AUTO".equals(gradingMode) || "AUTO_PASS".equals(gradingMode)) {
                    if (hasText) correctCount++;
                } else {
                    pendingManualCount++;
                    essayAnswersToSave.add(org.example.goalinproject.entity.AffiliateQuizEssayAnswer.builder()
                            .questionId(q.getId()).answerText(textAns).build());
                }
            } else {
                java.util.Set<Long> correctOptionIds = correctMap.get(answer.getQuestionId());
                java.util.List<Long> userSelectedIds = answer.getSelectedOptionIds();
                if (correctOptionIds != null && userSelectedIds != null) {
                    if (new java.util.HashSet<>(userSelectedIds).equals(correctOptionIds)) correctCount++;
                }
            }
        }

        double rawObjectiveScore = ((double) correctCount / totalActualQuestions) * 100;
        java.math.BigDecimal objectiveScore = java.math.BigDecimal.valueOf(rawObjectiveScore).setScale(2, java.math.RoundingMode.HALF_UP);

        boolean hasPending = pendingManualCount > 0;
        String status = hasPending ? "PENDING" : "COMPLETED";
        boolean isPassed = !hasPending && (objectiveScore.doubleValue() >= quiz.getPassScore());

        org.example.goalinproject.entity.AffiliateQuizAttempt attempt = org.example.goalinproject.entity.AffiliateQuizAttempt.builder()
                .userId(userId).quizId(quizId).score(objectiveScore).objectiveScore(objectiveScore).essayScore(java.math.BigDecimal.ZERO)
                .isPassed(isPassed).status(status).build();
        attempt = attemptRepository.save(attempt);

        if (!essayAnswersToSave.isEmpty()) {
            for (var ea : essayAnswersToSave) ea.setAttemptId(attempt.getId());
            essayAnswerRepository.saveAll(essayAnswersToSave);
        }

        return org.example.goalinproject.lms.dto.response.SubmitQuizResponse.builder()
                .score(objectiveScore)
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

        org.example.goalinproject.entity.AffiliateQuiz quiz = quizRepository.findByCourseId(courseId)
                .orElseGet(() -> org.example.goalinproject.entity.AffiliateQuiz.builder().courseId(courseId).build());

        quiz.setTitle("Bài kiểm tra: " + course.getTitle());
        quiz.setPassScore(request.getPassScore());
        quiz.setTimeLimitMinutes(request.getTimeLimitMinutes());
        quiz.setTargetEssayCount(request.getTargetEssayCount());

        if (request.getTotalQuestions() != null) {
            quiz.setTotalQuestions(request.getTotalQuestions());
        }

        if (request.getTargetCategoryIds() != null && !request.getTargetCategoryIds().isEmpty()) {
            String categoryIdsStr = request.getTargetCategoryIds().stream().map(String::valueOf).collect(java.util.stream.Collectors.joining(","));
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

        if (request.getTargetQuestionTypes() != null && !request.getTargetQuestionTypes().isEmpty()) {
            String qTypesStr = String.join(",", request.getTargetQuestionTypes());
            quiz.setTargetQuestionTypes(qTypesStr);
        } else {
            quiz.setTargetQuestionTypes(null);
        }

        quiz = quizRepository.save(quiz);

        List<org.example.goalinproject.entity.AffiliateQuizQuestion> oldQuestions = questionRepository.findByQuizId(quiz.getId());
        if (!oldQuestions.isEmpty()) {
            List<Long> oldQuestionIds = oldQuestions.stream().map(q -> q.getId()).toList();
            optionRepository.deleteAllByQuestionIdIn(oldQuestionIds);
            questionRepository.deleteAll(oldQuestions);
        }

        if (request.getQuestions() != null) {
            for (SaveQuizRequest.QuestionDto qDto : request.getQuestions()) {
                org.example.goalinproject.entity.AffiliateQuizQuestion question = org.example.goalinproject.entity.AffiliateQuizQuestion.builder()
                        .quizId(quiz.getId())
                        .content(qDto.getContent())
                        .questionType(qDto.getQuestionType() != null ? qDto.getQuestionType() : "SINGLE_CHOICE")
                        .explanation(qDto.getExplanation())
                        .gradingMode(qDto.getGradingMode())
                        // 🌟 LƯU CỜ TỪ KHO VÀO DATABASE
                        .isFromBank(qDto.getIsFromBank() != null ? qDto.getIsFromBank() : false)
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

    @Override
    @Transactional
    public void pingLessonProgress(Long lessonId, org.example.goalinproject.lms.dto.request.PingProgressRequest request, Long userId) {
        org.example.goalinproject.entity.AffiliateCourseProgress progress =
                progressRepository.findByUserIdAndLessonId(userId, lessonId)
                        .orElseGet(() -> org.example.goalinproject.entity.AffiliateCourseProgress.builder()
                                .userId(userId).lessonId(lessonId).status("IN_PROGRESS").accumulatedSeconds(0).build());

        if ("COMPLETED".equals(progress.getStatus())) return;

        int currentSeconds = progress.getAccumulatedSeconds() != null ? progress.getAccumulatedSeconds() : 0;
        progress.setAccumulatedSeconds(currentSeconds + 10);

        if (request.getTotalDurationInSeconds() != null && request.getTotalDurationInSeconds() > 0) {
            int requiredSeconds = (int) (request.getTotalDurationInSeconds() * 0.9);
            if (progress.getAccumulatedSeconds() >= requiredSeconds) {
                progress.setStatus("COMPLETED");
                progress.setCompletedAt(java.time.LocalDateTime.now());
            }
        }
        progressRepository.save(progress);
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

        List<AffiliateCourse> allPublished = courseRepository.findAll().stream().filter(c -> "PUBLISHED".equals(c.getStatus())).toList();
        List<AffiliateCourseListResponse> response = new ArrayList<>();

        for (AffiliateCourse course : allPublished) {
            boolean isUnlocked = true;
            Optional<AffiliatePathCourse> inPath = pathCourses.stream().filter(pc -> pc.getCourseId().equals(course.getId())).findFirst();

            if (inPath.isPresent()) {
                if (hasFoundLock && inPath.get().getOrderIndex() > getOrderIndexOfCourse(pathCourses, currentLockedFromCourseId)) {
                    isUnlocked = false;
                }
            }

            int progressInt = calculateCourseProgressInternal(currentUserId, course.getId());
            int safeProgress = Math.max(0, Math.min(100, progressInt));

            response.add(AffiliateCourseListResponse.builder().id(course.getId()).title(course.getTitle()).thumbnailUrl(course.getThumbnailUrl()).progress(safeProgress + "%").isUnlocked(isUnlocked).build());
        }
        return response;
    }

    private int calculateCourseProgressInternal(Long userId, Long courseId) {
        if (isCourseFullyCompleted(courseId, userId)) return 100;
        long totalLessons = lessonRepository.countByCourseId(courseId);
        if (totalLessons == 0) return 0;

        long completedLessons = progressRepository.countCompletedLessonsByCourse(userId, courseId);
        int progress = (int) ((completedLessons * 100) / totalLessons);

        if (progress >= 100) return 99;
        return progress;
    }

    private boolean isCourseFullyCompleted(Long courseId, Long userId) {
        List<org.example.goalinproject.entity.AffiliateLesson> lessons = lessonRepository.findByCourseIdOrderByOrderIndexAsc(courseId);
        boolean allLessonsDone = true;

        if (!lessons.isEmpty()) {
            List<Long> lessonIds = lessons.stream().map(l -> l.getId()).toList();
            long completedCount = progressRepository.countByUserIdAndLessonIdInAndStatus(userId, lessonIds, "COMPLETED");
            allLessonsDone = (completedCount == lessons.size());
        }

        boolean quizPassed = true;
        java.util.Optional<org.example.goalinproject.entity.AffiliateQuiz> quizOpt = quizRepository.findByCourseId(courseId);
        if (quizOpt.isPresent()) {
            quizPassed = attemptRepository.existsByUserIdAndQuizIdAndIsPassedTrue(userId, quizOpt.get().getId());
        }

        return allLessonsDone && quizPassed;
    }

    private String calculateCourseProgress(Long courseId, Long userId) {
        List<org.example.goalinproject.entity.AffiliateLesson> lessons = lessonRepository.findByCourseIdOrderByOrderIndexAsc(courseId);
        if (lessons.isEmpty()) return "0%";

        List<Long> lessonIds = lessons.stream().map(l -> l.getId()).toList();
        long completedCount = progressRepository.countByUserIdAndLessonIdInAndStatus(userId, lessonIds, "COMPLETED");

        int percentage = (int) ((completedCount * 100.0) / lessons.size());
        return percentage + "%";
    }

    @Override
    public AffiliateDashboardResponse getPersonalDashboard(Long userId) {
        Map<String, Long> learningStats = progressRepository.getLearningProgressStats(userId);
        long totalLessons = learningStats.getOrDefault("total_lessons", 0L);
        long completedLessons = learningStats.getOrDefault("completed_lessons", 0L);

        String overallProgress = "0%";
        if (totalLessons > 0) {
            int percentage = (int) ((completedLessons * 100.0) / totalLessons);
            overallProgress = percentage + "%";
        }

        java.math.BigDecimal highestScore = java.math.BigDecimal.ZERO;
        java.util.Optional<org.example.goalinproject.entity.AffiliateQuizAttempt> bestAttempt = attemptRepository.findTopByUserIdOrderByScoreDesc(userId);
        if (bestAttempt.isPresent()) highestScore = bestAttempt.get().getScore();

        java.math.BigDecimal currentKpi = java.math.BigDecimal.ZERO;
        String currentRank = "Chưa có hạng";

        java.util.Optional<org.example.goalinproject.entity.AffiliateKpiRecord> kpiOpt = kpiRecordRepository.findTopByUserIdOrderByIdDesc(userId);
        if (kpiOpt.isPresent() && kpiOpt.get().getCurrentValue() != null) currentKpi = kpiOpt.get().getCurrentValue();

        java.util.Optional<org.example.goalinproject.entity.AffiliateProfile> profileOpt = profileRepository.findById(userId);
        if (profileOpt.isPresent() && profileOpt.get().getRankId() != null) {
            java.util.Optional<org.example.goalinproject.entity.AffiliateRank> rankOpt = rankRepository.findById(profileOpt.get().getRankId());
            if (rankOpt.isPresent()) currentRank = rankOpt.get().getName();
        }

        int passedQuizzes = (int) attemptRepository.countByUserIdAndIsPassedTrue(userId);

        List<org.example.goalinproject.entity.AffiliateCourse> mandatoryCourses = courseRepository.findAllByOrderByOrderIndexAsc().stream().filter(c -> c.getIsMandatory() != null && c.getIsMandatory()).toList();

        int totalMandatory = mandatoryCourses.size();
        int completedMandatory = 0;

        for (org.example.goalinproject.entity.AffiliateCourse course : mandatoryCourses) {
            if (isCourseFullyCompleted(course.getId(), userId)) completedMandatory++;
        }

        return AffiliateDashboardResponse.builder()
                .totalMandatoryCourses(totalMandatory).completedMandatoryCourses(completedMandatory).overallLearningProgress(overallProgress)
                .highestQuizScore(highestScore).passedQuizzesCount(passedQuizzes).currentKpiValue(currentKpi).currentRank(currentRank).build();
    }

    @Override
    public LearningPathResponse createLearningPath(CreatePathRequest request) {
        AffiliateLearningPath path = AffiliateLearningPath.builder().title(request.getTitle()).description(request.getDescription()).status("ACTIVE").build();
        path = pathRepository.save(path);
        return LearningPathResponse.builder().id(path.getId()).title(path.getTitle()).description(path.getDescription()).status(path.getStatus()).build();
    }

    @Override
    public void addCourseToPath(Long pathId, AddCourseToPathRequest request) {
        if (!pathRepository.existsById(pathId)) throw new RuntimeException("Lộ trình học tập không tồn tại!");
        if (!courseRepository.existsById(request.getCourseId())) throw new RuntimeException("Khóa học không tồn tại!");

        Integer maxOrder = pathCourseRepository.findMaxOrderIndexByPathId(pathId);
        int nextOrder = (maxOrder == null) ? 1 : maxOrder + 1;

        AffiliatePathCourse pathCourse = AffiliatePathCourse.builder().pathId(pathId).courseId(request.getCourseId()).orderIndex(nextOrder).isMandatory(request.getIsMandatory()).build();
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

        return MyLearningPathResponse.builder().pathId(path.getId()).title(path.getTitle()).description(path.getDescription()).progressPercent(progressPercent).courses(courseDtos).build();
    }

    private int getOrderIndexOfCourse(List<AffiliatePathCourse> pathCourses, Long courseId) {
        if (courseId == null) return 999;
        for (AffiliatePathCourse pc : pathCourses) {
            if (pc.getCourseId().equals(courseId)) return pc.getOrderIndex();
        }
        return 999;
    }

    private String checkCourseStatus(Long userId, Long courseId) {
        if (isCourseFullyCompleted(courseId, userId)) return "COMPLETED";
        boolean hasStartedLearning = progressRepository.hasStartedCourse(userId, courseId);
        if (hasStartedLearning) return "IN_PROGRESS";
        return "NOT_STARTED";
    }

    @Override
    public List<LearningPathResponse> getAllPaths() {
        return pathRepository.findAll().stream().map(path -> LearningPathResponse.builder().id(path.getId()).title(path.getTitle()).description(path.getDescription()).status(path.getStatus()).build()).toList();
    }

    @Override
    public List<CourseResponse> getCoursesByPath(Long pathId) {
        if (!pathRepository.existsById(pathId)) throw new RuntimeException("Lộ trình không tồn tại");
        List<AffiliatePathCourse> pathCourses = pathCourseRepository.findByPathIdOrderByOrderIndexAsc(pathId);

        return pathCourses.stream().map(pc -> {
            AffiliateCourse course = courseRepository.findById(pc.getCourseId()).orElse(null);
            if (course == null) return null;

            return CourseResponse.builder().id(course.getId()).title(course.getTitle()).isMandatory(pc.getIsMandatory()).description(course.getDescription()).thumbnailUrl(course.getThumbnailUrl()).status(course.getStatus()).build();
        }).filter(java.util.Objects::nonNull).toList();
    }

    @Override
    public List<AffiliateProfileResponse> getAllAffiliatesWithPaths() {
        return profileRepository.findAll().stream().map(profile -> {
            String pathName = "Chưa gán";
            if (profile.getLearningPathId() != null) {
                pathName = pathRepository.findById(profile.getLearningPathId()).map(AffiliateLearningPath::getTitle).orElse("Chưa gán");
            }
            return AffiliateProfileResponse.builder().userId(profile.getUserId()).fullName(profile.getFullName()).phone(profile.getPhone()).currentPathId(profile.getLearningPathId()).currentPathName(pathName).build();
        }).toList();
    }

    @Override
    @Transactional
    public void assignPathToAffiliate(AssignPathRequest request) {
        AffiliateProfile profile = profileRepository.findByUserId(request.getUserId());
        if (profile == null) throw new RuntimeException("Không tìm thấy hồ sơ CTV này!");
        if (request.getPathId() != null && !pathRepository.existsById(request.getPathId())) throw new RuntimeException("Lộ trình học tập không tồn tại!");
        profile.setLearningPathId(request.getPathId());
        profileRepository.save(profile);
    }

    @Override
    @Transactional
    public void bulkAssignPathToAffiliates(BulkAssignPathRequest request) {
        if (request.getUserIds() == null || request.getUserIds().isEmpty()) throw new RuntimeException("Danh sách CTV trống!");
        if (request.getPathId() != null && !pathRepository.existsById(request.getPathId())) throw new RuntimeException("Lộ trình học tập không tồn tại!");
        List<AffiliateProfile> profiles = profileRepository.findAllByUserIdIn(request.getUserIds());
        for (AffiliateProfile profile : profiles) profile.setLearningPathId(request.getPathId());
        profileRepository.saveAll(profiles);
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
}