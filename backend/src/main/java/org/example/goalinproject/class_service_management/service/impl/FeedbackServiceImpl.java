package org.example.goalinproject.class_service_management.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.class_service_management.dto.request.FeedbackFormRequest;
import org.example.goalinproject.class_service_management.dto.request.FeedbackQuestionRequest;
import org.example.goalinproject.class_service_management.dto.request.SurveySubmitRequest;
import org.example.goalinproject.class_service_management.dto.response.FeedbackDashboardResponse;
import org.example.goalinproject.class_service_management.dto.response.PageResponse;
import org.example.goalinproject.class_service_management.service.FeedbackService;
import org.example.goalinproject.enrollment.enums.ParticipationStatus;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FeedbackServiceImpl implements FeedbackService {
    private final CoachingSessionRepository coachingRepo;
    private final FeedbackFormRepository formRepository;
    private final FeedbackQuestionRepository questionRepository;
    private final ClassRepository classRepository;
    private final UserRepository userRepository;
    private final FeedbackResponseRepository feedbackResponseRepository;
    private final FeedbackAnswerRepository feedbackAnswerRepository;
    private final ClassParticipationRepository classParticipationRepository;
    private final StudentProfileRepository studentRepository;

    // 🔥 HÀM KIỂM TRA BẢO VỆ DỮ LIỆU LỊCH SỬ
    private void checkFormUsage(Long formId) {
        boolean hasResponses = feedbackResponseRepository.existsByFormId(formId);
        if (hasResponses) {
            throw new RuntimeException("constraint_violation: Form này đã có học viên nộp bài, không thể chỉnh sửa để bảo toàn dữ liệu lịch sử.");
        }
    }

    // --- FORM LOGIC ---
    @Override
    public PageResponse<FeedbackForm> getAllForms(int page, int size, String search, Boolean isActive, String appliesTo) {
        PageRequest pageable = PageRequest.of(page - 1, size, Sort.by("id").descending());

        if (search != null && !search.isEmpty()) {
            search = "%" + search.toLowerCase() + "%";
        } else {
            search = "";
        }

        if (appliesTo == null) appliesTo = "";

        Page<FeedbackForm> pageData = formRepository.findWithFilters(search, isActive, appliesTo, pageable);

        return PageResponse.<FeedbackForm>builder()
                .content(pageData.getContent())
                .pageNo(page)
                .pageSize(size)
                .totalElements(pageData.getTotalElements())
                .totalPages(pageData.getTotalPages())
                .build();
    }

    @Override
    @Transactional
    public FeedbackForm createForm(FeedbackFormRequest request) {
        FeedbackForm form = FeedbackForm.builder()
                .code(request.getCode())
                .name(request.getName())
                .appliesTo(request.getAppliesTo())
                .version(request.getVersion() != null ? request.getVersion() : 1)
                .isActive(true)
                .build();
        return formRepository.save(form);
    }

    @Override
    public FeedbackForm getFormDetail(Long id) {
        return formRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Form feedback không tồn tại"));
    }

    @Override
    @Transactional
    public FeedbackForm updateForm(Long id, FeedbackFormRequest request) {
        FeedbackForm form = getFormDetail(id);
        form.setName(request.getName());
        form.setAppliesTo(request.getAppliesTo());
        return formRepository.save(form);
    }

    @Override
    @Transactional
    public void publishForm(Long id) {
        FeedbackForm form = getFormDetail(id);
        form.setIsActive(true);
        formRepository.save(form);
    }

    @Override
    @Transactional
    public void archiveForm(Long id) {
        FeedbackForm form = getFormDetail(id);
        form.setIsActive(false);
        formRepository.save(form);
    }

    // --- QUESTION LOGIC ---
    @Override
    public List<FeedbackFormQuestion> getQuestionsByForm(Long formId, Integer version) {
        return questionRepository.findByFeedbackFormIdOrderByOrderIndexAsc(formId);
    }

    @Override
    @Transactional
    public FeedbackFormQuestion addQuestion(Long formId, FeedbackQuestionRequest request) {
        checkFormUsage(formId); // 🔥 CHẶN THÊM NẾU FORM ĐÃ ĐƯỢC SỬ DỤNG

        if (!formRepository.existsById(formId)) {
            throw new RuntimeException("Form không tồn tại");
        }
        FeedbackFormQuestion question = FeedbackFormQuestion.builder()
                .feedbackFormId(formId)
                .content(request.getContent())
                .questionType(request.getQuestionType())
                .orderIndex(request.getOrderIndex())
                .options(request.getOptions())
                .build();
        return questionRepository.save(question);
    }

    @Override
    @Transactional
    public FeedbackFormQuestion updateQuestion(Long questionId, FeedbackQuestionRequest request) {
        FeedbackFormQuestion question = questionRepository.findById(questionId)
                .orElseThrow(() -> new RuntimeException("Câu hỏi không tồn tại"));

        checkFormUsage(question.getFeedbackFormId()); // 🔥 CHẶN SỬA NẾU FORM ĐÃ ĐƯỢC SỬ DỤNG

        question.setContent(request.getContent());
        question.setQuestionType(request.getQuestionType());
        question.setOptions(request.getOptions());
        question.setOrderIndex(request.getOrderIndex());
        question.setIsRequired(request.getIsRequired());
        return questionRepository.save(question);
    }

    @Override
    @Transactional
    public void deleteQuestion(Long questionId) {
        if (!questionRepository.existsById(questionId)) {
            throw new RuntimeException("Câu hỏi không tồn tại");
        }
        questionRepository.deleteById(questionId);
    }

    @Override
    public List<FeedbackFormQuestion> getQuestionsByClassId(Long classId) {
        ClassEntity classEntity = classRepository.findById(classId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy lớp học: " + classId));

        if (classEntity.getFeedbackFormId() == null) {
            return new ArrayList<>();
        }

        Long formId = classEntity.getFeedbackFormId();
        return getQuestionsByForm(formId, null);
    }

    @Override
    @Transactional
    public void submitSurvey(SurveySubmitRequest request) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("Không tìm thấy user"));

        StudentProfiles student = studentRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy hồ sơ sinh viên"));

        ClassEntity classEntity = classRepository.findById(request.getClassId())
                .orElseThrow(() -> new RuntimeException("Class not found"));

        var participation = classParticipationRepository.findByStudentIdAndClassId(student.getId(), request.getClassId())
                .orElseThrow(() -> new RuntimeException("Bạn chưa tham gia lớp học này"));

        if (participation.getStatus() != ParticipationStatus.COMPLETED) {
            throw new RuntimeException("Chỉ lớp học đã hoàn thành mới được đánh giá!");
        }

        if (classEntity.getFeedbackFormId() == null) {
            throw new RuntimeException("Lớp học chưa có Form");
        }
        Long formId = classEntity.getFeedbackFormId();

        FeedbackResponse response = FeedbackResponse.builder()
                .studentId(student.getId())
                .classId(classEntity.getId())
                .formId(formId)
                .instructorId(classEntity.getInstructorId() != null ? classEntity.getInstructorId() : null)
                .build();

        FeedbackResponse savedResponse = feedbackResponseRepository.save(response);

        List<FeedbackAnswer> answersToSave = request.getAnswers().stream().map(dto ->
                FeedbackAnswer.builder()
                        .feedbackResponseId(savedResponse.getId())
                        .questionId(dto.getQuestionId())
                        .answerValue(dto.getAnswerText())
                        .build()
        ).collect(Collectors.toList());

        feedbackAnswerRepository.saveAll(answersToSave);

        participation.setStatus(ParticipationStatus.RATED);
        classParticipationRepository.save(participation);
    }

    @Override
    public FeedbackResponse getSavedRating(Long classId) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email).orElseThrow();
        StudentProfiles student = studentRepository.findByUserId(user.getId()).orElseThrow();

        return feedbackResponseRepository.findByStudentIdAndClassId(student.getId(), classId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đánh giá"));
    }

    @Override
    @Transactional
    public FeedbackForm cloneForm(Long formId) {
        FeedbackForm oldForm = formRepository.findById(formId)
                .orElseThrow(() -> new RuntimeException("Form không tồn tại"));

        FeedbackForm newForm = FeedbackForm.builder()
                .code(oldForm.getCode() + "_COPY_" + System.currentTimeMillis())
                .name(oldForm.getName() + " (Bản sao)")
                .appliesTo(oldForm.getAppliesTo())
                .version(oldForm.getVersion() != null ? oldForm.getVersion() + 1 : 1)
                .isActive(false)
                .build();

        FeedbackForm savedNewForm = formRepository.save(newForm);

        List<FeedbackFormQuestion> oldQuestions = questionRepository.findByFeedbackFormIdOrderByOrderIndexAsc(formId);

        if (!oldQuestions.isEmpty()) {
            List<FeedbackFormQuestion> newQuestions = oldQuestions.stream().map(q ->
                    FeedbackFormQuestion.builder()
                            .feedbackFormId(savedNewForm.getId())
                            .content(q.getContent())
                            .questionType(q.getQuestionType())
                            .options(q.getOptions())
                            .orderIndex(q.getOrderIndex())
                            .isRequired(q.getIsRequired())
                            .build()
            ).collect(Collectors.toList());

            questionRepository.saveAll(newQuestions);
        }

        return savedNewForm;
    }

    // Nhớ import org.springframework.data.domain.PageRequest;

    @Override
    public FeedbackDashboardResponse getDashboardStats() {
        // 1. OVERVIEW (Tổng quan - Dữ liệu Thật)
        long totalFeedbacks = feedbackResponseRepository.count();
        long feedbacksThisMonth = feedbackResponseRepository.countFeedbacksThisMonth();

        // Lấy điểm trung bình từ DB và làm tròn 1 chữ số thập phân (VD: 4.8333 -> 4.8)
        double avgClassRating = Math.round(feedbackAnswerRepository.getAverageClassRating() * 10.0) / 10.0;
        double avgMentorRating = Math.round(feedbackAnswerRepository.getAverageMentorRating() * 10.0) / 10.0;

        FeedbackDashboardResponse.Overview overview = FeedbackDashboardResponse.Overview.builder()
                .totalFeedbacks(totalFeedbacks)
                .feedbacksThisMonth(feedbacksThisMonth)
                .avgClassRating(avgClassRating)
                .avgMentorRating(avgMentorRating)
                .build();

        // 2. RECENT FEEDBACKS (5 đánh giá mới nhất)
        List<FeedbackResponse> recentEntity = feedbackResponseRepository.findRecentResponses(PageRequest.of(0, 5));
        List<FeedbackDashboardResponse.RecentFeedback> recentList = recentEntity.stream().map(r -> {

            String studentName = studentRepository.findById(r.getStudentId())
                    .flatMap(s -> userRepository.findById(s.getUser().getId()))
                    .map(User::getFullName).orElse("Ẩn danh");

            String targetName;
            if ("COACHING".equalsIgnoreCase(r.getTargetType())) {
                targetName = coachingRepo.findById(r.getClassId()).map(CoachingSession::getTitle).orElse("Phiên Coaching");
            } else {
                targetName = classRepository.findById(r.getClassId()).map(ClassEntity::getTitle).orElse("Lớp học");
            }

            return FeedbackDashboardResponse.RecentFeedback.builder()
                    .id(r.getId())
                    .studentName(studentName)
                    .targetName(targetName)
                    .rating(5.0) // Tạm hiển thị 5 sao cho recent, hoặc bạn có thể join lấy sao thực tế sau
                    .date(r.getCreatedAt())
                    .build();
        }).collect(Collectors.toList());

        // 3. TOP CLASSES (Lấy 5 Lớp học/Coaching điểm cao nhất)
        List<Object[]> topClassData = feedbackResponseRepository.findTopClasses(PageRequest.of(0, 5));
        List<FeedbackDashboardResponse.TopItem> topClasses = topClassData.stream().map(obj -> {
            Long classId = ((Number) obj[0]).longValue();
            String targetType = (String) obj[1];
            long count = ((Number) obj[2]).longValue();
            double avg = Math.round(((Number) obj[3]).doubleValue() * 10.0) / 10.0;

            String name = "N/A";
            String typeName = "Khác";

            if ("COACHING".equalsIgnoreCase(targetType)) {
                name = coachingRepo.findById(classId).map(CoachingSession::getTitle).orElse("Phiên Coaching");
                typeName = "Coaching 1-1";
            } else {
                ClassEntity ce = classRepository.findById(classId).orElse(null);
                if (ce != null) {
                    name = ce.getTitle();
                    if (Long.valueOf(4).equals(ce.getClassTypeId())) typeName = "Group Coaching";
                    else if (ce.getWorkshopProposalId() != null) typeName = "Workshop";
                    else typeName = "Public Class";
                }
            }

            return FeedbackDashboardResponse.TopItem.builder()
                    .id(classId)
                    .name(name)
                    .type(typeName)
                    .totalFeedbacks(count)
                    .avgRating(avg)
                    .build();
        }).collect(Collectors.toList());

        // 4. TOP INSTRUCTORS (Lấy 5 Mentor điểm cao nhất)
        List<Object[]> topInstructorData = feedbackResponseRepository.findTopInstructors(PageRequest.of(0, 5));
        List<FeedbackDashboardResponse.TopItem> topInstructors = topInstructorData.stream().map(obj -> {
            Long mentorId = ((Number) obj[0]).longValue();
            long count = ((Number) obj[1]).longValue();
            double avg = Math.round(((Number) obj[2]).doubleValue() * 10.0) / 10.0;

            String name = userRepository.findById(mentorId).map(User::getFullName).orElse("Giảng viên / Mentor");

            return FeedbackDashboardResponse.TopItem.builder()
                    .id(mentorId)
                    .name(name)
                    .type("Mentor")
                    .totalFeedbacks(count)
                    .avgRating(avg)
                    .build();
        }).collect(Collectors.toList());

        return FeedbackDashboardResponse.builder()
                .overview(overview)
                .recentFeedbacks(recentList)
                .topClasses(topClasses)
                .topInstructors(topInstructors)
                .build();
    }
}
