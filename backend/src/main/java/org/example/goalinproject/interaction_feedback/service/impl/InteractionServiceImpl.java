package org.example.goalinproject.interaction_feedback.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.auth.security.SecurityUtils;
import org.example.goalinproject.class_service_management.dto.request.SurveySubmitRequest;
import org.example.goalinproject.class_service_management.dto.response.FeedbackDetailResponse;
import org.example.goalinproject.class_service_management.dto.response.FeedbackQuestionResponse;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.interaction_feedback.dto.request.RatingRequest;
import org.example.goalinproject.interaction_feedback.service.InteractionService;
import org.example.goalinproject.repository.*;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InteractionServiceImpl implements InteractionService {
    private final ClassRepository classRepository;
    private final StudentProfileRepository studentRepository;
    private final UserRepository userRepository;
    private final FeedbackResponseRepository feedbackResponseRepository;
    private final FeedbackAnswerRepository feedbackAnswerRepository;
    private final PaymentTransactionRepository transactionRepository;
    private final FeedbackQuestionRepository questionRepository;
    private final WorkshopProposalRepository workshopRepository;

    // Helper: Lấy User an toàn
    private StudentProfiles getCurrentStudent() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found: " + email));
        return studentRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Profile not found"));
    }

    // =================================================================
    // 1. LẤY CÂU HỎI (Class -> Workshop -> Form -> Questions)
    // =================================================================
    @Override
    public List<FeedbackQuestionResponse> getFeedbackQuestionsByClass(Long classId) {
        ClassEntity classEntity = classRepository.findById(classId)
                .orElseThrow(() -> new RuntimeException("Lớp học không tồn tại"));

        Long workshopId = classEntity.getServiceId();
        if (workshopId == null) {
            throw new RuntimeException("Lớp học này chưa được gán Workshop Proposal!");
        }

        if (!workshopRepository.existsById(workshopId)) {
            throw new RuntimeException("Workshop Proposal (ID: " + workshopId + ") không tồn tại!");
        }

        Long formId = classEntity.getFeedbackFormId();
        if (formId == null) {
            var workshop = workshopRepository.findById(workshopId).orElseThrow();
            formId = workshop.getFeedbackForm().getId();
            if (formId == null) {
                throw new RuntimeException("Lớp học (và Workshop) chưa có Feedback Form!");
            }
        }

        List<FeedbackFormQuestion> questions = questionRepository.findByFeedbackFormIdOrderByOrderIndexAsc(formId);

        // 4. Map sang DTO
        return questions.stream().map(q ->
                FeedbackQuestionResponse.builder()
                        .id(q.getId())
                        .content(q.getContent())
                        .type(q.getQuestionType()) // Kiểm tra xem DTO là String hay Enum để convert
                        .isRequired(q.getIsRequired()) // Đảm bảo Entity Question có trường này
                        .options(q.getOptions())       // Đảm bảo Entity Question có trường này
                        .build()
        ).collect(Collectors.toList());
    }

    // =================================================================
    // 2. GỬI ĐÁNH GIÁ (Xử lý không có cột rating)
    // =================================================================
    @Override
    @Transactional
    public void submitSurvey(SurveySubmitRequest request) {
        StudentProfiles student = getCurrentStudent();

        // Kiểm tra đã đánh giá chưa bằng hàm findBy... (vì bạn chưa có existsBy)
        Optional<FeedbackResponse> existing = feedbackResponseRepository
                .findByStudentIdAndClassId(student.getId(), request.getClassId());

        if (existing.isPresent()) {
            throw new RuntimeException("Bạn đã gửi đánh giá cho lớp học này rồi.");
        }

        ClassEntity classEntity = classRepository.findById(request.getClassId())
                .orElseThrow(() -> new RuntimeException("Lớp học không tồn tại"));

        // 1. Lưu Header (Feedback Response)
        FeedbackResponse response = new FeedbackResponse();
        response.setStudentId(student.getId());
        response.setClassId(classEntity.getId()); // Lưu Class ID
        // Nếu Entity có trường instructorId thì set luôn
        response.setInstructorId(classEntity.getWorkshopProposalId());
        response.setCreatedAt(LocalDateTime.now());

        FeedbackResponse savedResponse = feedbackResponseRepository.save(response);

        // 2. Lưu chi tiết câu trả lời
        List<FeedbackAnswer> answers = request.getAnswers().stream().map(item -> {
            FeedbackAnswer ans = new FeedbackAnswer();
            ans.setFeedbackResponseId(savedResponse.getId());

            if (item.getAnswerRating() != null && item.getAnswerRating() > 0) {
                ans.setRating(String.valueOf(item.getAnswerRating()));
            } else {
                ans.setAnswerValue(item.getAnswerText());
            }

            return ans;
        }).collect(Collectors.toList());

        feedbackAnswerRepository.saveAll(answers);
    }

    // =================================================================
    // 3. XEM LẠI ĐÁNH GIÁ (Convert ngược từ Text sang Rating)
    // =================================================================
    @Override
    public FeedbackDetailResponse getSavedRating(Long classId) {
        StudentProfiles student = getCurrentStudent();

        // 1. Tìm bản ghi FeedbackResponse
        FeedbackResponse response = feedbackResponseRepository
                .findByStudentIdAndClassId(student.getId(), classId) // Hoặc hàm find tương tự bạn có
                .orElseThrow(() -> new RuntimeException("Chưa có đánh giá nào"));

        List<FeedbackAnswer> rawAnswers = feedbackAnswerRepository.findByFeedbackResponseId(response.getId());

        List<FeedbackDetailResponse.AnswerDTO> answerDTOs = rawAnswers.stream().map(ans -> {
            Double ratingVal = 0.0;
            String val = ans.getAnswerValue();
            try {
                if (val != null) {
                    ratingVal = Double.parseDouble(val);
                }
            } catch (NumberFormatException e) {
                ratingVal = 0.0;
            }

            return FeedbackDetailResponse.AnswerDTO.builder()
                    .questionId(ans.getQuestionId())
                    .answerRating(ratingVal)
                    .answerValue(val)
                    .build();
        }).collect(Collectors.toList());

        // 3. Trả về kết quả cuối cùng
        return FeedbackDetailResponse.builder()
                .studentName(student.getFullName())
                .className(classId.toString())
                .answers(answerDTOs)
                .build();
    }

    // =================================================================
    // 4. LỊCH SỬ GIAO DỊCH (Dùng hàm repo bạn có sẵn)
    // =================================================================
    @Override
    public List<PaymentTransaction> getMyTransactions() {
        // Lấy User gốc từ SecurityContext (vì repo của bạn tìm theo User ID)
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email).orElseThrow();

        // ✅ Dùng chính xác hàm bạn đã có trong PaymentTransactionRepository
        return transactionRepository.findByStudentUserIdOrderByCreatedAtDesc(user.getId());
    }
}
