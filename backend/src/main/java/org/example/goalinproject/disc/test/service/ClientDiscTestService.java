package org.example.goalinproject.disc.test.service;

import org.example.goalinproject.disc.admin.dto.response.SubmitTestResponse;
import org.example.goalinproject.disc.test.dto.request.AdminUpdateReportRequest;
import org.example.goalinproject.disc.test.dto.request.CreateSessionRequest;
import org.example.goalinproject.disc.test.dto.request.SyncDraftRequest;
import org.example.goalinproject.disc.test.dto.response.*;
import org.example.goalinproject.entity.DiscDetailedReport;
import org.springframework.data.domain.Page;

import java.util.List;

public interface ClientDiscTestService {
    List<DiscTemplateResponse> getAvailableTemplates();

    DiscTemplateDetailResponse getTemplateDetail(Long id);

    DiscSessionResponse createSession(Long userId, CreateSessionRequest request);

    DiscSessionResponse getSessionDetail(Long userId, Long sessionId);

    List<DiscQuestionResponse> getQuestionsBySession(Long userId, Long sessionId);

    void syncDraft(Long userId, Long sessionId, SyncDraftRequest request);

    SubmitTestResponse submitTest(Long userId, Long sessionId, SyncDraftRequest request);

    DiscSummaryResponse getSummary(Long userId);

    List<DiscHistoryResponse> getHistory(Long userId);

    DiscEntitlementResponse checkEntitlement(Long userId, Long resultId);

    DiscResultDetailResponse getResultDetail(Long userId, Long resultId);

    // THÊM DÒNG NÀY:
    byte[] getReportPdf(Long userId, Long resultId);

    void sendReportToEmail(Long userId, Long resultId);

    // Thêm vào AdminDiscTestService

    // Thêm method vào ClientDiscTestService
    DiscInviteInfoResponse validateInviteToken(String token);



}
