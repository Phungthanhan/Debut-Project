package org.example.goalinproject.lms.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.auth.security.SecurityUtils;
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
    // 🔥 THÊM 3 REPOSITORY NÀY VÀO ĐỂ LẤY REAL DATA
    private final AffiliateProfileRepository profileRepository;
    private final AffiliateKpiRecordRepository kpiRecordRepository;
    private final AffiliateRankRepository rankRepository;
     private final AffiliateLearningPathRepository pathRepository;
     private final AffiliatePathCourseRepository pathCourseRepository;
    private final AffiliateQuizAttemptRepository quizAttemptRepository;

    // =========================================================
    // API 3.1: Lấy danh sách Khóa học (Admin)
    // =========================================================
    @Override
    public List<CourseResponse> getAllCourses() {
        return courseRepository.findAll().stream()
                .map(course -> CourseResponse.builder()
                        .id(course.getId())
                        .title(course.getTitle())
                        .description(course.getDescription()) // 🔥 THÊM
                        .isMandatory(course.getIsMandatory())
                        .thumbnailUrl(course.getThumbnailUrl()) // 🔥 THÊM
                        .status(course.getStatus()) // 🔥 THÊM
                        .build())
                .toList();
    }

    // Sửa hàm tạo khóa học
    @Override
    @Transactional
    public CreateCourseResponse createCourse(CreateCourseRequest request) {
        if (courseRepository.existsByTitleIgnoreCase(request.getTitle())) {
            throw new RuntimeException("Tên khóa học đã tồn tại");
        }

        // Tự động sắp xếp index
        Integer maxOrder = courseRepository.findMaxOrderIndex(); // Yêu cầu viết hàm này trong Repository
        int nextOrder = (maxOrder != null) ? maxOrder + 1 : 1;

        AffiliateCourse course = AffiliateCourse.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .isMandatory(request.getIsMandatory() != null ? request.getIsMandatory() : false)
                .thumbnailUrl(request.getThumbnailUrl()) // 🔥 Lưu URL ảnh
                .orderIndex(nextOrder)
                .status("DRAFT") // 🔥 Mặc định khóa học tạo ra là Bản Nháp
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
        org.example.goalinproject.entity.AffiliateCourse course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Khóa học không tồn tại"));

        // Kiểm tra xem tên mới có bị trùng với khóa học KHÁC không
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

    // Viết thêm hàm này (Nhớ khai báo trong interface AffiliateLmsService)
    @Override
    @Transactional
    public void publishCourse(Long courseId) {
        AffiliateCourse course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Khóa học không tồn tại"));
        course.setStatus("PUBLISHED"); // Đổi trạng thái để public cho học sinh
        courseRepository.save(course);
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
                        .contentType(lesson.getContentType())
                        .content(lesson.getContent()) // 🔥 THÊM DÒNG NÀY ĐỂ VUE LẤY ĐƯỢC CHỮ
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

        org.example.goalinproject.entity.AffiliateLesson lesson = org.example.goalinproject.entity.AffiliateLesson.builder()
                .courseId(request.getCourseId())
                .title(request.getTitle())
                .videoUrl(request.getVideoUrl())
                // Đồng đội bạn đang để mặc định là "VIDEO", ta giữ nguyên logic của bạn ấy
                .contentType(request.getContentType() != null ? request.getContentType() : "VIDEO")
                .content(request.getContent()) // 🔥 THÊM DÒNG NÀY ĐỂ LƯU CHỮ
                .orderIndex(maxOrder != null ? maxOrder + 1 : 1) // Cẩn thận vụ maxOrder bị null nhé!
                .build();

        lesson = lessonRepository.save(lesson);

        return org.example.goalinproject.lms.dto.response.CreateLessonResponse.builder()
                .id(lesson.getId())
                .build();
    }

    // =========================================================
    // API 3.4.1: Cập nhật Bài giảng (Admin)
    // =========================================================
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


    // =========================================================
    // API: Xóa Bài giảng
    // =========================================================
    @Override
    @Transactional
    public void deleteLesson(Long lessonId) {
        if (!lessonRepository.existsById(lessonId)) {
            throw new RuntimeException("Bài giảng không tồn tại");
        }
        // 1. DỌN DẸP DỮ LIỆU CON: Xóa toàn bộ tiến độ học của học sinh với bài này trước
        progressRepository.deleteAllByLessonId(lessonId);

        // 2. XÓA DỮ LIỆU CHA: Bây giờ mới an toàn để xóa bài giảng
        lessonRepository.deleteById(lessonId);
    }

    // =========================================================
    // API 3.5: Lấy cấu trúc Quiz của Khóa học (Admin)
    // =========================================================
    @Override
    public QuizDetailResponse getQuizByCourse(Long courseId) {
        org.example.goalinproject.entity.AffiliateQuiz quiz = quizRepository.findByCourseId(courseId)
                .orElseThrow(() -> new RuntimeException("Khóa học này chưa được cấu hình bài kiểm tra (Quiz)"));

        // 1. Lấy tất cả câu hỏi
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
    // API 3.7: Xem chi tiết & tiến độ bài giảng (Affiliate)
    // =========================================================
    @Override
    public List<LessonProgressResponse> getLessonProgressByCourse(Long courseId, Long userId) {
        List<AffiliateLesson> lessons = lessonRepository.findByCourseIdOrderByOrderIndexAsc(courseId);

        if (lessons.isEmpty()) {
            return Collections.emptyList();
        }

        List<Long> lessonIds = lessons.stream().map(l -> l.getId()).toList();

        List<AffiliateCourseProgress> progressList = progressRepository.findByUserIdAndLessonIdIn(userId, lessonIds);

        Map<Long, String> progressMap = progressList.stream()
                .collect(java.util.stream.Collectors.toMap(
                        p -> p.getLessonId(),
                        p -> p.getStatus()
                ));

        // 🔥 ĐÃ FIX: Truyền đầy đủ title, videoUrl, contentType, content
        return lessons.stream().map(lesson -> LessonProgressResponse.builder()
                .lessonId(lesson.getId())
                .title(lesson.getTitle())
                .videoUrl(lesson.getVideoUrl())
                .contentType(lesson.getContentType()) // 🔥 THÊM DÒNG NÀY
                .content(lesson.getContent())         // 🔥 THÊM DÒNG NÀY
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
        // Kiểm tra xem bài giảng có tồn tại không
        if (!lessonRepository.existsById(lessonId)) {
            throw new RuntimeException("Bài giảng không tồn tại!");
        }

        // Tìm tiến độ cũ (nếu có) hoặc tạo mới
        AffiliateCourseProgress progress =
                progressRepository.findByUserIdAndLessonId(userId, lessonId)
                        .orElseGet(() -> AffiliateCourseProgress.builder()
                                .userId(userId)
                                .lessonId(lessonId)
                                .build());

        // Nếu đã hoàn thành rồi thì không cần cập nhật lại để tránh ghi đè ngày giờ (completedAt)
        if ("COMPLETED".equals(progress.getStatus())) {
            return;
        }

        progress.setStatus("COMPLETED");
        progress.setCompletedAt(LocalDateTime.now());

        progressRepository.save(progress);
    }

    // =========================================================
    // API 3.9: Bắt đầu làm Quiz (Affiliate)
    // =========================================================
    @Override
    public org.example.goalinproject.lms.dto.response.QuizStartResponse startQuiz(Long courseId) {
        org.example.goalinproject.entity.AffiliateQuiz quiz = quizRepository.findByCourseId(courseId)
                .orElseThrow(() -> new RuntimeException("Khóa học chưa có bài kiểm tra"));

        // 1. Lấy tất cả câu hỏi
        java.util.List<org.example.goalinproject.entity.AffiliateQuizQuestion> questions =
                questionRepository.findByQuizId(quiz.getId());

        java.util.List<Long> questionIds = questions.stream().map(q -> q.getId()).toList();

        // 2. Lấy đáp án
        java.util.List<org.example.goalinproject.entity.AffiliateQuizOption> allOptions =
                optionRepository.findByQuestionIdIn(questionIds);

        // Gom nhóm đáp án (CHỈ LẤY ID VÀ CONTENT)
        java.util.Map<Long, java.util.List<org.example.goalinproject.lms.dto.response.QuizStartOptionResponse>> optionsMap =
                allOptions.stream()
                        .map(o -> org.example.goalinproject.lms.dto.response.QuizStartOptionResponse.builder()
                                .id(o.getId())
                                .content(o.getContent())
                                // BẢO MẬT: Giấu isCorrect
                                .build())
                        .collect(java.util.stream.Collectors.groupingBy(o -> {
                            // Cần mẹo nhỏ: Tìm lại question_id từ danh sách gốc vì DTO mới không lưu question_id
                            return allOptions.stream().filter(opt -> opt.getId().equals(o.getId())).findFirst().get().getQuestionId();
                        }));

        // 3. Lắp ráp dữ liệu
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

        org.example.goalinproject.entity.AffiliateQuiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new RuntimeException("Bài kiểm tra không tồn tại"));

        // 1. Lấy danh sách ID câu hỏi trong bài thi
        java.util.List<Long> questionIds = questionRepository.findByQuizId(quizId).stream()
                .map(q -> q.getId()).toList();

        long totalQuestions = questionIds.size();
        if (totalQuestions == 0) {
            throw new RuntimeException("Bài kiểm tra chưa có câu hỏi nào");
        }

        // 2. Lấy TẤT CẢ các đáp án đúng của bài thi này từ Database
        java.util.List<org.example.goalinproject.entity.AffiliateQuizOption> correctOptions =
                optionRepository.findByQuestionIdInAndIsCorrectTrue(questionIds);

        // Tạo Map [QuestionID -> CorrectOptionID] để dò điểm cho nhanh (O(1))
        java.util.Map<Long, Long> correctAnswersMap = correctOptions.stream()
                .collect(java.util.stream.Collectors.toMap(
                        org.example.goalinproject.entity.AffiliateQuizOption::getQuestionId,
                        org.example.goalinproject.entity.AffiliateQuizOption::getId
                ));

        // 3. Chấm điểm bài thi của User
        int correctCount = 0;
        for (org.example.goalinproject.lms.dto.request.SubmitQuizRequest.AnswerDto answer : request.getAnswers()) {
            Long userSelectedId = answer.getSelectedOptionId();
            Long actualCorrectId = correctAnswersMap.get(answer.getQuestionId());

            // Nếu User chọn trùng với Đáp án đúng trong DB
            if (actualCorrectId != null && actualCorrectId.equals(userSelectedId)) {
                correctCount++;
            }
        }

        // 4. Tính toán phần trăm điểm
        java.math.BigDecimal score = java.math.BigDecimal.valueOf(correctCount)
                .divide(java.math.BigDecimal.valueOf(totalQuestions), 4, java.math.RoundingMode.HALF_UP)
                .multiply(java.math.BigDecimal.valueOf(100));

        boolean isPassed = score.compareTo(java.math.BigDecimal.valueOf(quiz.getPassScore())) >= 0;

        // 5. Lưu kết quả thi vào Database
        org.example.goalinproject.entity.AffiliateQuizAttempt attempt = org.example.goalinproject.entity.AffiliateQuizAttempt.builder()
                .userId(userId)
                .quizId(quizId)
                .score(score)
                .isPassed(isPassed)
                .build();
        attemptRepository.save(attempt);

        // (Tùy chọn) Nếu ĐẬU, có thể kích hoạt cấp Mã giới thiệu hoặc Mở khóa tài khoản CRM ngay tại đây!
        if (isPassed) {
            // affiliateProfileService.unlockCrmAccess(userId);
        }

        return org.example.goalinproject.lms.dto.response.SubmitQuizResponse.builder()
                .score(score.setScale(2, java.math.RoundingMode.HALF_UP))
                .isPassed(isPassed)
                .build();
    }

    @Override
    @Transactional
    public void saveQuiz(Long courseId, SaveQuizRequest request) {

        AffiliateCourse course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Khóa học không tồn tại"));

        // 1. Tìm Quiz cũ, nếu chưa có thì tạo mới
        org.example.goalinproject.entity.AffiliateQuiz quiz = quizRepository.findByCourseId(courseId)
                .orElseGet(() -> org.example.goalinproject.entity.AffiliateQuiz.builder().courseId(courseId).build());

        quiz.setTitle("Bài kiểm tra: " + course.getTitle());
        quiz.setPassScore(request.getPassScore());
        quiz.setTimeLimitMinutes(request.getTimeLimitMinutes());
        quiz = quizRepository.save(quiz);

        // 2. Xóa sạch Câu hỏi và Đáp án cũ (Tránh rác DB)
        List<org.example.goalinproject.entity.AffiliateQuizQuestion> oldQuestions = questionRepository.findByQuizId(quiz.getId());
        if (!oldQuestions.isEmpty()) {
            List<Long> oldQuestionIds = oldQuestions.stream().map(q -> q.getId()).toList();
            optionRepository.deleteAllByQuestionIdIn(oldQuestionIds); // Phải tạo hàm này trong OptionRepository
            questionRepository.deleteAll(oldQuestions);
        }

        // 3. Insert Câu hỏi và Đáp án mới
        if (request.getQuestions() != null) {
            for (SaveQuizRequest.QuestionDto qDto : request.getQuestions()) {
                org.example.goalinproject.entity.AffiliateQuizQuestion question = org.example.goalinproject.entity.AffiliateQuizQuestion.builder()
                        .quizId(quiz.getId())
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

    // =========================================================
    // API CỦA TƯỜNG: Ping 10s lưu tiến độ học (Chống tua video)
    // =========================================================
    @Override
    @Transactional
    public void pingLessonProgress(Long lessonId, org.example.goalinproject.lms.dto.request.PingProgressRequest request, Long userId) {

        // 1. Tìm tiến độ cũ hoặc tạo mới
        org.example.goalinproject.entity.AffiliateCourseProgress progress =
                progressRepository.findByUserIdAndLessonId(userId, lessonId)
                        .orElseGet(() -> org.example.goalinproject.entity.AffiliateCourseProgress.builder()
                                .userId(userId)
                                .lessonId(lessonId)
                                .status("IN_PROGRESS")
                                .accumulatedSeconds(0) // Giá trị mặc định
                                .build());

        // 2. Nếu đã hoàn thành rồi thì bỏ qua để nhẹ Server
        if ("COMPLETED".equals(progress.getStatus())) {
            return;
        }

        // 3. Cộng dồn 10 giây mỗi lần Frontend gọi API
        int currentSeconds = progress.getAccumulatedSeconds() != null ? progress.getAccumulatedSeconds() : 0;
        progress.setAccumulatedSeconds(currentSeconds + 10);

        // 4. Kiểm tra xem đã xem đủ 90% thời lượng video chưa
        if (request.getTotalDurationInSeconds() != null && request.getTotalDurationInSeconds() > 0) {
            int requiredSeconds = (int) (request.getTotalDurationInSeconds() * 0.9);

            if (progress.getAccumulatedSeconds() >= requiredSeconds) {
                progress.setStatus("COMPLETED");
                progress.setCompletedAt(java.time.LocalDateTime.now());
            }
        }

        progressRepository.save(progress);
    }

    // =========================================================
    // API: LẤY DANH SÁCH KHÓA HỌC (Đã đồng bộ logic Khóa/Mở)
    // =========================================================
    @Override
    public List<AffiliateCourseListResponse> getCoursesForAffiliate(Long currentUserId) {
        AffiliateProfile profile = profileRepository.findByUserId(currentUserId);

        // 1. Lấy danh sách lộ trình (nếu có)
        List<AffiliatePathCourse> pathCourses = (profile != null && profile.getLearningPathId() != null)
                ? pathCourseRepository.findByPathIdOrderByOrderIndexAsc(profile.getLearningPathId())
                : Collections.emptyList();

        // 2. Tính toán "Tâm điểm khóa" (Locked Point)
        // Tìm ID của khóa học BẮT BUỘC đầu tiên trong lộ trình mà CTV CHƯA HOÀN THÀNH
        Long currentLockedFromCourseId = null;
        boolean hasFoundLock = false;

        for (AffiliatePathCourse pc : pathCourses) {
            if (pc.getIsMandatory() && !"COMPLETED".equals(checkCourseStatus(currentUserId, pc.getCourseId()))) {
                currentLockedFromCourseId = pc.getCourseId();
                hasFoundLock = true;
                break; // Chỉ quan tâm thằng đầu tiên bị kẹt
            }
        }

        // 3. Xử lý danh sách khóa học
        List<AffiliateCourse> allPublished = courseRepository.findAll().stream()
                .filter(c -> "PUBLISHED".equals(c.getStatus())).toList();

        List<AffiliateCourseListResponse> response = new ArrayList<>();

        for (AffiliateCourse course : allPublished) {
            boolean isUnlocked = true; // Mặc định mở (cho khóa ngoài lộ trình)

            // Nếu khóa này CÓ TRONG LỘ TRÌNH
            Optional<AffiliatePathCourse> inPath = pathCourses.stream()
                    .filter(pc -> pc.getCourseId().equals(course.getId())).findFirst();

            if (inPath.isPresent()) {
                // Nếu đã tìm thấy điểm kẹt, và khóa này nằm SAU khóa bị kẹt -> KHÓA
                if (hasFoundLock && inPath.get().getOrderIndex() > getOrderIndexOfCourse(pathCourses, currentLockedFromCourseId)) {
                    isUnlocked = false;
                }
            }

            // Tính % an toàn (0-100)
            int progressInt = calculateCourseProgressInternal(currentUserId, course.getId());
            int safeProgress = Math.max(0, Math.min(100, progressInt));

            response.add(AffiliateCourseListResponse.builder()
                    .id(course.getId())
                    .title(course.getTitle())
                    .thumbnailUrl(course.getThumbnailUrl())
                    .progress(safeProgress + "%")
                    .isUnlocked(isUnlocked)
                    .build());
        }
        return response;
    }

    // =========================================================
    // HÀM 2: THAY THẾ TÍNH % TIẾN ĐỘ KHÓA HỌC (ÉP VỀ 99%)
    // =========================================================
    private int calculateCourseProgressInternal(Long userId, Long courseId) {
        // Nếu đã qua bài Test và xem hết Video -> Trả thẳng 100%
        if (isCourseFullyCompleted(courseId, userId)) {
            return 100;
        }

        // Nếu chưa xong hẳn, tính phần trăm Video đã xem
        long totalLessons = lessonRepository.countByCourseId(courseId);
        if (totalLessons == 0) return 0;

        long completedLessons = progressRepository.countCompletedLessonsByCourse(userId, courseId);
        int progress = (int) ((completedLessons * 100) / totalLessons);

        // 🔥 CHỐT CHẶN UX CỰC QUAN TRỌNG:
        // Nếu đạt 100% bài giảng nhưng CHƯA LÀM QUIZ -> Ép phần trăm về 99%.
        // Giúp CTV hiểu là chưa xong khóa học và hệ thống sẽ không hiển thị nút "Hoàn thành".
        if (progress >= 100) {
            return 99;
        }

        return progress;
    }

    // =========================================================
    // HÀM HELPER HỖ TRỢ: Kiểm tra hoàn thành 100% (Xem hết + Pass Test)
    // =========================================================
    private boolean isCourseFullyCompleted(Long courseId, Long userId) {
        // 1. Check Bài giảng (Lessons)
        List<org.example.goalinproject.entity.AffiliateLesson> lessons = lessonRepository.findByCourseIdOrderByOrderIndexAsc(courseId);
        boolean allLessonsDone = true;

        if (!lessons.isEmpty()) {
            List<Long> lessonIds = lessons.stream().map(l -> l.getId()).toList();
            long completedCount = progressRepository.countByUserIdAndLessonIdInAndStatus(userId, lessonIds, "COMPLETED");
            allLessonsDone = (completedCount == lessons.size());
        }

        // 2. Check Bài Test (Quiz)
        boolean quizPassed = true;
        java.util.Optional<org.example.goalinproject.entity.AffiliateQuiz> quizOpt = quizRepository.findByCourseId(courseId);
        if (quizOpt.isPresent()) {
            quizPassed = attemptRepository.existsByUserIdAndQuizIdAndIsPassedTrue(userId, quizOpt.get().getId());
        }

        // Phải hoàn thành CẢ HAI mới tính là xong khóa học
        return allLessonsDone && quizPassed;
    }

    // =========================================================
    // HÀM HELPER HỖ TRỢ: Tính % UX
    // =========================================================
    private String calculateCourseProgress(Long courseId, Long userId) {
        List<org.example.goalinproject.entity.AffiliateLesson> lessons = lessonRepository.findByCourseIdOrderByOrderIndexAsc(courseId);
        if (lessons.isEmpty()) return "0%";

        List<Long> lessonIds = lessons.stream().map(l -> l.getId()).toList();
        long completedCount = progressRepository.countByUserIdAndLessonIdInAndStatus(userId, lessonIds, "COMPLETED");

        int percentage = (int) ((completedCount * 100.0) / lessons.size());
        return percentage + "%";
    }

    // =========================================================
    // API CỦA TƯỜNG (MODULE 5): Dashboard Cá nhân (All-in-One) - REAL DATA 100%
    // =========================================================
    @Override
    public AffiliateDashboardResponse getPersonalDashboard(Long userId) {

        // 1. Tính toán Tiến độ học tập tổng thể
        Map<String, Long> learningStats = progressRepository.getLearningProgressStats(userId);
        long totalLessons = learningStats.getOrDefault("total_lessons", 0L);
        long completedLessons = learningStats.getOrDefault("completed_lessons", 0L);

        String overallProgress = "0%";
        if (totalLessons > 0) {
            int percentage = (int) ((completedLessons * 100.0) / totalLessons);
            overallProgress = percentage + "%";
        }

        // 2. Lấy điểm thi cao nhất
        java.math.BigDecimal highestScore = java.math.BigDecimal.ZERO;
        java.util.Optional<org.example.goalinproject.entity.AffiliateQuizAttempt> bestAttempt =
                attemptRepository.findTopByUserIdOrderByScoreDesc(userId);
        if (bestAttempt.isPresent()) {
            highestScore = bestAttempt.get().getScore();
        }

        // 3. Lấy số liệu KPI & Rank thật
        java.math.BigDecimal currentKpi = java.math.BigDecimal.ZERO;
        String currentRank = "Chưa có hạng";

        java.util.Optional<org.example.goalinproject.entity.AffiliateKpiRecord> kpiOpt =
                kpiRecordRepository.findTopByUserIdOrderByIdDesc(userId);
        if (kpiOpt.isPresent() && kpiOpt.get().getCurrentValue() != null) {
            currentKpi = kpiOpt.get().getCurrentValue();
        }

        java.util.Optional<org.example.goalinproject.entity.AffiliateProfile> profileOpt =
                profileRepository.findById(userId);

        if (profileOpt.isPresent() && profileOpt.get().getRankId() != null) {
            java.util.Optional<org.example.goalinproject.entity.AffiliateRank> rankOpt =
                    rankRepository.findById(profileOpt.get().getRankId());
            if (rankOpt.isPresent()) {
                currentRank = rankOpt.get().getName();
            }
        }

        // ==========================================
        // 4. LẤY SỐ LIỆU KHÓA BẮT BUỘC & SỐ BÀI TEST ĐÃ ĐỖ
        // ==========================================
        int passedQuizzes = (int) attemptRepository.countByUserIdAndIsPassedTrue(userId);

        List<org.example.goalinproject.entity.AffiliateCourse> mandatoryCourses = courseRepository.findAllByOrderByOrderIndexAsc().stream()
                .filter(c -> c.getIsMandatory() != null && c.getIsMandatory())
                .toList();

        int totalMandatory = mandatoryCourses.size();
        int completedMandatory = 0;

        for (org.example.goalinproject.entity.AffiliateCourse course : mandatoryCourses) {
            // Tận dụng lại hàm Helper kiểm tra hoàn thành 100% đã viết ở Module 4
            if (isCourseFullyCompleted(course.getId(), userId)) {
                completedMandatory++;
            }
        }

        // 5. Lắp ráp và trả về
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
        // 1. Kiểm tra Lộ trình có tồn tại không
        if (!pathRepository.existsById(pathId)) {
            throw new RuntimeException("Lộ trình học tập không tồn tại!");
        }

        // 2. Kiểm tra Khóa học có tồn tại không
        if (!courseRepository.existsById(request.getCourseId())) {
            throw new RuntimeException("Khóa học không tồn tại!");
        }

        // 3. Tìm thứ tự (Order Index) tiếp theo để gắn vào
        Integer maxOrder = pathCourseRepository.findMaxOrderIndexByPathId(pathId);
        int nextOrder = (maxOrder == null) ? 1 : maxOrder + 1;

        // 4. Lưu vào bảng trung gian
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

        // 1. Xác định "Tâm điểm khóa" (Locked Point) tương tự như trên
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

        // 2. Duyệt để build DTO
        for (AffiliatePathCourse pc : pathCourses) {
            AffiliateCourse course = courseRepository.findById(pc.getCourseId()).orElse(null);
            if (course == null) continue;

            String courseStatus = checkCourseStatus(currentUserId, course.getId());

            // Logic khóa đồng bộ: Nếu nằm sau điểm kẹt -> Khóa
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
        progressPercent = Math.max(0, Math.min(100, progressPercent)); // An toàn %

        return MyLearningPathResponse.builder()
                .pathId(path.getId())
                .title(path.getTitle())
                .description(path.getDescription())
                .progressPercent(progressPercent)
                .courses(courseDtos)
                .build();
    }


    // =========================================================
    // HÀM PHỤ TRỢ: Lấy thứ tự của 1 khóa học trong lộ trình
    // (BẠN ĐẶT HÀM NÀY XUỐNG DƯỚI CÙNG HOẶC GẦN CÁC HÀM TRÊN NHÉ)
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
        // Tận dụng luôn hàm kiểm tra 100% (Đã check CẢ Video và CẢ Quiz)
        if (isCourseFullyCompleted(courseId, userId)) {
            return "COMPLETED";
        }

        // Nếu chưa xong hẳn, kiểm tra xem đã bắt đầu học (bấm vào xem video) chưa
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
        // Kiểm tra lộ trình có tồn tại không
        if (!pathRepository.existsById(pathId)) {
            throw new RuntimeException("Lộ trình không tồn tại");
        }

        // Lấy danh sách từ bảng trung gian
        List<AffiliatePathCourse> pathCourses = pathCourseRepository.findByPathIdOrderByOrderIndexAsc(pathId);

        // Map sang CourseResponse để trả về cho Frontend
        return pathCourses.stream()
                .map(pc -> {
                    AffiliateCourse course = courseRepository.findById(pc.getCourseId()).orElse(null);
                    if (course == null) return null;

                    return CourseResponse.builder()
                            .id(course.getId())
                            .title(course.getTitle())
                            // Mượn tạm field isMandatory để hiển thị cho FE biết khóa này trong lộ trình là Bắt buộc hay Tự chọn
                            .isMandatory(pc.getIsMandatory())
                            .description(course.getDescription())
                            .thumbnailUrl(course.getThumbnailUrl())
                            .status(course.getStatus())
                            .build();
                })
                .filter(java.util.Objects::nonNull) // Loại bỏ các khóa học bị null (nếu có lỗi DB)
                .toList();
    }


    // =========================================================
    // API ADMIN: LẤY DANH SÁCH CTV ĐỂ ĐIỀU PHỐI LỘ TRÌNH
    // =========================================================
    @Override
    public List<AffiliateProfileResponse> getAllAffiliatesWithPaths() {
        return profileRepository.findAll().stream()
                .map(profile -> {
                    // Lấy tên lộ trình hiện tại (nếu có)
                    String pathName = "Chưa gán";
                    if (profile.getLearningPathId() != null) {
                        pathName = pathRepository.findById(profile.getLearningPathId())
                                .map(AffiliateLearningPath::getTitle)
                                .orElse("Chưa gán");
                    }

                    return AffiliateProfileResponse.builder()
                            .userId(profile.getUserId())
                            .fullName(profile.getFullName())
                            .phone(profile.getPhone())
                            .currentPathId(profile.getLearningPathId())
                            .currentPathName(pathName)
                            .build();
                })
                .toList();
    }

    // =========================================================
    // API ADMIN: GÁN HOẶC GỠ LỘ TRÌNH CHO CTV
    // =========================================================
    @Override
    @Transactional
    public void assignPathToAffiliate(AssignPathRequest request) {
        AffiliateProfile profile = profileRepository.findByUserId(request.getUserId());
        if (profile == null) {
            throw new RuntimeException("Không tìm thấy hồ sơ CTV này!");
        }

        // Nếu truyền pathId xuống, kiểm tra xem Lộ trình đó có thật không
        if (request.getPathId() != null && !pathRepository.existsById(request.getPathId())) {
            throw new RuntimeException("Lộ trình học tập không tồn tại!");
        }

        // Cập nhật và lưu lại
        profile.setLearningPathId(request.getPathId());
        profileRepository.save(profile);
    }


    // =========================================================
    // API ADMIN: GÁN HOẶC GỠ LỘ TRÌNH HÀNG LOẠT
    // =========================================================
    @Override
    @Transactional
    public void bulkAssignPathToAffiliates(BulkAssignPathRequest request) {
        if (request.getUserIds() == null || request.getUserIds().isEmpty()) {
            throw new RuntimeException("Danh sách CTV trống!");
        }

        if (request.getPathId() != null && !pathRepository.existsById(request.getPathId())) {
            throw new RuntimeException("Lộ trình học tập không tồn tại!");
        }

        // Lấy toàn bộ Profile của danh sách User IDs truyền xuống
        List<AffiliateProfile> profiles = profileRepository.findAllByUserIdIn(request.getUserIds());

        for (AffiliateProfile profile : profiles) {
            profile.setLearningPathId(request.getPathId());
        }

        // Lưu hàng loạt (nhanh hơn rất nhiều so với lưu từng vòng lặp)
        profileRepository.saveAll(profiles);
    }


    // =========================================================
    // API ADMIN: XÓA KHÓA HỌC KHỎI LỘ TRÌNH
    // =========================================================
    @Override
    @Transactional
    public void removeCourseFromPath(Long pathId, Long courseId) {
        // Xóa khóa học khỏi bảng trung gian
        pathCourseRepository.deleteByPathIdAndCourseId(pathId, courseId);

        // (Tùy chọn) Tính lại order_index cho các khóa còn lại để không bị đứt quãng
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

        // Tìm vị trí của khóa học cần đổi
        int currentIndex = -1;
        for (int i = 0; i < pathCourses.size(); i++) {
            if (pathCourses.get(i).getCourseId().equals(courseId)) {
                currentIndex = i;
                break;
            }
        }

        if (currentIndex == -1) return; // Không tìm thấy

        int targetIndex = "UP".equalsIgnoreCase(direction) ? currentIndex - 1 : currentIndex + 1;

        // Kiểm tra xem vị trí đổi có hợp lệ không (không vượt quá giới hạn list)
        if (targetIndex >= 0 && targetIndex < pathCourses.size()) {
            AffiliatePathCourse currentItem = pathCourses.get(currentIndex);
            AffiliatePathCourse targetItem = pathCourses.get(targetIndex);

            // Swap order_index
            Integer tempOrder = currentItem.getOrderIndex();
            currentItem.setOrderIndex(targetItem.getOrderIndex());
            targetItem.setOrderIndex(tempOrder);

            // Lưu lại vào DB
            pathCourseRepository.saveAll(Arrays.asList(currentItem, targetItem));
        }
    }
}
