package org.example.goalinproject.coaching_group.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.coaching_group.dto.request.UpdateRefundRuleRequest;
import org.example.goalinproject.coaching_group.dto.response.RefundRuleResponse;
import org.example.goalinproject.coaching_group.service.AdminRefundRuleService;
import org.example.goalinproject.common.AuditlogService;
import org.example.goalinproject.entity.CoachingRefundRule;
import org.example.goalinproject.repository.CoachingRefundRuleRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdminRefundRuleServiceImpl implements AdminRefundRuleService {

    private final CoachingRefundRuleRepository refundRuleRepository;
    private final AuditlogService auditlogService;

    @Override
    public List<RefundRuleResponse> getAllRules() {
        return refundRuleRepository.findAll(Sort.by(Sort.Direction.ASC, "id")).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public RefundRuleResponse updateRule(Long id, UpdateRefundRuleRequest request, Long adminId) {
        CoachingRefundRule rule = refundRuleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy luật hoàn tiền này"));

        // Copy old state for audit log
        CoachingRefundRule oldRule = CoachingRefundRule.builder()
                .feePercentage(rule.getFeePercentage())
                .description(rule.getDescription())
                .build();

        rule.setFeePercentage(request.getFeePercentage());
        rule.setDescription(request.getDescription());
        rule = refundRuleRepository.save(rule);

        auditlogService.logAction(adminId, "UPDATE", "CoachingRefundRule", rule.getId(), oldRule, rule);
        log.info("Admin {} updated Refund Rule ID: {}", adminId, id);

        return mapToResponse(rule);
    }

    @Override
    @Transactional
    public Boolean toggleRuleStatus(Long id, Long adminId) {
        CoachingRefundRule rule = refundRuleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy luật hoàn tiền này"));

        Boolean oldStatus = rule.getIsActive();
        rule.setIsActive(!oldStatus);
        refundRuleRepository.save(rule);

        auditlogService.logAction(adminId, "TOGGLE_STATUS", "CoachingRefundRule", rule.getId(),
                "Active: " + oldStatus, "Active: " + rule.getIsActive());

        return rule.getIsActive();
    }

    private RefundRuleResponse mapToResponse(CoachingRefundRule rule) {
        return RefundRuleResponse.builder()
                .id(rule.getId())
                .ruleCode(rule.getRuleCode())
                .feePercentage(rule.getFeePercentage())
                .isActive(rule.getIsActive())
                .description(rule.getDescription())
                .updatedAt(rule.getUpdatedAt())
                .build();
    }
}
