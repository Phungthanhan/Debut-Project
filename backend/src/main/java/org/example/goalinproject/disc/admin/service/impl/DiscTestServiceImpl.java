package org.example.goalinproject.disc.admin.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.disc.admin.dto.request.CreateDiscTestRequest;
import org.example.goalinproject.disc.admin.dto.request.UpdateDiscTestRequest;
import org.example.goalinproject.disc.admin.service.DiscTestService;
import org.example.goalinproject.entity.DiscOption;
import org.example.goalinproject.entity.DiscQuestion;
import org.example.goalinproject.entity.DiscScoringRule;
import org.example.goalinproject.entity.DiscTest;
import org.example.goalinproject.disc.enums.AccessLevel;
import org.example.goalinproject.disc.enums.DiscQuestionStatus;
import org.example.goalinproject.disc.enums.DiscTestStatus;
import org.example.goalinproject.common.exception.AppException;
import org.example.goalinproject.common.exception.ErrorCode;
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
public class DiscTestServiceImpl implements DiscTestService {

    private final DiscTestRepository discTestRepository;
    private final DiscQuestionRepository discQuestionRepository;
    private final DiscOptionRepository discOptionRepository;
    private final DiscScoringRuleRepository discScoringRuleRepository;

    @Override
    @Transactional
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
                .status(DiscTestStatus.draft)
                .isActive(true)
                .build();

        return discTestRepository.save(discTest);
    }

    @Override
    @Transactional
    public DiscTest updateTemplate(Long templateId, UpdateDiscTestRequest request) {
        DiscTest discTest = discTestRepository.findById(templateId)
                .orElseThrow(() -> new AppException(ErrorCode.DISC_TEST_NOT_FOUND));

        discTest.setTitle(request.getTitle());
        discTest.setDescription(request.getDescription());
        discTest.setTargetType(request.getTargetType());

        return discTestRepository.save(discTest);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> cloneTemplate(Long templateId) {
        // 1. Lấy Template gốc
        DiscTest oldTest = discTestRepository.findById(templateId)
                .orElseThrow(() -> new AppException(ErrorCode.DISC_TEST_NOT_FOUND));

        // 2. Tạo Template mới (Header)
        int newVersion = (oldTest.getVersion() == null ? 0 : oldTest.getVersion()) + 1;
        String newCode = oldTest.getCode() + "-v" + newVersion;

        DiscTest newTest = DiscTest.builder()
                .code(newCode)
                .title(oldTest.getTitle() + " (Copy v" + newVersion + ")")
                .description(oldTest.getDescription())
                .targetType(oldTest.getTargetType())
                .accessLevel(oldTest.getAccessLevel())
                .price(oldTest.getPrice())
                .version(newVersion)
                .parentTemplateId(oldTest.getId())
                .status(DiscTestStatus.draft)
                .isActive(true)
                .build();

        newTest = discTestRepository.save(newTest);

        // 3. Clone Questions & Options
        List<DiscQuestion> oldQuestions = discQuestionRepository.findAllByDiscTestIdOrderByOrderIndexAsc(oldTest.getId());

        for (DiscQuestion oldQ : oldQuestions) {
            if (oldQ.getStatus() == DiscQuestionStatus.disable) continue;

            DiscQuestion newQ = DiscQuestion.builder()
                    .discTest(newTest)
                    .content(oldQ.getContent())
                    .code(oldQ.getCode())
                    .orderIndex(oldQ.getOrderIndex())
                    .required(oldQ.getRequired())
                    .status(DiscQuestionStatus.active)
                    .build();

            newQ = discQuestionRepository.save(newQ);

            List<DiscOption> oldOptions = discOptionRepository.findAllByQuestionId(oldQ.getId());
            for (DiscOption oldOpt : oldOptions) {
                if (Boolean.TRUE.equals(oldOpt.getIsDeleted())) continue;

                DiscOption newOpt = DiscOption.builder()
                        .question(newQ)
                        .content(oldOpt.getContent())
                        .discFactor(oldOpt.getDiscFactor())
                        .weight(oldOpt.getWeight())
                        .isDeleted(false)
                        .build();
                discOptionRepository.save(newOpt);
            }
        }

        // 4. Clone Scoring Rules
        List<DiscScoringRule> oldRules = discScoringRuleRepository.findAllByDiscTestId(oldTest.getId());
        for (DiscScoringRule oldRule : oldRules) {
            DiscScoringRule newRule = DiscScoringRule.builder()
                    .discTest(newTest)
                    .version(newVersion)
                    .ruleConfig(oldRule.getRuleConfig())
                    .isActive(false)
                    .build();
            discScoringRuleRepository.save(newRule);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("oldTemplateId", oldTest.getId());
        result.put("newTemplateId", newTest.getId());
        result.put("version", newVersion);
        result.put("newCode", newCode);

        return result;
    }
}