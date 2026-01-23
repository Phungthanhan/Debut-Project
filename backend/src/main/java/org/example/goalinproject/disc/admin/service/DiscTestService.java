package org.example.goalinproject.disc.admin.service;

import org.example.goalinproject.disc.admin.dto.request.*;
import org.example.goalinproject.disc.admin.dto.response.*;
import org.example.goalinproject.disc.enums.AccessLevel;
import org.example.goalinproject.disc.enums.DiscQuestionStatus;
import org.example.goalinproject.disc.enums.DiscTestStatus;
import org.example.goalinproject.entity.DiscTest;
import org.example.goalinproject.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

public interface DiscTestService {
    DiscTest createTemplate(CreateDiscTestRequest request);

    DiscTest updateTemplate(Long templateId, UpdateDiscTestRequest request);

    Map<String, Object> cloneTemplate(Long templateId);

    void updateStatus(Long templateId, DiscTestStatus newStatus);

    Page<DiscTestResponse> getTemplates(int page, int limit, DiscTestStatus status, String keyword, AccessLevel accessLevel);

    DiscTestDetailResponse getTemplateDetail(Long templateId);

    void updatePricing(Long templateId, UpdateDiscPricingRequest request);

    DiscTestPreviewResponse previewTemplate(Long templateId);

    Map<String, Object> createQuestion(Long templateId, CreateDiscQuestionRequest request);

    void updateQuestion(Long questionId, UpdateDiscQuestionRequest request);

    void updateQuestionStatus(Long questionId, DiscQuestionStatus status);

    Map<String, Object> createOption(Long questionId, CreateDiscOptionRequest request);

    void updateOption(Long optionId, UpdateDiscOptionRequest request);

    void deleteOption(Long optionId);

    DiscImportResponse importQuestions(User user, Long templateId, MultipartFile file);

    Map<String, Object> createScoringRule(User user, Long templateId, CreateDiscScoringRuleRequest request);

    void updateScoringRule(User user, Long ruleId, UpdateDiscScoringRuleRequest request);

    void activateScoringRule(User user, Long ruleId);

    List<DiscScoringRuleResponse> getScoringRules(Long templateId);

    DiscTestStatsResponse getTemplateStats(Long templateId);

    Page<DiscTestAttemptResponse> filterAttempts(DiscAttemptFilterRequest request, Pageable pageable);

    DiscTestAttemptDetailResponse getAttemptDetail(Long attemptId);

    void unlockResult(Long attemptId, DiscUnlockResultRequest request);

    String getShareToken(Long templateId);

    String regenerateShareToken(Long templateId);

}
