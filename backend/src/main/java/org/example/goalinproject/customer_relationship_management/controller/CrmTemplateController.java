package org.example.goalinproject.customer_relationship_management.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.constant.CrmPermissions;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.customer_relationship_management.dto.request.CrmTemplateRequest;
import org.example.goalinproject.customer_relationship_management.dto.request.TestSendRequest;
import org.example.goalinproject.customer_relationship_management.dto.response.CrmTemplateResponse;
import org.example.goalinproject.customer_relationship_management.service.CrmTemplateService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/crm/automation/templates")
@RequiredArgsConstructor
public class CrmTemplateController {

    private final CrmTemplateService templateService;

    @GetMapping
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_AUTOMATION_VIEW + "')")
    public ApiResponse<List<CrmTemplateResponse>> getTemplates(
            @RequestParam(required = false) String channel) {
        return ApiResponse.success(templateService.getTemplates(channel));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_AUTOMATION_MANAGE + "')")
    public ApiResponse<CrmTemplateResponse> createTemplate(@RequestBody CrmTemplateRequest request) {
        return ApiResponse.created(templateService.createTemplate(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_AUTOMATION_MANAGE + "')")
    public ApiResponse<CrmTemplateResponse> updateTemplate(@PathVariable Long id, @RequestBody CrmTemplateRequest request) {
        return ApiResponse.success(templateService.updateTemplate(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_AUTOMATION_MANAGE + "')")
    public ApiResponse<Void> deleteTemplate(@PathVariable Long id) {
        templateService.deleteTemplate(id);
        return ApiResponse.success("Đã xóa mẫu giao tiếp thành công");
    }

    // =========================================================
    // 🌟 API ĐẶC THÙ CHO AUTOMATION
    // =========================================================

    // Đồng bộ mẫu Zalo từ Zalo OA
    @PostMapping("/sync-zalo")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_AUTOMATION_MANAGE + "')")
    public ApiResponse<String> syncZaloTemplates() {
        return ApiResponse.success(templateService.syncZaloTemplates());
    }

    // Gửi thử để duyệt giao diện trước khi cài vào Workflow
    @PostMapping("/{id}/test-send")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_AUTOMATION_MANAGE + "')")
    public ApiResponse<Void> testSendTemplate(@PathVariable Long id, @RequestBody TestSendRequest request) {
        templateService.testSendTemplate(id, request);
        return ApiResponse.success("Đã gửi tin nhắn test nghiệm thu thành công. Vui lòng kiểm tra ứng dụng.");
    }

    @GetMapping("/available-variables")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_AUTOMATION_VIEW + "')")
    public ApiResponse<List<Map<String, String>>> getAvailableVariables() {
        // Hardcode danh sách các trường dữ liệu mà CRM có thể bơm sang cho Brevo/Zalo
        List<Map<String, String>> variables = List.of(
                Map.of("key", "lead.id", "description", "Mã ID của khách hàng"),
                Map.of("key", "lead.name", "description", "Tên khách hàng (hoặc Khách vãng lai)"),
                Map.of("key", "lead.phone", "description", "Số điện thoại khách hàng"),
                Map.of("key", "lead.expectedRevenue", "description", "Doanh thu dự kiến"),
                Map.of("key","lead.unsubscribeUrl", "description", "Đường dẫn Hủy đăng ký (Bắt buộc cho Email)"),
                Map.of("key", "system.currentDate", "description", "Ngày tháng năm hiện tại")
        );
        return ApiResponse.success(variables);
    }

    /**
     * Đồng bộ mẫu Email từ Brevo
     */
    @PostMapping("/sync-brevo")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_AUTOMATION_MANAGE + "')")
    public ApiResponse<String> syncBrevoTemplates() {
        return ApiResponse.success(templateService.syncBrevoTemplates());
    }
}
