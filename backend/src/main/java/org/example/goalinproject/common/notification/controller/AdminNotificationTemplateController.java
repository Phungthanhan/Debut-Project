package org.example.goalinproject.common.notification.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.notification.email.NotificationTemplateConfigService;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.entity.NotificationTemplateConfig;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/admin/notification-templates")
@RequiredArgsConstructor
public class AdminNotificationTemplateController {

    private final NotificationTemplateConfigService templateService;

    // ========================================================
    // 🔥 API MỚI CHO VUEJS VẼ TAB (Gom nhóm theo moduleName)
    // ========================================================
    @GetMapping("/grouped")
    @PreAuthorize("hasAuthority('NOTIFICATION_TEMPLATE_MANAGE')")
    public ApiResponse<List<Map<String, Object>>> getGroupedTemplates() {
        // Lấy tất cả từ DB
        List<NotificationTemplateConfig> allConfigs = templateService.getAllConfigs();

        // Gom nhóm theo Module (HỆ THỐNG, LMS, COACHING...)
        Map<String, List<NotificationTemplateConfig>> groupedByModule = allConfigs.stream()
                .collect(Collectors.groupingBy(
                        config -> config.getModuleName() != null ? config.getModuleName() : "KHÁC"
                ));

        List<Map<String, Object>> responseData = new ArrayList<>();

        // Sắp xếp thứ tự các Tab hiển thị trên giao diện cho logic
        List<String> orderedTabs = Arrays.asList(
                "TẤT CẢ", "HỆ THỐNG", "TÀI KHOẢN", "LMS", "COACHING", "WORKSHOP", "TÀI CHÍNH", "CRM", "KHÁC"
        );

        for (String tabName : orderedTabs) {
            if (tabName.equals("TẤT CẢ")) {
                // Tab "Tất cả" chứa toàn bộ dữ liệu
                Map<String, Object> allGroup = new LinkedHashMap<>();
                allGroup.put("moduleName", "TẤT CẢ");
                allGroup.put("templates", allConfigs);
                responseData.add(allGroup);
            } else if (groupedByModule.containsKey(tabName)) {
                // Các Tab chi tiết
                Map<String, Object> moduleGroup = new LinkedHashMap<>();
                moduleGroup.put("moduleName", tabName);
                moduleGroup.put("templates", groupedByModule.get(tabName));
                responseData.add(moduleGroup);
            }
        }

        return ApiResponse.<List<Map<String, Object>>>builder()
                .code(1000)
                .message("Lấy danh sách cấu hình theo nhóm thành công")
                .result(responseData)
                .build();
    }

    // ========================================================
    // CÁC API CŨ CỦA BÁC (GIỮ NGUYÊN HOÀN TOÀN)
    // ========================================================

    @GetMapping
    @PreAuthorize("hasAuthority('NOTIFICATION_TEMPLATE_MANAGE')")
    public ApiResponse<List<NotificationTemplateConfig>> getAllTemplates() {
        return ApiResponse.<List<NotificationTemplateConfig>>builder()
                .code(1000)
                .message("Thành công")
                .result(templateService.getAllConfigs())
                .build();
    }

    @PatchMapping("/{id}/brevo-id")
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