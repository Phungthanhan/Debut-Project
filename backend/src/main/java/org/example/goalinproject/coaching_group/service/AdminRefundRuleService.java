package org.example.goalinproject.coaching_group.service;

import org.example.goalinproject.coaching_group.dto.request.UpdateRefundRuleRequest;
import org.example.goalinproject.coaching_group.dto.response.RefundRuleResponse;
import java.util.List;

public interface AdminRefundRuleService {
    List<RefundRuleResponse> getAllRules();
    RefundRuleResponse updateRule(Long id, UpdateRefundRuleRequest request, Long adminId);
    Boolean toggleRuleStatus(Long id, Long adminId);
}
