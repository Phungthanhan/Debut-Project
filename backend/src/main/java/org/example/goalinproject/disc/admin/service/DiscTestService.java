package org.example.goalinproject.disc.admin.service;

import org.example.goalinproject.disc.admin.dto.request.*;
import org.example.goalinproject.disc.admin.dto.response.*;
import org.example.goalinproject.disc.enums.AccessLevel;
import org.example.goalinproject.disc.enums.DiscQuestionStatus;
import org.example.goalinproject.disc.enums.DiscTestStatus;
import org.example.goalinproject.disc.enums.ReportStatus;
import org.example.goalinproject.disc.test.dto.response.DiscReportListResponse;
import org.example.goalinproject.disc.test.dto.response.DiscTemplateResponse;
import org.example.goalinproject.entity.DiscTest;
import org.example.goalinproject.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

public interface DiscTestService {
    DiscTest createTemplate(Long currentUserId, CreateDiscTestRequest request);

    DiscTest updateTemplate(Long currentUserId,Long templateId, UpdateDiscTestRequest request);

    Map<String, Object> cloneTemplate(Long currentUserId, Long templateId, String newCode);

    void updateStatus(Long templateId, DiscTestStatus newStatus);

    Page<DiscTestResponse> getTemplates(int page, int limit, DiscTestStatus status, String keyword, AccessLevel accessLevel, Long filterByCreator);

    DiscTestDetailResponse getTemplateDetail(Long templateId);

    void updatePricing(Long templateId, UpdateDiscPricingRequest request);

    DiscTestPreviewResponse previewTemplate(Long templateId);

    // Thêm vào interface DiscTestService
    List<DiscQuestionResponse> getQuestionsByTemplateId(Long templateId);

    Map<String, Object> createQuestion(Long templateId, CreateDiscQuestionRequest request);

    void updateQuestion(Long questionId, UpdateDiscQuestionRequest request);

    void updateQuestionStatus(Long questionId, DiscQuestionStatus status);

    DiscImportResponse importQuestions(User user, Long templateId, MultipartFile file, String mode);

    Map<String, Object> createScoringRule(User user, Long templateId, CreateDiscScoringRuleRequest request);

    void activateScoringRule(User user, Long templateId, Long ruleId);
    void updateScoringRule(User user, Long templateId, Long ruleId, UpdateDiscScoringRuleRequest request);

    List<DiscScoringRuleResponse> getScoringRules(Long templateId);

    DiscTestStatsResponse getTemplateStats(Long templateId);

    Page<DiscTestAttemptResponse> filterAttempts(DiscAttemptFilterRequest request, Pageable pageable);

    DiscTestAttemptDetailResponse getAttemptDetail(Long attemptId);

    void unlockResult(Long attemptId, DiscUnlockResultRequest request);

    String getShareToken(Long templateId);

    String regenerateShareToken(Long templateId);

    void deleteQuestion(Long templateId, Long questionId);

    Page<DiscReportListResponse> getReports(String statusStr, String keyword, String fromDate, String toDate, int page, int size, Long currentUserId);
    // Thêm hàm này vào interface
    AdminDiscReportDetailResponse getReportDetail(Long reportId);

    void deleteTemplate(Long templateId);

    void updateReport(Long reportId, AdminUpdateReportRequest request, Long adminId);

    // Thêm hàm này
    void regenerateReport(Long reportId);

    List<DiscTemplateResponse> getInternalTemplates();

    void acquireLock(Long reportId, Long adminId);

    void releaseLock(Long reportId, Long adminId);

    void approveTemplate(Long templateId, ApprovalRequest request);

}
