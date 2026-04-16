package org.example.goalinproject.customer_relationship_management.service;

import org.example.goalinproject.customer_relationship_management.dto.request.*;
import org.example.goalinproject.customer_relationship_management.dto.response.*;
import org.example.goalinproject.entity.CrmActivity;
import org.example.goalinproject.entity.CrmTask;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface CrmLeadService {
    Page<LeadListResponse> searchLeads(LeadSearchRequest request, Pageable pageable);
    LeadDetailResponse getLeadDetail(Long id);
    Long createLead(LeadCreateRequest request);
    void updateLeadInfo(Long id, LeadUpdateRequest request);
    void updateLeadStage(Long leadId, Long newStageId, BigDecimal actualRevenue, String transactionCode, Long lostReasonId, Long modifierId);
    void assignLead(Long id, Long assigneeId);
    void addActivity(Long leadId, ActivityCreateRequest request, Long userId);
    List<CrmActivity> getLeadActivities(Long leadId);
    void markAsLost(Long leadId, LeadLostRequest request);
    void addTag(Long leadId, Long tagId);
    void removeTag(Long leadId, Long tagId);
    void createLeadFromSystemEvent(Long studentId, String configKey, String utmSource, Map<String, Object> additionalData);
    Long quickCaptureByInstructor(QuickCaptureRequest request, Long instructorId);
    void deleteLead(Long id);
    void updateActivity(Long activityId, ActivityUpdateRequest request, Long userId);
    void deleteActivity(Long activityId, Long userId);
    int bulkUpdateStage(BulkStageUpdateRequest request, Long userId);
    SaleKpiResponse getCurrentMonthKpi(Long userId);
    List<CrmTask> findByLeadIdOrderByDueDateDesc(Long leadId);
    // Sửa lại hàm markAsWon
    void markAsWon(Long leadId, LeadWonRequest request, Long modifierId);
}

