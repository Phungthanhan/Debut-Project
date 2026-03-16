package org.example.goalinproject.interaction_feedback.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.auth.security.SecurityUtils;
import org.example.goalinproject.class_service_management.dto.request.SurveySubmitRequest;
import org.example.goalinproject.class_service_management.dto.response.FeedbackDetailResponse;
import org.example.goalinproject.class_service_management.dto.response.FeedbackQuestionResponse;
import org.example.goalinproject.enrollment.enums.ParticipationStatus;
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
    // Thêm dòng này vào danh sách khai báo
    private final ClassParticipationRepository participationRepository;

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

        // 1. Ưu tiên lấy Form ID trực tiếp từ Lớp học (Public Class hoặc Workshop đã custom)
        Long formId = classEntity.getFeedbackFormId();

        // 2. FALLBACK: Nếu Lớp chưa có form, nhưng là Workshop, thì lấy Form mặc định của Workshop Proposal
        if (formId == null && classEntity.getWorkshopProposalId() != null) {
            WorkshopProposal workshop = workshopRepository.findById(classEntity.getWorkshopProposalId()).orElse(null);
            if (workshop != null && workshop.getFeedbackForm() != null) {
                formId = workshop.getFeedbackForm().getId(); // Tuỳ vào Entity của bạn, có thể là getFeedbackForm().getId()
            }
        }

        if (formId == null) {
            throw new RuntimeException("Lớp học (và Workshop) này chưa được cài đặt Form đánh giá!");
        }

        // 3. Lấy danh sách câu hỏi
        List<FeedbackFormQuestion> questions = questionRepository.findByFeedbackFormIdOrderByOrderIndexAsc(formId);

        // NẾU FORM TRỐNG -> Báo lỗi rõ ràng ra màn hình
        if (questions == null || questions.isEmpty()) {
            throw new RuntimeException("Form đánh giá (ID: " + formId + ") hiện chưa có câu hỏi nào. Vui lòng thêm câu hỏi trong hệ thống Admin!");
        }

        return questions.stream().map(q ->
                FeedbackQuestionResponse.builder()
                        .id(q.getId())
                        .content(q.getContent())
                        .type(q.getQuestionType())
                        .isRequired(q.getIsRequired())
                        .options(q.getOptions())
                        .build()
        ).collect(Collectors.toList());
    }

    // =================================================================
    // 2. GỬI ĐÁNH GIÁ (Xử lý không có cột rating)
    // =================================================================
    @Override
    @Transactional
    public void submitSurvey(SurveySubmitRequest request) {
        // 1. Lấy thông tin User hiện tại đang đăng nhập
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User currentUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found: " + email));

        StudentProfiles student = studentRepository.findByUserId(currentUser.getId())
                .orElseThrow(() -> new RuntimeException("Profile not found"));

        Optional<FeedbackResponse> existing = feedbackResponseRepository
                .findByStudentIdAndClassId(currentUser.getId(), request.getClassId()); // Đổi thành currentUser.getId()

        if (existing.isPresent()) {
            throw new RuntimeException("Bạn đã gửi đánh giá cho lớp học này rồi.");
        }

        ClassEntity classEntity = classRepository.findById(request.getClassId())
                .orElseThrow(() -> new RuntimeException("Lớp học không tồn tại"));

        // 2. Tạo bản ghi Feedback Response
        FeedbackResponse response = new FeedbackResponse();

        // 🛠️ QUAN TRỌNG: Gán ID của bảng User, không phải bảng Profile
        response.setStudentId(currentUser.getId());

        response.setClassId(classEntity.getId());
        response.setInstructorId(classEntity.getInstructorId());

        Long formId = classEntity.getFeedbackFormId();
        if (formId == null && classEntity.getWorkshopProposalId() != null) {
            WorkshopProposal workshop = workshopRepository.findById(classEntity.getWorkshopProposalId()).orElse(null);
            if (workshop != null && workshop.getFeedbackForm() != null) {
                formId = workshop.getFeedbackForm().getId();
            }
        }
        response.setFormId(formId);
        response.setCreatedAt(LocalDateTime.now());

        FeedbackResponse savedResponse = feedbackResponseRepository.save(response);

        // 3. Lưu chi tiết câu trả lời
        List<FeedbackAnswer> answers = request.getAnswers().stream().map(item -> {
            FeedbackAnswer ans = new FeedbackAnswer();
            ans.setFeedbackResponseId(savedResponse.getId());
            ans.setQuestionId(item.getQuestionId());

            if (item.getAnswerRating() != null && item.getAnswerRating() > 0) {
                ans.setRating(item.getAnswerRating());
            } else {
                ans.setAnswerValue(item.getAnswerText());
            }

            return ans;
        }).collect(Collectors.toList());

        feedbackAnswerRepository.saveAll(answers);
        Optional<ClassParticipation> participationOpt = participationRepository
                .findByStudentIdAndClassId(student.getId(), request.getClassId());

        if (participationOpt.isPresent()) {
            ClassParticipation participation = participationOpt.get();
            // Đổi trạng thái sang RATED (Tùy thuộc Enum của bạn tên là gì, có thể là ParticipationStatus.RATED)
            participation.setStatus(ParticipationStatus.RATED);
            participationRepository.save(participation);
        }
    }

    // =================================================================
    // 3. XEM LẠI ĐÁNH GIÁ (Convert ngược từ Text sang Rating)
    // ======================================   ===========================
    @Override
    public FeedbackDetailResponse getSavedRating(Long classId) {
        // 1. Lấy thông tin User hiện tại đang đăng nhập
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User currentUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found: " + email));

        StudentProfiles student = studentRepository.findByUserId(currentUser.getId())
                .orElseThrow(() -> new RuntimeException("Profile not found"));

        // 2. 🛠️ SỬA LỖI: Tìm bản ghi FeedbackResponse bằng User ID (currentUser.getId())
        FeedbackResponse response = feedbackResponseRepository
                .findByStudentIdAndClassId(currentUser.getId(), classId)
                .orElseThrow(() -> new RuntimeException("Chưa có đánh giá nào"));

        List<FeedbackAnswer> rawAnswers = feedbackAnswerRepository.findByFeedbackResponseId(response.getId());

        // 3. 🛠️ SỬA LỖI: Map dữ liệu chính xác từ cột rating và answer_value
        List<FeedbackDetailResponse.AnswerDTO> answerDTOs = rawAnswers.stream().map(ans -> {

            // Đọc thẳng từ cột Rating thay vì cố gắng Parse từ cột Text
            Double ratingVal = (ans.getRating() != null) ? ans.getRating() : 0.0;
            String val = ans.getAnswerValue();

            return FeedbackDetailResponse.AnswerDTO.builder()
                    .questionId(ans.getQuestionId())
                    .answerRating(ratingVal)
                    .answerValue(val)
                    .build();
        }).collect(Collectors.toList());

        // 4. Trả về kết quả cuối cùng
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
