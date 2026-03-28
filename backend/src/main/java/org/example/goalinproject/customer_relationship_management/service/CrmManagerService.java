package org.example.goalinproject.customer_relationship_management.service;

import org.example.goalinproject.customer_relationship_management.dto.request.*;
import org.example.goalinproject.customer_relationship_management.dto.response.*;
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
    void updateAllowedPipelines(Long userId, Set<Long> pipelineIds, Long managerId);

}