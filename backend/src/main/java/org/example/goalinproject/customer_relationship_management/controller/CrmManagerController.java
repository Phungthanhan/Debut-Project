package org.example.goalinproject.customer_relationship_management.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.annotation.CurrentUser;
import org.example.goalinproject.common.constant.CrmPermissions;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.customer_relationship_management.dto.request.*;
import org.example.goalinproject.customer_relationship_management.dto.response.*;
import org.example.goalinproject.customer_relationship_management.service.CrmManagerService;
import org.example.goalinproject.entity.CrmRoleAutomationRule;
import org.example.goalinproject.entity.User;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/crm/manager")
@RequiredArgsConstructor
public class CrmManagerController {

    private final CrmManagerService managerService;

    // --- QUẢN LÝ TRẠNG THÁI NHÂN SỰ ---
    @GetMapping("/staff")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_MANAGER_STAFF + "')")
    public ApiResponse<List<StaffStatusResponse>> getStaffStatus() {
        return ApiResponse.success(managerService.getAllStaffStatus());
    }

    @PatchMapping("/staff/{userId}/toggle-status")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_MANAGER_STAFF + "')")
    public ApiResponse<Void> toggleStaffStatus(@PathVariable Long userId, @CurrentUser User user) {
        managerService.toggleStaffStatus(userId, user.getId());
        return ApiResponse.success("Cập nhật trạng thái nhân sự thành công");
    }

    // 🌟 ĐÃ THÊM LẠI API ĐỔI SỨC CHỨA SALE
    @PatchMapping("/staff/{userId}/capacity")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_MANAGER_STAFF + "')")
    public ApiResponse<Void> updateStaffCapacity(@PathVariable Long userId, @RequestBody CapacityUpdateRequest request, @CurrentUser User user) {
        managerService.updateStaffCapacity(userId, request.getMaxLeadsCapacity(), user.getId());
        return ApiResponse.success("Cập nhật sức chứa thành công");
    }

    @PatchMapping("/staff/bulk-toggle")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_MANAGER_STAFF + "')")
    public ApiResponse<Void> bulkToggleStaffStatus(@RequestBody BulkToggleRequest request) {
        managerService.bulkToggleStaffStatus(request.getIsAutoReceive());
        return ApiResponse.success("Cập nhật trạng thái hàng loạt thành công");
    }

    // --- ĐIỀU PHỐI LEAD (CỨU NGUY) ---
    @PostMapping("/leads/reassign-bulk")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_MANAGER_STAFF + "')")
    public ApiResponse<Void> reassignLeadsBulk(@RequestBody ManagerReassignRequest request, @CurrentUser User user) {
        managerService.reassignLeads(request.getLeadIds(), request.getNewAssigneeId(), user.getId());
        return ApiResponse.success("Điều phối Lead thành công");
    }

    // 🌟 ĐÃ SỬA HARDCODE BẰNG @CurrentUser
    @PostMapping("/kpis")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_MANAGER_KPI + "')")
    public ApiResponse<Long> createKpi(@Valid @RequestBody KpiCreateRequest request, @CurrentUser User user) {
        return ApiResponse.created(managerService.createKpi(request, user.getId()));
    }

    @PutMapping("/kpis/{id}")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_MANAGER_KPI + "')")
    public ApiResponse<Void> updateKpi(@PathVariable Long id, @Valid @RequestBody KpiUpdateRequest request, @CurrentUser User user) {
        managerService.updateKpi(id, request, user.getId());
        return ApiResponse.success("Cập nhật KPI thành công");
    }

    // API 1: Bấm "Lưu" trên giao diện sẽ gọi cái này trước để kiểm tra xem có khách tồn đọng không
    @PostMapping("/staff/{userId}/analyze-revocation")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_MANAGER_STAFF + "')")
    public ApiResponse<RevocationAnalyzeResponse> analyzeRevocation(@PathVariable Long userId, @RequestBody PipelineAssignRequest request) {

        // 🌟 Bóc tách danh sách ID luồng từ List Object cấu hình mới
        java.util.Set<Long> newPipelineIds = request.getPipelines().stream()
                .map(PipelineAssignRequest.PipelineConfigDto::getPipelineId)
                .collect(java.util.stream.Collectors.toSet());

        return ApiResponse.success(managerService.analyzeRevocation(userId, newPipelineIds));
    }

    // API 2: Sau khi Sếp chốt Option (A, B, C), gọi cái này để thực thi
    @PatchMapping("/staff/{userId}/pipelines")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_MANAGER_STAFF + "')")
    public ApiResponse<Void> updateAllowedPipelines(@PathVariable Long userId, @RequestBody PipelineAssignRequest request, @CurrentUser User user) {
        managerService.updateAllowedPipelines(userId, request, user.getId());
        return ApiResponse.success("Đã phân công luồng và xử lý dữ liệu thành công");
    }

    // Đổi API GET KPI
    @GetMapping("/kpis")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_MANAGER_KPI + "')")
    public ApiResponse<List<KpiResponse>> getKpisByPeriod(
            @RequestParam(defaultValue = "MONTH") String periodType,
            @RequestParam String targetPeriod) {
        return ApiResponse.success(managerService.getKpisByPeriod(periodType, targetPeriod));
    }

    @PostMapping("/kpis/bulk")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_MANAGER_KPI + "')")
    public ApiResponse<Void> importBulkKpis(@Valid @RequestBody KpiBulkCreateRequest request, @CurrentUser User user) {
        managerService.importBulkKpis(request, user.getId());
        return ApiResponse.success("Đã nạp bản nháp KPI thành công");
    }

    @PatchMapping("/kpis/lock")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_MANAGER_KPI + "')")
    public ApiResponse<Void> lockKpis(@RequestParam String periodType, @RequestParam String targetPeriod, @CurrentUser User user) {
        managerService.lockKpis(periodType, targetPeriod, user.getId());
        return ApiResponse.success("Đã chốt và ban hành KPI thành công");
    }

    @PutMapping("/kpis/{id}/revise")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_MANAGER_KPI + "')")
    public ApiResponse<Void> reviseKpi(@PathVariable Long id, @Valid @RequestBody KpiReviseRequest request, @CurrentUser User user) {
        managerService.reviseKpi(id, request, user.getId());
        return ApiResponse.success("Đã điều chỉnh KPI thành công");
    }
    // Dành cho Sale (Nên đặt ở Controller dành riêng cho Sale, ví dụ CrmSaleController)
    @PatchMapping("/kpis/{id}/approve")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_MANAGER_KPI + "')")
    public ApiResponse<Void> approveKpiRevision(@PathVariable Long id, @CurrentUser User user) {
        managerService.approveKpiRevision(id, user.getId());
        return ApiResponse.success("Đã chấp nhận KPI mới.");
    }

    @PatchMapping("/kpis/{id}/reject")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_MANAGER_KPI + "')")
    public ApiResponse<Void> rejectKpiRevision(@PathVariable Long id, @CurrentUser User user) {
        managerService.rejectKpiRevision(id, user.getId());
        return ApiResponse.success("Đã từ chối KPI mới.");
    }

    // 1. API Gửi yêu cầu lấy mã OTP
    @PostMapping("/lost-leads/export/request-otp")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_REPORT_VIEW + "')")
    public ApiResponse<Void> requestExportOtp(@CurrentUser User user) {
        managerService.requestExportOtp(user);
        return ApiResponse.success("Mã xác nhận đã được gửi đến email của bạn.");
    }

    // 2. API Nhập mã OTP và tải Dữ liệu
    @GetMapping("/lost-leads/export/download")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_REPORT_VIEW + "')")
    public ApiResponse<List<LostLeadExportResponse>> exportLostLeads(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @RequestParam String otp,
            @CurrentUser User user) {

        List<LostLeadExportResponse> data = managerService.verifyAndExportLostLeads(startDate, endDate, otp, user);
        return ApiResponse.success(data);
    }

    @GetMapping("/lost-leads/stats")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_REPORT_VIEW + "')")
    public ApiResponse<List<LostReasonStatResponse>> getLostReasonStats(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        return ApiResponse.success(managerService.getLostReasonStats(startDate, endDate));
    }

    // =========================================================
    // 🌟 API ĐỐI SOÁT TÀI CHÍNH KẾ TOÁN (XUẤT KHÁCH WON)
    // =========================================================

    // (Bác có thể tái sử dụng lại API /lost-leads/export/request-otp để lấy mã,
    // vì bản chất nó đều sinh ra OTP với Purpose = EXPORT_EXCEL)

    @GetMapping("/won-leads/export/download")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_REPORT_VIEW + "')")
    public ApiResponse<List<WonLeadExportResponse>> exportWonLeads(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @RequestParam String otp,
            @CurrentUser User user) {

        // 🌟 SỬA DÒNG NÀY: Truyền otp và user xuống Service
        List<WonLeadExportResponse> data = managerService.exportWonLeadsForAudit(startDate, endDate, otp, user);
        return ApiResponse.success(data);
    }

    // =========================================================
    // 🌟 API XEM RADAR SỨC CHỨA CỦA 1 LUỒNG (DÀNH CHO SẾP)
    // =========================================================
    @GetMapping("/pipelines/{pipelineId}/staff-stats")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_MANAGER_STAFF + "')")
    public ApiResponse<PipelineStaffStatResponse> getPipelineStaffStats(@PathVariable Long pipelineId) {
        return ApiResponse.success(managerService.getPipelineStaffStats(pipelineId));
    }

    @PatchMapping("/kpis/{id}/cancel-revise")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_MANAGER_KPI + "')")
    public ApiResponse<Void> cancelKpiRevision(@PathVariable Long id, @CurrentUser User user) {
        managerService.cancelKpiRevision(id, user.getId());
        return ApiResponse.success("Đã thu hồi yêu cầu sửa KPI.");
    }

    @PostMapping("/staff/invite")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_MANAGER_STAFF + "')")
    public ApiResponse<Void> requestAddSaleOtp(@RequestBody SaleInviteRequest request, @CurrentUser User user) {
        managerService.requestAddSaleOtp(request, user.getId());
        return ApiResponse.success("Đã gửi mã xác nhận đến Email của nhân viên.");
    }

    @PostMapping("/staff/verify-add")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_MANAGER_STAFF + "')")
    public ApiResponse<Void> verifyAndAddSale(@RequestBody SaleVerifyRequest request, @CurrentUser User user) {
        managerService.verifyAndCreateSaleProfile(request, user.getId());
        return ApiResponse.success("Đã thêm nhân viên vào danh sách Sale CRM thành công!");
    }

    // API CHUYÊN DỤNG LẤY KHÁCH ĐỂ RÚT/CHUYỂN
    @GetMapping("/staff/{userId}/active-leads")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_MANAGER_STAFF + "')")
    public ApiResponse<List<LeadListResponse>> getActiveLeadsForReassign(@PathVariable Long userId) {
        return ApiResponse.success(managerService.getActiveLeadsForReassign(userId));
    }

    @PostMapping("/staff/sync-capacity")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_MANAGER_STAFF + "')")
    public ApiResponse<String> syncAllSalesCapacity() {
        managerService.syncAllSalesCapacity();
        return ApiResponse.success("✅ Đã tính toán và đồng bộ lại toàn bộ sức chứa thực tế cho Đội Sale!");
    }
    @GetMapping("/users/no-role")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_MANAGER_STAFF + "')")
    public ApiResponse<List<NoRoleUserResponse>> getUsersWithoutCrmRole() {
        return ApiResponse.success(managerService.getUsersWithoutCrmRole());
    }

    @PostMapping("/roles/assign")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_MANAGER_STAFF + "')")
    public ApiResponse<Void> assignRoles(@RequestBody RoleAssignRequest request, @CurrentUser User user) {
        managerService.assignRoles(request, user.getId());
        return ApiResponse.success("Cấp quyền thành công cho " + request.getUserIds().size() + " tài khoản.");
    }
    @GetMapping("/users/no-role/search")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_MANAGER_STAFF + "')")
    public ApiResponse<List<NoRoleUserResponse>> searchUsersWithoutCrmRole(@RequestParam String keyword) {
        return ApiResponse.success(managerService.searchUsersWithoutCrmRole(keyword));
    }

    @GetMapping("/roles/automation-rules")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_MANAGER_STAFF + "')")
    public ApiResponse<List<CrmRoleAutomationRule>> getAutomationRules() {
        return ApiResponse.success(managerService.getAutomationRules());
    }

    // Class Request nội bộ dùng tạm cho API toggle
    public static class ToggleRuleReq { public Long ruleId; public Boolean isActive; }

    @PostMapping("/roles/automation-rules/toggle")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_MANAGER_STAFF + "')")
    public ApiResponse<Void> toggleAutomationRule(@RequestBody ToggleRuleReq request, @CurrentUser User user) {
        managerService.toggleAutomationRule(request.ruleId, request.isActive, user.getId());
        return ApiResponse.success("Đã cập nhật trạng thái luật tự động.");
    }
}