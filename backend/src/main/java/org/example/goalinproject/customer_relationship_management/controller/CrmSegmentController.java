package org.example.goalinproject.customer_relationship_management.controller;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.constant.CrmPermissions;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.customer_relationship_management.dto.request.CrmSegmentRequest;
import org.example.goalinproject.customer_relationship_management.dto.response.CrmSegmentResponse;
import org.example.goalinproject.customer_relationship_management.dto.response.LeadPreviewDto;
import org.example.goalinproject.customer_relationship_management.service.CrmSegmentService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/crm/automation/segments")
@RequiredArgsConstructor
public class CrmSegmentController {

    private final CrmSegmentService segmentService;

    @GetMapping
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_AUTOMATION_VIEW + "')")
    public ApiResponse<List<CrmSegmentResponse>> getAllSegments() {
        return ApiResponse.success(segmentService.getAllSegments());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_AUTOMATION_VIEW + "')")
    public ApiResponse<CrmSegmentResponse> getSegmentById(@PathVariable Long id) {
        return ApiResponse.success(segmentService.getSegmentById(id));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_AUTOMATION_MANAGE + "')")
    public ApiResponse<CrmSegmentResponse> createSegment(@RequestBody CrmSegmentRequest request) {
        return ApiResponse.created(segmentService.createSegment(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_AUTOMATION_MANAGE + "')")
    public ApiResponse<CrmSegmentResponse> updateSegment(@PathVariable Long id, @RequestBody CrmSegmentRequest request) {
        return ApiResponse.success(segmentService.updateSegment(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_AUTOMATION_MANAGE + "')")
    public ApiResponse<Void> deleteSegment(@PathVariable Long id) {
        segmentService.deleteSegment(id);
        return ApiResponse.success("Đã xóa bộ lọc phân khúc thành công");
    }

    // =========================================================
    // 🌟 API PREVIEW - Rất quan trọng để test bộ lọc
    // =========================================================
    @PostMapping("/preview")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_AUTOMATION_VIEW + "')")
    public ApiResponse<List<LeadPreviewDto>> previewSegmentLeads(@RequestBody Map<String, Object> filtersJson) {
        // Nhận vào một cục JSON tự do, test thử và trả về danh sách Lead mẫu
        return ApiResponse.success(segmentService.previewSegmentLeads(filtersJson));
    }

    // 1. API Lấy danh sách ID khách hàng để ném vào Trạm điều phối chia số
    @GetMapping("/{id}/lead-ids")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_AUTOMATION_VIEW + "')")
    public ApiResponse<List<Long>> getLeadIdsBySegment(@PathVariable Long id) {
        return ApiResponse.success(segmentService.getLeadIdsBySegment(id));
    }

    // 2. API Xuất file Excel toàn bộ khách hàng trong Phân khúc
    @GetMapping(value = "/{id}/export", produces = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_LEAD_EXPORT + "')")
    public void exportSegmentExcel(@PathVariable Long id, HttpServletResponse response) {
        segmentService.exportSegmentToExcel(id, response);
    }
}
