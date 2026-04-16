package org.example.goalinproject.customer_relationship_management.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.annotation.CurrentUser;
import org.example.goalinproject.common.constant.CrmPermissions;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.customer_relationship_management.dto.SettingDto.*;
import org.example.goalinproject.customer_relationship_management.dto.response.AuditLogResponse;
import org.example.goalinproject.customer_relationship_management.dto.response.LeadSourceResponse;
import org.example.goalinproject.customer_relationship_management.service.CrmSettingService;
import org.example.goalinproject.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/crm/settings")
@RequiredArgsConstructor
public class CrmSettingController {

    private final CrmSettingService settingService;

    // --- 1. CẤU HÌNH PIPELINES ---
    @GetMapping("/pipelines")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_SETTING_VIEW + "')")
    public ApiResponse<List<PipelineDto>> getAllPipelines() {
        return ApiResponse.success(settingService.getAllPipelines());
    }

    @PostMapping("/pipelines")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_SETTING_MANAGE + "')")
    public ApiResponse<Long> createPipeline(@RequestBody PipelineDto request, @CurrentUser User user) {
        return ApiResponse.created(settingService.createPipeline(request, user.getId()));
    }

    @PutMapping("/pipelines/{id}")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_SETTING_MANAGE + "')")
    public ApiResponse<Void> updatePipeline(@PathVariable Long id, @RequestBody PipelineDto request, @CurrentUser User user) {
        settingService.updatePipeline(id, request, user.getId());
        return ApiResponse.success("Cập nhật Pipeline thành công");
    }

    // --- 2. CẤU HÌNH STAGES (BƯỚC BÁN HÀNG) ---
    // Lấy stage theo pipeline cụ thể để render Kanban
    @GetMapping("/pipelines/{pipelineId}/stages")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_SETTING_VIEW + "')")
    public ApiResponse<List<StageDto>> getStagesByPipeline(@PathVariable Long pipelineId) {
        return ApiResponse.success(settingService.getStagesByPipeline(pipelineId));
    }

    @PostMapping("/stages")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_SETTING_MANAGE + "')")
    public ApiResponse<Long> createStage(@RequestBody StageDto request, @CurrentUser User user) {
        return ApiResponse.created(settingService.createStage(request, user.getId()));
    }

    @PutMapping("/stages/{id}")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_SETTING_MANAGE + "')")
    public ApiResponse<Void> updateStage(@PathVariable Long id, @RequestBody StageDto request, @CurrentUser User user) {
        settingService.updateStage(id, request, user.getId());
        return ApiResponse.success("Cập nhật Stage thành công");
    }

    @DeleteMapping("/stages/{id}")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_SETTING_MANAGE + "')")
    public ApiResponse<Void> deleteStage(@PathVariable Long id, @CurrentUser User user) {
        settingService.deleteStage(id, user.getId());
        return ApiResponse.success("Xóa Stage thành công");
    }

    // --- 3. CẤU HÌNH LOST REASONS (LÝ DO THẤT BẠI) ---
    @GetMapping("/lost-reasons")
//    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_SETTING_VIEW + "')")
    public ApiResponse<List<LostReasonDto>> getAllLostReasons() {
        return ApiResponse.success(settingService.getAllLostReasons());
    }

    @PostMapping("/lost-reasons")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_SETTING_MANAGE + "')")
    public ApiResponse<Long> createLostReason(@RequestBody LostReasonDto request) {
        return ApiResponse.created(settingService.createLostReason(request));
    }

    @PutMapping("/lost-reasons/{id}")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_SETTING_MANAGE + "')")
    public ApiResponse<Void> updateLostReason(@PathVariable Long id, @RequestBody LostReasonDto request) {
        settingService.updateLostReason(id, request);
        return ApiResponse.success("Cập nhật Lost Reason thành công");
    }

    @DeleteMapping("/lost-reasons/{id}")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_SETTING_MANAGE + "')")
    public ApiResponse<Void> deleteLostReason(@PathVariable Long id) {
        settingService.deleteLostReason(id);
        return ApiResponse.success("Xóa Lost Reason thành công");
    }

    @DeleteMapping("/pipelines/{id}")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_SETTING_MANAGE + "')")
    public ApiResponse<Void> deletePipeline(
            @PathVariable Long id,
            @RequestParam(required = false) Long fallbackPipelineId,
            @CurrentUser User user) { // 🌟 Bắt buộc chọn nơi nhận Lead cũ
        if (fallbackPipelineId != null) {
            // Nếu có ID nhận nuôi -> Gọi hàm di dời
            settingService.deletePipelineWithFallback(id, fallbackPipelineId, user.getId());
            return ApiResponse.success("Đã xóa Pipeline và di dời Lead thành công");
        } else {
            // Nếu không có ID nhận nuôi (Luồng đang rỗng) -> Gọi hàm xóa thường
            settingService.deletePipeline(id);
            return ApiResponse.success("Đã xóa Pipeline thành công");
        }
    }

    // Lấy danh sách Nguồn khách hàng (Đang active)
    @GetMapping("/lead-sources")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_SETTING_VIEW + "')")
    public ApiResponse<List<LeadSourceResponse>> getActiveLeadSources() {
        return ApiResponse.success(settingService.getActiveLeadSources());
    }

    // Thêm vào dưới các API của Pipeline
    @GetMapping("/pipelines/{id}/leads/count")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_SETTING_VIEW + "')")
    public ApiResponse<Long> countLeadsInPipeline(@PathVariable Long id) {
        long count = settingService.countLeadsInPipeline(id);
        return ApiResponse.success(count);
    }

    @GetMapping("/audit-logs")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_SETTING_VIEW + "')")
    public ApiResponse<Page<AuditLogResponse>> getAuditLogs(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String actionType,
            @RequestParam(required = false) @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE_TIME) java.time.LocalDateTime startDate,
            @RequestParam(required = false) @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE_TIME) java.time.LocalDateTime endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Page<AuditLogResponse> response = settingService.getAuditLogs(keyword, actionType, startDate, endDate, page, size);

        return ApiResponse.success(response);
    }


}