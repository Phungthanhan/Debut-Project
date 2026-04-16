package org.example.goalinproject.customer_relationship_management.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.annotation.CurrentUser;
import org.example.goalinproject.common.constant.CrmPermissions;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.customer_relationship_management.dto.request.*;
import org.example.goalinproject.customer_relationship_management.dto.response.ImportAnalyzeResponse;
import org.example.goalinproject.customer_relationship_management.dto.response.ImportResultResponse;
import org.example.goalinproject.customer_relationship_management.dto.response.LeadListResponse;
import org.example.goalinproject.customer_relationship_management.dto.response.PipelinePoolSummaryResponse;
import org.example.goalinproject.customer_relationship_management.service.CrmLeadPoolService;
import org.example.goalinproject.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/crm/leads/pool")
@RequiredArgsConstructor
public class CrmLeadPoolController {

    private final CrmLeadPoolService poolService;

    // 1. Lấy danh sách khách trong "Ao chung"
    @GetMapping("/unassigned")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_POOL_VIEW + "')")
    public ApiResponse<Page<LeadListResponse>> getUnassignedLeads(
            @ModelAttribute LeadSearchRequest filterRequest,
            Pageable pageable) {
        // Ép assignedTo = null để chỉ lấy khách chưa có người nhận
        filterRequest.setAssignedTo(null);
        return ApiResponse.success(poolService.getUnassignedLeads(filterRequest, pageable));
    }

    // 🌟 2. SỬA: Lấy chính xác User ID từ Security Context
    @PostMapping("/{id}/claim")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_POOL_CLAIM + "')")
    public ApiResponse<Void> claimLead(@PathVariable Long id, @CurrentUser User user) {
        poolService.claimLead(id, user.getId());
        return ApiResponse.success("Đã nhận khách thành công");
    }

    // 🌟 3. SỬA: Lấy chính xác User ID từ Security Context
    @PostMapping("/claim-bulk")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_POOL_CLAIM + "')")
    public ApiResponse<Void> claimBulkLeads(@RequestBody LeadBulkClaimRequest request, @CurrentUser User user) {
        poolService.claimBulkLeads(request.getLeadIds(), user.getId());
        return ApiResponse.success("Đã nhận nhiều khách thành công");
    }

    // 4. Sale trả khách lại Ao chung
    @PostMapping("/{id}/release")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_POOL_CLAIM + "')")
    public ApiResponse<Void> releaseLead(@PathVariable Long id, @CurrentUser User user) {
        poolService.releaseLead(id, user.getId());
        return ApiResponse.success("Đã trả khách về ao chung");
    }

    // 5. Manager giao NHIỀU khách từ Ao cho 1 Sale
    @PostMapping("/assign-bulk")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_POOL_DISTRIBUTE + "')")
    public ApiResponse<Void> assignBulkLeads(@RequestBody LeadBulkAssignRequest request) {
        poolService.assignBulkLeads(request.getLeadIds(), request.getAssigneeId());
        return ApiResponse.success("Đã phân bổ khách thành công");
    }

    // 8. Lấy tóm tắt tình trạng các Ao (Dùng cho Thanh Health Bar ở Frontend)
    @GetMapping("/summaries")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_POOL_VIEW + "')")
    public ApiResponse<List<PipelinePoolSummaryResponse>> getPoolSummaries() {
        return ApiResponse.success(poolService.getPoolSummaries());
    }

    @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_LEAD_IMPORT + "')")
    public ApiResponse<ImportResultResponse> importLeads(
            @RequestParam("file") MultipartFile file,
            @RequestParam("pipelineId") Long pipelineId,
            @RequestParam("utmSource") String utmSource,
            @RequestParam(value = "duplicateHandle", defaultValue = "skip") String duplicateHandle) {
        return ApiResponse.success(poolService.importLeadsFromExcel(file, pipelineId, utmSource, duplicateHandle));
    }

    // 1. CHỈ PHÂN TÍCH EXCEL (Không lưu DB)
    @PostMapping(value = "/import/analyze", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_LEAD_IMPORT + "')")
    public ApiResponse<ImportAnalyzeResponse> analyzeImport(
            @RequestParam("file") MultipartFile file) {
        return ApiResponse.success(poolService.analyzeExcelFile(file));
    }

    // 2. XÁC NHẬN NẠP VÀO DB
    @PostMapping("/import/confirm")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_LEAD_IMPORT + "')")
    public ApiResponse<String> confirmImport(@RequestBody ImportConfirmRequest request) {
        poolService.confirmImport(request);
        return ApiResponse.success("Đã nạp dữ liệu khách hàng thành công!");
    }

    @PostMapping("/move-pipeline")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_POOL_DISTRIBUTE + "')")
    public ApiResponse<Void> moveLeadsToPipeline(
            @RequestParam Long newPipelineId,
            @RequestBody LeadBulkClaimRequest request,
            @CurrentUser User user) {
        poolService.moveLeadsToAnotherPipeline(request.getLeadIds(), newPipelineId, user.getId());
        return ApiResponse.success("Đã chuyển khách sang luồng mới thành công!");
    }

    @PostMapping("/distribute-auto")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_POOL_DISTRIBUTE + "')")
    public ApiResponse<String> distributeAuto(@RequestBody Map<String, Long> request) {
        Long pipelineId = request.get("pipelineId");

        if (pipelineId == null) {
            throw new RuntimeException("Vui lòng chọn luồng (Pipeline) cần chia số.");
        }

        int distributedCount = poolService.distributeLeadsAuto(pipelineId);

        if (distributedCount == 0) {
            return ApiResponse.success("Không có khách hàng mới nào trong Ao chung của luồng này, hoặc các Sale đều đã đầy sức chứa.");
        }

        return ApiResponse.success("🎉 Đã chia tự động thành công " + distributedCount + " khách hàng.");
    }

    // API CHIA SỐ THỦ CÔNG (TỪ TRẠM ĐIỀU PHỐI)
    @PostMapping("/distribute-manual")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_POOL_DISTRIBUTE + "')")
    public ApiResponse<Void> distributeManual(
            @RequestBody ManualDistributeRequest request,
            @CurrentUser User user) {

        poolService.distributeManualLeads(request.getLeadIds(), request.getDistribution(), user.getId());
        return ApiResponse.success("Đã phát bài thành công theo tỷ lệ của Quản lý!");
    }
}