package org.example.goalinproject.disc.admin.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.common.AuditlogService;
import org.example.goalinproject.disc.admin.dto.request.CreateHollandQuestionRequest;
import org.example.goalinproject.disc.admin.dto.request.UpdateHollandQuestionRequest;
import org.example.goalinproject.disc.admin.dto.response.HollandQuestionResponse;
import org.example.goalinproject.disc.admin.service.HollandAdminService;
import org.example.goalinproject.entity.HollandQuestion;
import org.example.goalinproject.repository.HollandQuestionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class HollandAdminServiceImpl implements HollandAdminService {

    private final HollandQuestionRepository hollandQuestionRepository;
    private final AuditlogService auditlogService;

    @Override
    @Transactional
    public HollandQuestionResponse createQuestion(Long currentUserId, CreateHollandQuestionRequest request) {

        // 1. Khởi tạo Entity
        HollandQuestion question = new HollandQuestion();
        question.setContent(request.getContent());
        question.setRiasecCategory(request.getRiasecCategory().toUpperCase()); // Format chuẩn
        question.setIsActive(true);
        question.setCreatedAt(Instant.now());

        // 2. Lưu vào Database
        HollandQuestion savedQuestion = hollandQuestionRepository.save(question);

        // 3. Ghi Audit Log (Giữ nguyên chuẩn bảo mật hệ thống của bạn)
        auditlogService.logAction(currentUserId, "CREATE_HOLLAND_QUESTION", "HollandQuestion", savedQuestion.getId(), null, savedQuestion);

        // 4. Map Entity sang DTO trả về
        return HollandQuestionResponse.builder()
                .id(savedQuestion.getId())
                .content(savedQuestion.getContent())
                .riasecCategory(savedQuestion.getRiasecCategory())
                .isActive(savedQuestion.getIsActive())
                .createdAt(savedQuestion.getCreatedAt())
                .build();
    }

    @Override
    @Transactional
    public HollandQuestionResponse updateQuestion(Long currentUserId, Long questionId, UpdateHollandQuestionRequest request) {

        // 1. Tìm câu hỏi trong DB
        HollandQuestion question = hollandQuestionRepository.findById(questionId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy câu hỏi Holland với ID: " + questionId));
        // Tùy chỉnh thành AppException(ErrorCode...) theo chuẩn project của bạn

        // Snapshot giá trị cũ để ghi log (Tùy chọn)
        String oldVal = String.format("Content: %s, Category: %s, Active: %s",
                question.getContent(), question.getRiasecCategory(), question.getIsActive());

        // 2. Cập nhật các trường có dữ liệu gửi lên (Partial Update)
        if (request.getContent() != null && !request.getContent().isBlank()) {
            question.setContent(request.getContent());
        }

        if (request.getRiasecCategory() != null && !request.getRiasecCategory().isBlank()) {
            question.setRiasecCategory(request.getRiasecCategory().toUpperCase());
        }

        if (request.getIsActive() != null) {
            question.setIsActive(request.getIsActive());
        }

        // 3. Lưu vào Database
        HollandQuestion updatedQuestion = hollandQuestionRepository.save(question);

        // 4. Ghi Audit Log
        auditlogService.logAction(currentUserId, "UPDATE_HOLLAND_QUESTION", "HollandQuestion", updatedQuestion.getId(), oldVal, updatedQuestion);

        // 5. Trả về DTO
        return HollandQuestionResponse.builder()
                .id(updatedQuestion.getId())
                .content(updatedQuestion.getContent())
                .riasecCategory(updatedQuestion.getRiasecCategory())
                .isActive(updatedQuestion.getIsActive())
                .createdAt(updatedQuestion.getCreatedAt())
                .build();
    }

    @Override
    public List<HollandQuestionResponse> getAllQuestions() {
        // 1. Lấy danh sách từ DB (đã sắp xếp)
        List<HollandQuestion> questions = hollandQuestionRepository.findAllByOrderByIdAsc();

        // 2. Map Entity -> DTO Response
        return questions.stream()
                .map(q -> HollandQuestionResponse.builder()
                        .id(q.getId())
                        .content(q.getContent())
                        .riasecCategory(q.getRiasecCategory())
                        .isActive(q.getIsActive())
                        .createdAt(q.getCreatedAt())
                        .build())
                .toList(); // Dùng .collect(Collectors.toList()) nếu dùng Java 11-15
    }
}
