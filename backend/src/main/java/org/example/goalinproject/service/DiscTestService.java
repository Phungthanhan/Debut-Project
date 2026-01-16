package org.example.goalinproject.service;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.dto.request.CreateDiscTestRequest;
import org.example.goalinproject.dto.request.UpdateDiscTestRequest;
import org.example.goalinproject.entity.DiscOption;
import org.example.goalinproject.entity.DiscQuestion;
import org.example.goalinproject.entity.DiscScoringRule;
import org.example.goalinproject.entity.DiscTest;
import org.example.goalinproject.enums.AccessLevel;
import org.example.goalinproject.enums.DiscQuestionStatus;
import org.example.goalinproject.enums.DiscTestStatus;
import org.example.goalinproject.exceptions.AppException;
import org.example.goalinproject.exceptions.ErrorCode;
import org.example.goalinproject.repository.DiscOptionRepository;
import org.example.goalinproject.repository.DiscQuestionRepository;
import org.example.goalinproject.repository.DiscScoringRuleRepository;
import org.example.goalinproject.repository.DiscTestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Service
@RequiredArgsConstructor
public class DiscTestService {

    private final DiscTestRepository discTestRepository;
    private final DiscQuestionRepository discQuestionRepository;
    private final DiscOptionRepository discOptionRepository;
    private final DiscScoringRuleRepository discScoringRuleRepository;

    public DiscTest createTemplate(CreateDiscTestRequest request) {
        // 1. Kiểm tra trùng Code
        if (discTestRepository.existsByCode(request.getCode())) {
            throw new AppException(ErrorCode.DISC_TEST_EXISTED);
        }

        // 2. Logic: Nếu FREE thì giá về 0
        BigDecimal finalPrice = request.getPrice();
        if (request.getAccessLevel() == AccessLevel.free) {
            finalPrice = BigDecimal.ZERO;
        }

        // 3. Map từ Request sang Entity
        DiscTest discTest = DiscTest.builder()
                .code(request.getCode())
                .title(request.getTitle())
                .description(request.getDescription())
                .targetType(request.getTargetType())
                .accessLevel(request.getAccessLevel())
                .price(finalPrice)
                .version(request.getVersion() != null ? request.getVersion() : 1)
                .status(DiscTestStatus.draft) // Mặc định là DRAFT
                .isActive(true)
                .build();

        return discTestRepository.save(discTest);
    }

    public DiscTest updateTemplate(Long templateId, UpdateDiscTestRequest request) {
        // 1. Tìm bài test trong DB
        DiscTest discTest = discTestRepository.findById(templateId)
                .orElseThrow(() -> new AppException(ErrorCode.DISC_TEST_NOT_FOUND));

        // 2. Cập nhật thông tin (Chỉ update metadata)
        discTest.setTitle(request.getTitle()); // Hoặc request.getTitle() nếu không dùng Record
        discTest.setDescription(request.getDescription());
        discTest.setTargetType(request.getTargetType());

        // Lưu ý: Lombok @Data sinh getter là getTitle(), getDescription()...
        // Nếu bạn dùng Java Record thì là .title(), .description()
        // Dưới đây là code chuẩn cho Class DTO + Lombok:
        discTest.setTitle(request.getTitle());
        discTest.setDescription(request.getDescription());
        discTest.setTargetType(request.getTargetType());

        // 3. Lưu xuống DB
        return discTestRepository.save(discTest);
    }

    @Transactional(rollbackFor = Exception.class) // Quan trọng: Đảm bảo toàn vẹn dữ liệu
    public Map<String, Object> cloneTemplate(Long templateId) {
        // 1. Lấy Template gốc
        DiscTest oldTest = discTestRepository.findById(templateId)
                .orElseThrow(() -> new AppException(ErrorCode.DISC_TEST_NOT_FOUND));

        // 2. Tạo Template mới (Header)
        int newVersion = (oldTest.getVersion() == null ? 0 : oldTest.getVersion()) + 1;

        // Tạo Code mới để tránh lỗi Unique Constraint (VD: DISC-01 -> DISC-01-v2)
        // Logic này đơn giản, thực tế bạn có thể check DB để gen code đẹp hơn
        String newCode = oldTest.getCode() + "-v" + newVersion;

        DiscTest newTest = DiscTest.builder()
                .code(newCode)
                .title(oldTest.getTitle() + " (Copy v" + newVersion + ")")
                .description(oldTest.getDescription())
                .targetType(oldTest.getTargetType())
                .accessLevel(oldTest.getAccessLevel())
                .price(oldTest.getPrice())
                .version(newVersion)
                .parentTemplateId(oldTest.getId()) // Link tới bản cha
                .status(DiscTestStatus.draft)      // Luôn là DRAFT khi clone
                .isActive(true)
                .build();

        newTest = discTestRepository.save(newTest);

        // 3. Clone Questions & Options (Deep Copy)
        List<DiscQuestion> oldQuestions = discQuestionRepository.findAllByDiscTestIdOrderByOrderIndexAsc(oldTest.getId());

        for (DiscQuestion oldQ : oldQuestions) {
            // 3.1. Bỏ qua các câu hỏi đã bị xóa mềm (nếu có logic soft delete)
            if (Boolean.TRUE.equals(oldQ.getStatus() == DiscQuestionStatus.disable)) continue;

            DiscQuestion newQ = DiscQuestion.builder()
                    .discTest(newTest) // Link tới bài test mới
                    .content(oldQ.getContent())
                    .code(oldQ.getCode())
                    .orderIndex(oldQ.getOrderIndex())
                    .required(oldQ.getRequired())
                    .status(DiscQuestionStatus.active)
                    .build();

            newQ = discQuestionRepository.save(newQ);

            // 3.2. Clone Options của câu hỏi đó
            List<DiscOption> oldOptions = discOptionRepository.findAllByQuestionId(oldQ.getId());
            for (DiscOption oldOpt : oldOptions) {
                // Check soft delete option (isDeleted)
                if (Boolean.TRUE.equals(oldOpt.getIsDeleted())) continue;

                DiscOption newOpt = DiscOption.builder()
                        .question(newQ) // Link tới câu hỏi mới
                        .content(oldOpt.getContent())
                        .discFactor(oldOpt.getDiscFactor())
                        .weight(oldOpt.getWeight())
                        .isDeleted(false)
                        .build();
                discOptionRepository.save(newOpt);
            }
        }

        // 4. Clone Scoring Rules (Nếu có)
        List<DiscScoringRule> oldRules = discScoringRuleRepository.findAllByDiscTestId(oldTest.getId());
        for (DiscScoringRule oldRule : oldRules) {
            DiscScoringRule newRule = DiscScoringRule.builder()
                    .discTest(newTest) // Link tới bài test mới
                    .version(newVersion)
                    .ruleConfig(oldRule.getRuleConfig()) // Copy JSONB config
                    .isActive(false) // Rule clone xong nên để inactive chờ review
                    .build();
            discScoringRuleRepository.save(newRule);
        }

        // 5. Chuẩn bị kết quả trả về
        Map<String, Object> result = new HashMap<>();
        result.put("oldTemplateId", oldTest.getId());
        result.put("newTemplateId", newTest.getId());
        result.put("version", newVersion);
        result.put("newCode", newCode);

        return result;
    }
}
