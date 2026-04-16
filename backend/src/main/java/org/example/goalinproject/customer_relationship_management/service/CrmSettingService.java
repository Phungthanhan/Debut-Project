package org.example.goalinproject.customer_relationship_management.service;

import org.example.goalinproject.customer_relationship_management.dto.SettingDto.*;
import org.example.goalinproject.customer_relationship_management.dto.response.AuditLogResponse;
import org.example.goalinproject.customer_relationship_management.dto.response.LeadSourceResponse;
import org.example.goalinproject.entity.CrmAuditLog;
import org.springframework.data.domain.Page;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

public interface CrmSettingService {
    List<PipelineDto> getAllPipelines();
    Long createPipeline(PipelineDto request, Long currentUserId);
    void updatePipeline(Long id, PipelineDto request, Long currentUserId);
    void deletePipeline(Long id);

    List<StageDto> getStagesByPipeline(Long pipelineId);
    Long createStage(StageDto request, Long currentUserId);
    void updateStage(Long id, StageDto request, Long currentUserId);
    void deleteStage(Long id, Long currentUserId);

    List<LostReasonDto> getAllLostReasons();
    Long createLostReason(LostReasonDto request);
    void updateLostReason(Long id, LostReasonDto request);
    void deleteLostReason(Long id);
    void deletePipelineWithFallback(Long pipelineId, Long fallbackPipelineId, Long currentUserId);
    List<LeadSourceResponse> getActiveLeadSources();
    long countLeadsInPipeline(Long pipelineId);
    // Import thêm: import java.time.LocalDateTime;

    Page<AuditLogResponse> getAuditLogs(String keyword, String actionType, LocalDateTime startDate, LocalDateTime endDate, int page, int size);
}
