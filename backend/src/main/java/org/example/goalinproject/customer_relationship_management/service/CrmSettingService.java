package org.example.goalinproject.customer_relationship_management.service;

import org.example.goalinproject.customer_relationship_management.dto.SettingDto.*;
import org.example.goalinproject.customer_relationship_management.dto.response.LeadSourceResponse;

import java.util.List;
import java.util.Set;

public interface CrmSettingService {
    List<PipelineDto> getAllPipelines();
    Long createPipeline(PipelineDto request);
    void updatePipeline(Long id, PipelineDto request);
    void deletePipeline(Long id);

    List<StageDto> getStagesByPipeline(Long pipelineId);
    Long createStage(StageDto request);
    void updateStage(Long id, StageDto request);
    void deleteStage(Long id);

    List<LostReasonDto> getAllLostReasons();
    Long createLostReason(LostReasonDto request);
    void updateLostReason(Long id, LostReasonDto request);
    void deleteLostReason(Long id);
    void deletePipelineWithFallback(Long pipelineId, Long fallbackPipelineId);
    List<LeadSourceResponse> getActiveLeadSources();
}
