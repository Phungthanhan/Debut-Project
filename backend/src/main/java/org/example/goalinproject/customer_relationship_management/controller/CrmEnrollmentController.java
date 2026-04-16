package org.example.goalinproject.customer_relationship_management.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.constant.CrmPermissions;
import org.example.goalinproject.common.response.ApiResponse; // 🌟 Import ApiResponse
import org.example.goalinproject.customer_relationship_management.dto.request.ManualEnrollRequest;
import org.example.goalinproject.customer_relationship_management.service.CrmEnrollmentService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/crm")
@RequiredArgsConstructor
public class CrmEnrollmentController {

    private final CrmEnrollmentService enrollmentService;

    /**
     * 1. Ép 1 list Lead chạy vào kịch bản bằng tay
     */
    @PostMapping("/automation/campaigns/{id}/enroll")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_AUTOMATION_MANAGE + "')")
    public ApiResponse<Object> manualEnroll(@PathVariable Long id, @RequestBody ManualEnrollRequest request) {
        // Tùy thuộc vào hàm manualEnroll của bác trả về kiểu gì (String, Integer, hay List),
        // bác có thể đổi Object thành kiểu tương ứng nhé.
        return ApiResponse.success(enrollmentService.manualEnroll(id, request.getLeadIds()));
    }

    /**
     * 2. Rút khẩn cấp 1 khách ra khỏi Workflow
     */
    @DeleteMapping("/automation/enrollments/{enrollmentId}")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_AUTOMATION_MANAGE + "')")
    public ApiResponse<String> cancelEnrollment(@PathVariable Long enrollmentId) {
        enrollmentService.cancelEnrollment(enrollmentId);
        return ApiResponse.success("Đã rút khách hàng khỏi kịch bản thành công!");
    }

    /**
     * 3. Xem khách đang "chạy" trong những kịch bản nào (Dành cho CrmLeadDetailDrawer)
     */
    @GetMapping("/leads/{leadId}/enrollments")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_AUTOMATION_VIEW + "')")
    public ApiResponse<Object> getLeadEnrollments(@PathVariable Long leadId) {
        return ApiResponse.success(enrollmentService.getLeadEnrollments(leadId));
    }

    /**
     * 4. Thử lại một tiến trình bị lỗi cụ thể
     */
    @PostMapping("/automation/enrollments/{id}/retry")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_AUTOMATION_MANAGE + "')")
    public ApiResponse<String> retryEnrollment(@PathVariable Long id) {
        enrollmentService.retryEnrollment(id);
        return ApiResponse.success("Đã lên lịch chạy lại cho khách hàng này thành công!");
    }

    /**
     * 5. Thử lại toàn bộ các tiến trình bị lỗi của một chiến dịch
     */
    @PostMapping("/automation/campaigns/{id}/retry-failed")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_AUTOMATION_MANAGE + "')")
    public ApiResponse<String> retryAllFailed(@PathVariable Long id) {
        int count = enrollmentService.retryAllFailedInCampaign(id);
        return ApiResponse.success(String.format("Đã kích hoạt lại thành công %d tiến trình bị lỗi.", count));
    }
}