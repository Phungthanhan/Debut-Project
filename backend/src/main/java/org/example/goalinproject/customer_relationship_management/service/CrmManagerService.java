package org.example.goalinproject.customer_relationship_management.service;

import org.example.goalinproject.customer_relationship_management.dto.request.*;
import org.example.goalinproject.customer_relationship_management.dto.response.*;
import org.example.goalinproject.entity.CrmRoleAutomationRule;
import org.example.goalinproject.entity.User;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

public interface CrmManagerService {
    List<StaffStatusResponse> getAllStaffStatus();

    // Thêm managerId để ghi Log
    void toggleStaffStatus(Long userId, Long managerId);
    void bulkToggleStaffStatus(Boolean isAutoReceive);

    // 🌟 Thêm hàm mới: Thay đổi sức chứa của Sale
    void updateStaffCapacity(Long userId, Integer newCapacity, Long managerId);

    // Thêm managerId để ghi Log
    void reassignLeads(List<Long> leadIds, Long newAssigneeId, Long managerId);

    // Đổi dòng này:
    List<KpiResponse> getKpisByPeriod(String periodType, String targetPeriod);
    Long createKpi(KpiCreateRequest request, Long managerId);

    // Thêm managerId để ghi Log
    void updateKpi(Long id, KpiUpdateRequest request, Long managerId);
    RevocationAnalyzeResponse analyzeRevocation(Long userId, java.util.Set<Long> newPipelineIds);
    void updateAllowedPipelines(Long userId, PipelineAssignRequest request, Long managerId);

    void importBulkKpis(KpiBulkCreateRequest request, Long managerId);
    void lockKpis(String periodType, String targetPeriod, Long managerId);
    void reviseKpi(Long id, KpiReviseRequest request, Long managerId);
    void approveKpiRevision(Long kpiId, Long saleId);
    void rejectKpiRevision(Long kpiId, Long saleId);
    void requestExportOtp(User manager);
    List<LostLeadExportResponse> verifyAndExportLostLeads(LocalDateTime startDate, LocalDateTime endDate, String otp, User manager);
    List<LostReasonStatResponse> getLostReasonStats(LocalDateTime startDate, LocalDateTime endDate);
    List<WonLeadExportResponse> exportWonLeadsForAudit(LocalDateTime startDate, LocalDateTime endDate, String otp, User user);
    PipelineStaffStatResponse getPipelineStaffStats(Long pipelineId);
    void cancelKpiRevision(Long kpiId, Long managerId);
    void requestAddSaleOtp(SaleInviteRequest request, Long adminId);
    void verifyAndCreateSaleProfile(SaleVerifyRequest request, Long adminId);
    List<LeadListResponse> getActiveLeadsForReassign(Long userId);
    void syncAllSalesCapacity();
    List<NoRoleUserResponse> getUsersWithoutCrmRole();
    void assignRoles(RoleAssignRequest request, Long adminId);
    List<NoRoleUserResponse> searchUsersWithoutCrmRole(String keyword);
    List<CrmRoleAutomationRule> getAutomationRules();
    void toggleAutomationRule(Long ruleId, Boolean isActive, Long adminId);
}