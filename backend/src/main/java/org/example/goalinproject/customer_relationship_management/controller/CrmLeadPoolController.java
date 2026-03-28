package org.example.goalinproject.customer_relationship_management.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.customer_relationship_management.dto.request.*;
import org.example.goalinproject.customer_relationship_management.dto.response.ImportAnalyzeResponse;
import org.example.goalinproject.customer_relationship_management.dto.response.ImportResultResponse;
import org.example.goalinproject.customer_relationship_management.dto.response.LeadListResponse;
import org.example.goalinproject.customer_relationship_management.dto.response.PipelinePoolSummaryResponse;
import org.example.goalinproject.customer_relationship_management.service.CrmLeadPoolService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/crm/leads/pool")
@RequiredArgsConstructor
public class CrmLeadPoolController {

    private final CrmLeadPoolService poolService;

    // 1. Lấy danh sách khách trong "Ao chung"
    @GetMapping("/unassigned")
    public ApiResponse<Page<LeadListResponse>> getUnassignedLeads(
            @ModelAttribute LeadSearchRequest filterRequest,
            Pageable pageable) {
        // Ép assignedTo = null để chỉ lấy khách chưa có người nhận
        filterRequest.setAssignedTo(null);
        return ApiResponse.success(poolService.getUnassignedLeads(filterRequest, pageable));
    }

    // 2. Sale nhận 1 khách
    @PostMapping("/{id}/claim")
    public ApiResponse<Void> claimLead(@PathVariable Long id) {
        Long currentSaleId = 1L; // Thay bằng SecurityUtils.getCurrentUserId()
        poolService.claimLead(id, currentSaleId);
        return ApiResponse.success("Đã nhận khách thành công");
    }

    // 3. Sale nhận NHIỀU khách cùng lúc
    @PostMapping("/claim-bulk")
    public ApiResponse<Void> claimBulkLeads(@RequestBody LeadBulkClaimRequest request) {
        Long currentSaleId = 1L; // Thay bằng SecurityUtils.getCurrentUserId()
        poolService.claimBulkLeads(request.getLeadIds(), currentSaleId);
        return ApiResponse.success("Đã nhận nhiều khách thành công");
    }

    // 4. Sale trả khách lại Ao chung
    @PostMapping("/{id}/release")
    public ApiResponse<Void> releaseLead(@PathVariable Long id) {
        Long currentSaleId = 1L; // Thay bằng SecurityUtils.getCurrentUserId()
        poolService.releaseLead(id, currentSaleId);
        return ApiResponse.success("Đã trả khách về ao chung");
    }

    // 5. Manager giao NHIỀU khách từ Ao cho 1 Sale
    @PostMapping("/assign-bulk")
    public ApiResponse<Void> assignBulkLeads(@RequestBody LeadBulkAssignRequest request) {
        poolService.assignBulkLeads(request.getLeadIds(), request.getAssigneeId());
        return ApiResponse.success("Đã phân bổ khách thành công");
    }

    // 6. Tự động chia khách xoay vòng (Round-Robin)
    @PostMapping("/distribute-auto/{pipelineId}")
    public ApiResponse<Void> distributeAuto(@PathVariable Long pipelineId) { // 🌟 Lấy ID từ URL
        int distributedCount = poolService.distributeLeadsAuto(pipelineId);

        if (distributedCount == 0) {
            return ApiResponse.success("Không có khách hàng mới nào trong luồng này hoặc các Sale đều đã đầy số.");
        }
        return ApiResponse.success("Đã chia tự động thành công " + distributedCount + " khách hàng thuộc luồng này.");
    }

    // 7. Chạy ngầm: Thu hồi khách vi phạm SLA (API này có thể gọi bằng CronJob)
    @PostMapping("/check-sla-timeout")
    public ApiResponse<Void> checkSlaTimeout() {
        int revokedCount = poolService.revokeOverdueLeads();
        return ApiResponse.success("Đã thu hồi " + revokedCount + " khách hàng do Sale phản hồi quá hạn.");
    }

    // 8. Lấy tóm tắt tình trạng các Ao (Dùng cho Thanh Health Bar ở Frontend)
    @GetMapping("/summaries")
    public ApiResponse<List<PipelinePoolSummaryResponse>> getPoolSummaries() {
        return ApiResponse.success(poolService.getPoolSummaries());
    }

    @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<ImportResultResponse> importLeads(
            @RequestParam("file") MultipartFile file,
            @RequestParam("pipelineId") Long pipelineId,
            @RequestParam("utmSource") String utmSource,
            @RequestParam(value = "duplicateHandle", defaultValue = "skip") String duplicateHandle) { // 🌟 Thêm dòng này
        return ApiResponse.success(poolService.importLeadsFromExcel(file, pipelineId, utmSource, duplicateHandle));
    }

    // 1. CHỈ PHÂN TÍCH EXCEL (Không lưu DB)
    @PostMapping(value = "/import/analyze", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<ImportAnalyzeResponse> analyzeImport(
            @RequestParam("file") MultipartFile file) {
        return ApiResponse.success(poolService.analyzeExcelFile(file));
    }

    // 2. XÁC NHẬN NẠP VÀO DB
    @PostMapping("/import/confirm")
    public ApiResponse<String> confirmImport(@RequestBody ImportConfirmRequest request) {
        poolService.confirmImport(request);
        return ApiResponse.success("Đã nạp dữ liệu khách hàng thành công!");
    }
}