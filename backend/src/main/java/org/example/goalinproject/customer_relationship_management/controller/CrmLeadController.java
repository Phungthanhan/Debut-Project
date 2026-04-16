package org.example.goalinproject.customer_relationship_management.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.annotation.CurrentUser;
import org.example.goalinproject.common.constant.CrmPermissions;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.customer_relationship_management.dto.request.*;
import org.example.goalinproject.customer_relationship_management.dto.response.*;
import org.example.goalinproject.customer_relationship_management.service.CrmLeadService;
import org.example.goalinproject.customer_relationship_management.service.CrmSubscriptionService;
import org.example.goalinproject.customer_relationship_management.service.impl.CrmSubscriptionServiceImpl;
import org.example.goalinproject.customer_relationship_management.service.utils.CrmExcelService;
import org.example.goalinproject.entity.CrmActivity;
import org.example.goalinproject.entity.CrmTask;
import org.example.goalinproject.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@RestController("newCrmLeadController")
@RequestMapping("/crm/leads")
@RequiredArgsConstructor
public class CrmLeadController {

    private final CrmLeadService leadService;
    private final CrmSubscriptionService crmSubscriptionService;
    private final CrmExcelService crmExcelService;

    // 1. Tìm kiếm Lead (Có phân trang)
    @GetMapping
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_LEAD_VIEW + "')")
    public ApiResponse<Page<LeadListResponse>> searchLeads(@ModelAttribute LeadSearchRequest request, Pageable pageable) {
        return ApiResponse.success(leadService.searchLeads(request, pageable));
    }

    // 2. Chi tiết 1 Lead
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_LEAD_VIEW + "')")
    public ApiResponse<LeadDetailResponse> getLeadDetail(@PathVariable Long id) {
        return ApiResponse.success(leadService.getLeadDetail(id));
    }

    // 3. Tạo Lead thủ công (Sales nội bộ)
    @PostMapping
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_LEAD_CREATE + "')")
    public ApiResponse<Long> createLead(@RequestBody LeadCreateRequest request) {
        // pipeline_id = 1 (Đường ống Sale Nội Bộ)
        return ApiResponse.created(leadService.createLead(request));
    }

    // 4. Cập nhật thông tin Lead
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_LEAD_UPDATE + "')")
    public ApiResponse<Void> updateLeadInfo(@PathVariable Long id, @RequestBody LeadUpdateRequest request) {
        leadService.updateLeadInfo(id, request);
        return ApiResponse.success("Cập nhật thông tin Lead thành công");
    }

    // 5. Kéo thả chuyển bước
    @PatchMapping("/{id}/stage")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_LEAD_UPDATE + "')")
    public ApiResponse<Void> updateLeadStage(
            @PathVariable Long id,
            @RequestBody LeadStageUpdateRequest request,
            @CurrentUser User user // 🌟 THÊM: Lấy thông tin user đang đăng nhập
    ) {
        leadService.updateLeadStage(
                id,
                request.getStageId(),
                request.getActualRevenue(),
                request.getTransactionCode(),
                request.getLostReasonId(),
                user.getId() // 🌟 THÊM: Truyền ID người thao tác xuống Service
        );
        return ApiResponse.success("Chuyển bước và cập nhật dữ liệu thành công");
    }

    // 6. Giao Lead cho nhân viên
    @PatchMapping("/{id}/assign")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_LEAD_ASSIGN + "')")
    public ApiResponse<Void> assignLead(@PathVariable Long id, @RequestBody LeadAssignRequest request) {
        leadService.assignLead(id, request.getAssigneeId());
        return ApiResponse.success("Giao Lead thành công");
    }

    // =========================================================================
    // 🌟 EPICS 2: MODULE NHẬT KÝ & LỊCH SỬ CHĂM SÓC (TIMELINE)
    // =========================================================================

    // 1. Lấy danh sách Timeline của 1 Khách hàng
    @GetMapping("/{id}/activities")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_ACTIVITY_VIEW + "')")
    public ApiResponse<List<CrmActivity>> getActivities(@PathVariable Long id) {
        return ApiResponse.success(leadService.getLeadActivities(id));
    }

    // 2. Thêm mới ghi chú/cuộc gọi
    @PostMapping("/{id}/activities")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_ACTIVITY_MANAGE + "')")
    public ApiResponse<Void> addActivity(
            @PathVariable Long id,
            @RequestBody ActivityCreateRequest request,
            @CurrentUser User user) {
        leadService.addActivity(id, request, user.getId());
        return ApiResponse.created("Thêm hoạt động thành công");
    }

    // 3. Sửa nội dung hoặc Bật/Tắt Ghim (Pin)
    // Lưu ý: Đổi path thành /crm/leads/activities/{activityId} để chuẩn RESTful
    @PutMapping("/activities/{activityId}")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_ACTIVITY_MANAGE + "')")
    public ApiResponse<Void> updateActivity(
            @PathVariable Long activityId,
            @RequestBody ActivityUpdateRequest request,
            @CurrentUser User user) {
        leadService.updateActivity(activityId, request, user.getId());
        return ApiResponse.success("Cập nhật nhật ký thành công");
    }

    // 4. Xóa một ghi chú
    @DeleteMapping("/activities/{activityId}")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_ACTIVITY_MANAGE + "')")
    public ApiResponse<Void> deleteActivity(
            @PathVariable Long activityId,
            @CurrentUser User user) {
        leadService.deleteActivity(activityId, user.getId());
        return ApiResponse.success("Đã xóa nhật ký");
    }

    @PatchMapping("/{id}/status/lost")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_LEAD_UPDATE + "')")
    public ApiResponse<Void> markAsLost(@PathVariable Long id, @RequestBody LeadLostRequest request) {
        leadService.markAsLost(id, request);
        return ApiResponse.success("Đã đánh dấu Lost");
    }

    // --- 5 & 6: QUẢN LÝ TAG (NHẬN) ---
    @PostMapping("/{id}/tags")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_LEAD_UPDATE + "')")
    public ApiResponse<Void> addTag(@PathVariable Long id, @RequestBody LeadTagRequest request) {
        leadService.addTag(id, request.getTagId());
        return ApiResponse.success("Đã gắn nhãn (Tag) cho khách hàng thành công");
    }

    @DeleteMapping("/{id}/tags/{tagId}")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_LEAD_UPDATE + "')")
    public ApiResponse<Void> removeTag(@PathVariable Long id, @PathVariable Long tagId) {
        leadService.removeTag(id, tagId);
        return ApiResponse.success("Đã gỡ nhãn khỏi khách hàng");
    }

    @PatchMapping("/{id}/subscription")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_LEAD_UPDATE + "')")
    public ApiResponse<String> toggleSubscription(
            @PathVariable Long id,
            @RequestParam Boolean isSubscribed) {

        crmSubscriptionService.toggleSubscriptionInternal(id, isSubscribed);
        String msg = isSubscribed ? "Đã BẬT lại quyền gửi Email" : "Đã TẮT quyền gửi Email";
        return ApiResponse.success(msg);
    }

    // --- TẠO LEAD NHANH TỪ LỚP HỌC (Dành cho Giảng viên/Vận hành) ---
    @PostMapping("/quick-capture")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_LEAD_CREATE + "')")
    public ApiResponse<Long> quickCaptureLead(
            @RequestBody QuickCaptureRequest request,
            @CurrentUser User user) {

        Long newLeadId = leadService.quickCaptureByInstructor(request, user.getId());
        return ApiResponse.success(newLeadId, "Đã bắn Lead cho đội Sale thành công! 🚀");
    }

    @GetMapping("/import/template")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_LEAD_EXPORT + "')")
    public ResponseEntity<byte[]> downloadTemplate() throws IOException {
        byte[] data = crmExcelService.generateTemplateExcel();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=Goalin_Lead_Template.xlsx")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(data);
    }

    // 2. XUẤT EXCEL (Nhận params filter giống hệt hàm Search)
    @GetMapping("/export")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_LEAD_EXPORT + "')")
    public ResponseEntity<byte[]> exportLeads(@ModelAttribute LeadSearchRequest request) throws IOException {
        // Tái sử dụng hàm searchLeadsDynamic nhưng không phân trang (Hoặc lấy Page lớn 10,000)
        Page<LeadListResponse> leadsPage = leadService.searchLeads(request, PageRequest.of(0, 10000));
        byte[] data = crmExcelService.exportLeadsToExcel(leadsPage.getContent());

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=Leads_Report.xlsx")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(data);
    }

    @PatchMapping("/bulk/stage")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_LEAD_UPDATE + "')")
    public ApiResponse<Integer> bulkUpdateStage(@RequestBody BulkStageUpdateRequest request, @CurrentUser User user) {
        return ApiResponse.success(leadService.bulkUpdateStage(request, user.getId()), "Thành công");
    }

    @GetMapping("/kpi/current")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_DASHBOARD_VIEW + "')")
    public ApiResponse<SaleKpiResponse> getCurrentSaleKpi(@CurrentUser User user) {
        return ApiResponse.success(leadService.getCurrentMonthKpi(user.getId()));
    }

    @GetMapping("/{id}/tasks")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_TASK_VIEW + "')")
    public ApiResponse<List<CrmTask>> getLeadTasks(@PathVariable Long id) {
        return ApiResponse.success(leadService.findByLeadIdOrderByDueDateDesc(id));
    }

    @PatchMapping("/{id}/status/won")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_LEAD_UPDATE + "')")
    public ApiResponse<Void> markAsWon(
            @PathVariable Long id,
            @RequestBody LeadWonRequest request,
            @CurrentUser User user // Lấy ID Sale đang chốt đơn
    ) {
        leadService.markAsWon(id, request, user.getId());
        return ApiResponse.success("Đã đánh dấu Won và ghi nhận doanh thu");
    }
}