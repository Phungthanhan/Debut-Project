package org.example.goalinproject.customer_relationship_management.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.annotation.CurrentUser;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.customer_relationship_management.dto.request.*;
import org.example.goalinproject.customer_relationship_management.dto.response.*;
import org.example.goalinproject.customer_relationship_management.service.CrmManagerService;
import org.example.goalinproject.entity.User;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/crm/manager")
@RequiredArgsConstructor
public class CrmManagerController {

    private final CrmManagerService managerService;

    // --- QUẢN LÝ TRẠNG THÁI NHÂN SỰ ---
    @GetMapping("/staff")
    public ApiResponse<List<StaffStatusResponse>> getStaffStatus() {
        return ApiResponse.success(managerService.getAllStaffStatus());
    }

    @PatchMapping("/staff/{userId}/toggle-status")
    public ApiResponse<Void> toggleStaffStatus(@PathVariable Long userId, @CurrentUser User user) {
        managerService.toggleStaffStatus(userId, user.getId());
        return ApiResponse.success("Cập nhật trạng thái nhân sự thành công");
    }

    // 🌟 ĐÃ THÊM LẠI API ĐỔI SỨC CHỨA SALE
    @PatchMapping("/staff/{userId}/capacity")
    public ApiResponse<Void> updateStaffCapacity(@PathVariable Long userId, @RequestBody CapacityUpdateRequest request, @CurrentUser User user) {
        managerService.updateStaffCapacity(userId, request.getMaxLeadsCapacity(), user.getId());
        return ApiResponse.success("Cập nhật sức chứa thành công");
    }

    @PatchMapping("/staff/bulk-toggle")
    public ApiResponse<Void> bulkToggleStaffStatus(@RequestBody BulkToggleRequest request) {
        managerService.bulkToggleStaffStatus(request.getIsAutoReceive());
        return ApiResponse.success("Cập nhật trạng thái hàng loạt thành công");
    }

    // --- ĐIỀU PHỐI LEAD (CỨU NGUY) ---
    @PostMapping("/leads/reassign-bulk")
    public ApiResponse<Void> reassignLeadsBulk(@RequestBody ManagerReassignRequest request, @CurrentUser User user) {
        managerService.reassignLeads(request.getLeadIds(), request.getNewAssigneeId(), user.getId());
        return ApiResponse.success("Điều phối Lead thành công");
    }

    // 🌟 ĐÃ SỬA HARDCODE BẰNG @CurrentUser
    @PostMapping("/kpis")
    public ApiResponse<Long> createKpi(@RequestBody KpiCreateRequest request, @CurrentUser User user) {
        return ApiResponse.created(managerService.createKpi(request, user.getId()));
    }

    @PutMapping("/kpis/{id}")
    public ApiResponse<Void> updateKpi(@PathVariable Long id, @RequestBody KpiUpdateRequest request, @CurrentUser User user) {
        managerService.updateKpi(id, request, user.getId());
        return ApiResponse.success("Cập nhật KPI thành công");
    }

    @PatchMapping("/staff/{userId}/pipelines")
    public ApiResponse<Void> updateAllowedPipelines(@PathVariable Long userId, @RequestBody PipelineAssignRequest request, @CurrentUser User user) {
        managerService.updateAllowedPipelines(userId, request.getPipelineIds(), user.getId());
        return ApiResponse.success("Đã phân công luồng thành công");
    }

    // Đổi API GET KPI
    @GetMapping("/kpis")
    public ApiResponse<List<KpiResponse>> getKpisByPeriod(
            @RequestParam(defaultValue = "MONTH") String periodType,
            @RequestParam String targetPeriod) {
        return ApiResponse.success(managerService.getKpisByPeriod(periodType, targetPeriod));
    }
}