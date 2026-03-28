package org.example.goalinproject.customer_relationship_management.service;

import org.example.goalinproject.customer_relationship_management.dto.request.*;
import org.example.goalinproject.customer_relationship_management.dto.response.*;
import org.example.goalinproject.entity.CrmActivity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface CrmLeadService {
    Page<LeadListResponse> searchLeads(LeadSearchRequest request, Pageable pageable);
    LeadDetailResponse getLeadDetail(Long id);
    Long createLead(LeadCreateRequest request);
    void updateLeadInfo(Long id, LeadUpdateRequest request);
    void updateLeadStage(Long id, Long stageId);
    void assignLead(Long id, Long assigneeId);
    void addActivity(Long leadId, ActivityCreateRequest request, Long userId);
    List<CrmActivity> getLeadActivities(Long leadId);
    void markAsWon(Long leadId);
    void markAsLost(Long leadId, LeadLostRequest request);
    void addTag(Long leadId, Long tagId);
    void removeTag(Long leadId, Long tagId);
    void createLeadFromSystemEvent(Long studentId, String configKey, String utmSource);
}
