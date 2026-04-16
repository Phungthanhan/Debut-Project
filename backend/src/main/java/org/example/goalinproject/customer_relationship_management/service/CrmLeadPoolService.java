package org.example.goalinproject.customer_relationship_management.service;

import org.example.goalinproject.customer_relationship_management.dto.request.ImportConfirmRequest;
import org.example.goalinproject.customer_relationship_management.dto.request.LeadSearchRequest;
import org.example.goalinproject.customer_relationship_management.dto.response.ImportAnalyzeResponse;
import org.example.goalinproject.customer_relationship_management.dto.response.ImportResultResponse;
import org.example.goalinproject.customer_relationship_management.dto.response.LeadListResponse;
import org.example.goalinproject.customer_relationship_management.dto.response.PipelinePoolSummaryResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

public interface CrmLeadPoolService {
    Page<LeadListResponse> getUnassignedLeads(LeadSearchRequest request, Pageable pageable);
    void claimBulkLeads(List<Long> leadIds, Long saleId);
    void claimLead(Long leadId, Long saleId);
    void releaseLead(Long leadId, Long saleId);
    void assignBulkLeads(List<Long> leadIds, Long assigneeId);
    int distributeLeadsAuto(Long pipelineId);
    int revokeOverdueLeads();
    public ImportResultResponse importLeadsFromExcel(MultipartFile file, Long pipelineId, String utmSource, String duplicateHandle);
    List<PipelinePoolSummaryResponse> getPoolSummaries();
    ImportAnalyzeResponse analyzeExcelFile(MultipartFile file);
    void confirmImport(ImportConfirmRequest request);
    void moveLeadsToAnotherPipeline(List<Long> leadIds, Long newPipelineId, Long managerId);
    int revokeStaleLeads(int daysThreshold);
    void distributeManualLeads(List<Long> leadIds, Map<Long, Integer> distribution, Long managerId);
}
