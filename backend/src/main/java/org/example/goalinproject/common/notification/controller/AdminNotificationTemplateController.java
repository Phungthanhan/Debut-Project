package org.example.goalinproject.common.notification.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.notification.email.NotificationTemplateConfigService;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.entity.NotificationTemplateConfig;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/notification-templates")
@RequiredArgsConstructor
public class AdminNotificationTemplateController {

    private final NotificationTemplateConfigService templateService;

    @GetMapping
    // 🔥 Đã đổi sang check Permission
    @PreAuthorize("hasAuthority('NOTIFICATION_TEMPLATE_MANAGE')")
    public ApiResponse<List<NotificationTemplateConfig>> getAllTemplates() {
        return ApiResponse.<List<NotificationTemplateConfig>>builder()
                .code(1000)
                .message("Thành công")
                .result(templateService.getAllConfigs())
                .build();
    }

    @PatchMapping("/{id}/brevo-id")
    // 🔥 Đã đổi sang check Permission
    @PreAuthorize("hasAuthority('NOTIFICATION_TEMPLATE_MANAGE')")
    public ApiResponse<NotificationTemplateConfig> updateBrevoId(
            @PathVariable Long id,
            @RequestBody Map<String, Long> body) {

        Long newBrevoId = body.get("brevoTemplateId");
        return ApiResponse.<NotificationTemplateConfig>builder()
                .code(1000)
                .message("Cập nhật Template ID thành công")
                .result(templateService.updateBrevoTemplateId(id, newBrevoId))
                .build();
    }

    // 🔥 THÊM 2 API MỚI CHO FRONTEND GỌI

    @GetMapping("/brevo-list")
    @PreAuthorize("hasAuthority('NOTIFICATION_TEMPLATE_MANAGE')")
    public ApiResponse<List<Map<String, Object>>> fetchBrevoTemplates() {
        return ApiResponse.<List<Map<String, Object>>>builder()
                .code(1000)
                .message("Lấy danh sách từ Brevo thành công")
                .result(templateService.getBrevoTemplatesFromApi())
                .build();
    }

    @PostMapping("/{id}/create-on-brevo")
    @PreAuthorize("hasAuthority('NOTIFICATION_TEMPLATE_MANAGE')")
    public ApiResponse<NotificationTemplateConfig> createTemplateOnBrevo(@PathVariable Long id) {
        return ApiResponse.<NotificationTemplateConfig>builder()
                .code(1000)
                .message("Tạo Template trên Brevo thành công")
                .result(templateService.createTemplateOnBrevo(id))
                .build();
    }

    @PostMapping("/{id}/create-empty-on-brevo")
    @PreAuthorize("hasAuthority('NOTIFICATION_TEMPLATE_MANAGE')")
    public ApiResponse<NotificationTemplateConfig> createEmptyOnBrevo(@PathVariable Long id) {
        return ApiResponse.<NotificationTemplateConfig>builder()
                .code(1000)
                .message("Đã tạo phôi Template rỗng thành công")
                .result(templateService.createEmptyTemplateOnBrevo(id))
                .build();
    }

    @PostMapping("/custom")
    @PreAuthorize("hasAuthority('NOTIFICATION_TEMPLATE_MANAGE')")
    public ApiResponse<NotificationTemplateConfig> createCustom(@RequestBody Map<String, String> request) {
        String typeName = request.get("typeName");
        String moduleName = request.get("moduleName");

        return ApiResponse.<NotificationTemplateConfig>builder()
                .code(1000)
                .message("Tạo chiến dịch tự do thành công")
                .result(templateService.createCustomTemplate(typeName, moduleName))
                .build();
    }

    @DeleteMapping("/custom/{id}")
    @PreAuthorize("hasAuthority('NOTIFICATION_TEMPLATE_MANAGE')")
    public ApiResponse<Void> deleteCustom(@PathVariable Long id) {
        templateService.deleteCustomTemplate(id);
        return ApiResponse.<Void>builder()
                .code(1000)
                .message("Đã xóa chiến dịch thành công")
                .build();
    }
}