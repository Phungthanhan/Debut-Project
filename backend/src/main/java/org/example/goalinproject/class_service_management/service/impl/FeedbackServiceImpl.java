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
    // Hàm kiểm tra chứa số
    private boolean containsNumber(String input) {
        if (input == null) return false;
        return input.matches(".*\\d.*");
    }

    // Hàm kiểm tra mã độc (XSS)
    private void validateNoXSS(String input, String fieldName) {
        if (input != null && (input.contains("<") || input.contains(">"))) {
            throw new RuntimeException(fieldName + " không được chứa ký tự đặc biệt (<, >) để chống mã độc!");
        }
    }
    private String sanitize(String input) {
        return input == null ? "" : input.replaceAll("[<>]", "").trim();
    }

    // --- FORM LOGIC ---
    @Override
    public PageResponse<FeedbackForm> getAllForms(int page, int size, String search, Boolean isActive, String appliesTo, String sortStr) {

        // 🌟 1. XỬ LÝ LOGIC SORTING TỪ FRONTEND GỬI LÊN
        String sortBy = "createdAt"; // Mặc định sort theo ngày tạo
        Sort.Direction sortDirection = Sort.Direction.DESC;

        if (sortStr != null && sortStr.contains(",")) {
            String[] sortParams = sortStr.split(",");
            sortBy = sortParams[0];
            if (sortParams.length > 1 && sortParams[1].equalsIgnoreCase("asc")) {
                sortDirection = Sort.Direction.ASC;
            }
        }

        // Tạo PageRequest với Sort động thay vì fix cứng "id"
        PageRequest pageable = PageRequest.of(page - 1, size, Sort.by(sortDirection, sortBy));

        // 🌟 2. CÁC LOGIC TÌM KIẾM CŨ GIỮ NGUYÊN
        if (search != null && !search.trim().isEmpty()) {
            search = "%" + search.trim().toLowerCase() + "%";
        } else {
            search = "%%"; // Mẹo: Dùng "%%" để lấy tất cả, tránh lỗi PostgreSQL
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
        String code = request.getCode() != null ? request.getCode().trim() : "";
        String name = request.getName() != null ? request.getName().trim() : "";

        if (code.isEmpty() || name.isEmpty()) {
            throw new RuntimeException("Mã và Tên Form không được để trống!");
        }
        validateNoXSS(code, "Mã Form");
        validateNoXSS(name, "Tên Form");

        // 🌟 2. KIỂM TRA SỐ (Chỉ áp dụng cho Tên Form)
        if (containsNumber(name)) {
            throw new RuntimeException("Tên Form chỉ được nhập chữ, không được chứa số!");
        }

        if (formRepository.existsByCode(code)) {
            throw new RuntimeException("Mã Form này đã tồn tại. Vui lòng chọn mã khác!");
        }

        FeedbackForm form = FeedbackForm.builder()
                .code(code)
                .name(name)
                .appliesTo(request.getAppliesTo())
                .version(request.getVersion() != null ? request.getVersion() : 1)
                .isActive(true)
                .isEvaluateInstructor(request.getIsEvaluateInstructor() != null ? request.getIsEvaluateInstructor() : false)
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
        String cleanName = sanitize(request.getName());

        if (cleanName.isEmpty()) {
            throw new RuntimeException("Tên Form không được để trống!");
        }

        form.setName(cleanName);
        form.setAppliesTo(request.getAppliesTo());

        if (request.getIsEvaluateInstructor() != null) {
            form.setIsEvaluateInstructor(request.getIsEvaluateInstructor());
        }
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
        if (!formRepository.existsById(formId)) throw new RuntimeException("Form không tồn tại");
        String content = request.getContent() != null ? request.getContent().trim() : "";
        if (content.isEmpty()) throw new RuntimeException("Nội dung câu hỏi không được để trống!");

        // 🌟 1. CHỈ KIỂM TRA MÃ ĐỘC (Không dùng containsNumber ở đây)
        validateNoXSS(content, "Nội dung câu hỏi");

        String cleanContent = sanitize(request.getContent());
        if (cleanContent.isEmpty()) throw new RuntimeException("Nội dung câu hỏi không được để trống!");

        // Đảm bảo Options là JSON hợp lệ nếu là trắc nghiệm
        if (("multiple_choice".equals(request.getQuestionType()) || "checkbox".equals(request.getQuestionType()))
                && (request.getOptions() == null || request.getOptions().isEmpty() || "null".equals(request.getOptions()))) {
            throw new RuntimeException("Câu hỏi trắc nghiệm phải có ít nhất 2 lựa chọn!");
        }

        FeedbackFormQuestion question = FeedbackFormQuestion.builder()
                .feedbackFormId(formId)
                .content(cleanContent)
                .questionType(request.getQuestionType())
                .orderIndex(request.getOrderIndex() != null ? request.getOrderIndex() : 1)
                .options(request.getOptions())
                .isRequired(request.getIsRequired() != null ? request.getIsRequired() : true)
                .build();
        return questionRepository.save(question);
    }

    @Override
    @Transactional
    public FeedbackFormQuestion updateQuestion(Long questionId, FeedbackQuestionRequest request) {
        FeedbackFormQuestion question = questionRepository.findById(questionId)
                .orElseThrow(() -> new RuntimeException("Câu hỏi không tồn tại"));
        String cleanContent = sanitize(request.getContent());
        if (cleanContent.isEmpty()) throw new RuntimeException("Nội dung câu hỏi không được để trống!");

        // Đảm bảo Options là JSON hợp lệ nếu là trắc nghiệm
        if (("multiple_choice".equals(request.getQuestionType()) || "checkbox".equals(request.getQuestionType()))
                && (request.getOptions() == null || request.getOptions().isEmpty() || "null".equals(request.getOptions()))) {
            throw new RuntimeException("Câu hỏi trắc nghiệm phải có ít nhất 2 lựa chọn!");
        }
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
                .isEvaluateInstructor(oldForm.getIsEvaluateInstructor())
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
