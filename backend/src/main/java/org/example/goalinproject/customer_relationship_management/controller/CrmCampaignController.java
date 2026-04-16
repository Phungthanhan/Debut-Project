package org.example.goalinproject.customer_relationship_management.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.constant.CrmPermissions;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.customer_relationship_management.dto.request.CrmCampaignSaveRequest;
import org.example.goalinproject.customer_relationship_management.service.CrmCampaignService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/crm/automation/campaigns")
@RequiredArgsConstructor
public class CrmCampaignController {

    private final CrmCampaignService campaignService;

    /**
     * 1. GET /crm/automation/campaigns
     * Lấy danh sách chiến dịch (Kèm trạng thái đang chạy/tạm dừng).
     */
    @GetMapping
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_AUTOMATION_VIEW + "')")
    public ApiResponse<?> getAllCampaigns() {
        return ApiResponse.success(campaignService.getAllCampaigns());
    }

    /**
     * 2. GET /crm/automation/campaigns/{id}
     * Lấy chi tiết Chiến dịch (Trả về Campaign + Mảng Nodes để FE vẽ sơ đồ).
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_AUTOMATION_VIEW + "')")
    public ApiResponse<?> getCampaignDetail(@PathVariable Long id) {
        return ApiResponse.success(campaignService.getCampaignDetail(id));
    }

    /**
     * 3. POST /crm/automation/campaigns
     * Tạo mới Chiến dịch & Lưu toàn bộ sơ đồ Node.
     */
    @PostMapping
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_AUTOMATION_MANAGE + "')")
    public ApiResponse<?> createCampaign(@RequestBody CrmCampaignSaveRequest request) {
        return ApiResponse.success(campaignService.saveCampaign(request));
    }

    /**
     * 4. PUT /crm/automation/campaigns/{id}
     * Cập nhật toàn bộ sơ đồ Workflow.
     * Logic chuẩn: Xóa sạch node cũ của campaign này, tạo mảng node mới, update lại campaign info.
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_AUTOMATION_MANAGE + "')")
    public ApiResponse<?> updateCampaign(@PathVariable Long id, @RequestBody CrmCampaignSaveRequest request) {
        return ApiResponse.success(campaignService.updateCampaign(id, request));
    }

    /**
     * 5. PATCH /crm/automation/campaigns/{id}/toggle
     * Bật (Publish/isActive = true) hoặc Tắt (Pause/isActive = false) chiến dịch.
     */
    @PatchMapping("/{id}/toggle")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_AUTOMATION_MANAGE + "')")
    public ApiResponse<?> toggleCampaign(@PathVariable Long id, @RequestParam Boolean isActive) {
        // Gắn thẳng kết quả trả về từ service
        return ApiResponse.success(campaignService.toggleCampaign(id, isActive));
    }

    /**
     * 6. GET /crm/automation/campaigns/{id}/performance
     * Lấy thống kê tổng quan của Campaign.
     */
    @GetMapping("/{id}/performance")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_AUTOMATION_VIEW + "')")
    public ApiResponse<?> getCampaignPerformance(@PathVariable Long id) {
        return ApiResponse.success(campaignService.getCampaignPerformance(id));
    }

    /**
     * Nhân bản chiến dịch
     */
    @PostMapping("/{id}/clone")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_AUTOMATION_MANAGE + "')")
    public ApiResponse<?> cloneCampaign(@PathVariable Long id) {
        return ApiResponse.success(campaignService.cloneCampaign(id));
    }

    /**
     * 7. GET /crm/automation/campaigns/{id}/analytics-chart
     * Lấy dữ liệu vẽ biểu đồ Line/Bar chart
     */
    @GetMapping("/{id}/analytics-chart")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_AUTOMATION_VIEW + "')")
    public ApiResponse<?> getCampaignAnalyticsChart(
            @PathVariable Long id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        // 🌟 SỬA Ở ĐÂY: Ném Exception thay vì trả về ResponseEntity.badRequest()
        if (startDate.isAfter(endDate)) {
            throw new RuntimeException("Ngày bắt đầu không được lớn hơn ngày kết thúc!");
        }

        return ApiResponse.success(campaignService.getCampaignAnalyticsChart(id, startDate, endDate));
    }

    /**
     * 8. DELETE /crm/automation/campaigns/{campaignId}/enrollments/{enrollmentId}
     * Hủy bỏ/Rút khách hàng ra khỏi kịch bản đang bị lỗi
     */
    @DeleteMapping("/{campaignId}/enrollments/{enrollmentId}")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_AUTOMATION_MANAGE + "')")
    public ApiResponse<?> cancelFailedEnrollment(
            @PathVariable Long campaignId,
            @PathVariable Long enrollmentId) {

        campaignService.cancelEnrollment(campaignId, enrollmentId);
        return ApiResponse.success("Đã rút khách hàng khỏi Kịch bản thành công.");
    }

    @GetMapping("/{id}/enrollments/failed")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_AUTOMATION_VIEW + "')")
    public ApiResponse<?> getFailedEnrollments(@PathVariable Long id) {
        return ApiResponse.success(campaignService.getFailedEnrollments(id));
    }

    /**
     * 10. DELETE /crm/automation/campaigns/{id}
     * Xóa vĩnh viễn Kịch bản (Campaign) và các Node bên trong
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_AUTOMATION_MANAGE + "')")
    public ApiResponse<?> deleteCampaign(@PathVariable Long id) {
        campaignService.deleteCampaign(id);
        return ApiResponse.success("Đã xóa kịch bản thành công.");
    }
}