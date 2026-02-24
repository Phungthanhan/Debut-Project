package org.example.goalinproject.class_service_management.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.class_service_management.dto.request.FeedbackAnswerReqeust;
import org.example.goalinproject.class_service_management.dto.request.FeedbackFormRequest;
import org.example.goalinproject.class_service_management.dto.request.FeedbackQuestionRequest;
import org.example.goalinproject.class_service_management.dto.request.SurveySubmitRequest;
import org.example.goalinproject.class_service_management.dto.response.PageResponse;
import org.example.goalinproject.class_service_management.enums.EClassType;
import org.example.goalinproject.class_service_management.service.FeedbackService;
import org.example.goalinproject.enrollment.enums.ParticipationStatus;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.interaction_feedback.enums.EnrollmentStatus;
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
    private final FeedbackFormRepository formRepository;
    private final FeedbackQuestionRepository questionRepository;
    private final ClassRepository classRepository;
    private final UserRepository userRepository;
    private final FeedbackResponseRepository feedbackResponseRepository;
    private final FeedbackAnswerRepository feedbackAnswerRepository;
    private final ClassParticipationRepository classParticipationRepository;
    private final StudentProfileRepository studentRepository;

    // --- FORM LOGIC ---
    @Override
    public PageResponse<FeedbackForm> getAllForms(int page, int size, String search, Boolean isActive, String appliesTo) {
        // Tạo PageRequest, sắp xếp theo ID giảm dần (mới nhất lên đầu)
        PageRequest pageable = PageRequest.of(page - 1, size, Sort.by("id").descending());

        // Xử lý Search: bọc dấu %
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

    // 15. Cập nhật câu hỏi (Logic mới bổ sung)
    @Override
    @Transactional
    public FeedbackFormQuestion updateQuestion(Long questionId, FeedbackQuestionRequest request) {
        FeedbackFormQuestion question = questionRepository.findById(questionId)
                .orElseThrow(() -> new RuntimeException("Câu hỏi không tồn tại"));

        question.setContent(request.getContent());
        question.setQuestionType(request.getQuestionType());
        question.setOptions(request.getOptions());
        question.setOrderIndex(request.getOrderIndex());
        question.setIsRequired(request.getIsRequired());
        return questionRepository.save(question);
    }

    // 16. Xóa câu hỏi (Logic mới bổ sung)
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

    // Nhớ import các class mới tạo
    @Override
    @Transactional
    public void submitSurvey(SurveySubmitRequest request) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy user"));

        StudentProfiles student = studentRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy hồ sơ sinh viên"));

        ClassEntity classEntity = classRepository.findById(request.getClassId())
                .orElseThrow(() -> new RuntimeException("Class not found"));

        // Kiểm tra tham gia
        var participation = classParticipationRepository.findByStudentIdAndClassId(student.getId(), request.getClassId())
                .orElseThrow(() -> new RuntimeException("Bạn chưa tham gia lớp học này"));

        if (participation.getStatus() != ParticipationStatus.COMPLETED) {
            throw new RuntimeException("Chỉ lớp học đã hoàn thành mới được đánh giá!");
        }

        // Lấy ID Form
        if (classEntity.getFeedbackFormId() == null) {
            throw new RuntimeException("Lớp học chưa có Form");
        }
        Long formId = classEntity.getFeedbackFormId();

        // 1. Lưu FeedbackResponse (Cha) dùng Raw ID
        FeedbackResponse response = FeedbackResponse.builder()
                .studentId(student.getId())
                .classId(classEntity.getId())
                .formId(formId)
                .instructorId(classEntity.getInstructorId() != null ? classEntity.getInstructorId() : null)
                .build();

        FeedbackResponse savedResponse = feedbackResponseRepository.save(response);

        // 2. Lưu Answers (Con) dùng ID của Cha
        List<FeedbackAnswer> answersToSave = request.getAnswers().stream().map(dto ->
                FeedbackAnswer.builder()
                        .feedbackResponseId(savedResponse.getId()) // [FIX] Dùng responseId thay vì object response
                        .questionId(dto.getQuestionId())
                        .answerValue(dto.getAnswerText()) // Kiểm tra tên trường trong Entity Answer (content/answerValue)
                        .build()
        ).collect(Collectors.toList());

        feedbackAnswerRepository.saveAll(answersToSave);

        // 3. Update trạng thái
        participation.setStatus(ParticipationStatus.RATED);
        classParticipationRepository.save(participation);
    }

    @Override
    public FeedbackResponse getSavedRating(Long classId) {
        // 1. Lấy thông tin Student từ User đang đăng nhập
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email).orElseThrow();
        StudentProfiles student = studentRepository.findByUserId(user.getId()).orElseThrow();

        // 2. Tìm bản ghi FeedbackResponse kèm theo danh sách answers (Lazy/Eager loading)
        return feedbackResponseRepository.findByStudentIdAndClassId(student.getId(), classId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đánh giá"));
    }
}
