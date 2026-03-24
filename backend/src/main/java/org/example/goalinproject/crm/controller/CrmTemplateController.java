package org.example.goalinproject.crm.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.constant.CrmPermissions;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.crm.service.CrmTemplateService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/crm/templates")
@RequiredArgsConstructor
public class CrmTemplateController {

    private final CrmTemplateService templateService;

    // 🌟 API MỚI: Đồng bộ Template từ Brevo (Thay thế cho hàm Create cũ)
    // Dùng quyền CREATE cũ tạm thời, hoặc bạn có thể tạo quyền CRM_TEMPLATE_SYNC mới
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_TEMPLATE_CREATE + "')")
    @PostMapping("/sync")
    public ApiResponse<?> syncTemplatesFromBrevo() {
        // Gọi service kéo data từ Brevo về Database
        templateService.syncTemplatesFromBrevo();

        return ApiResponse.success(
                null,
                "Đồng bộ danh sách mẫu truyền thông từ Brevo thành công!"
        );
    }

    // API CŨ GIỮ NGUYÊN: Lấy danh sách mẫu đổ ra Dropdown ở Frontend
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_TEMPLATE_VIEW + "')")
    @GetMapping
    public ApiResponse<?> getAllTemplates() {
        return ApiResponse.success(
                templateService.getAllTemplates(),
                "Lấy danh sách mẫu thành công"
        );
    }
}