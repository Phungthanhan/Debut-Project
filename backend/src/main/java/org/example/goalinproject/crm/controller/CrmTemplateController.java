package org.example.goalinproject.crm.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.constant.CrmPermissions;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.crm.dto.request.CreateTemplateRequestDto;
import org.example.goalinproject.crm.service.CrmTemplateService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/crm/templates")
@RequiredArgsConstructor
public class CrmTemplateController {

    private final CrmTemplateService templateService;

    // API Tạo Mẫu Truyền Thông (Marketing Automation)
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_TEMPLATE_CREATE + "')")
    @PostMapping
    public ApiResponse<?> createTemplate(@Valid @RequestBody CreateTemplateRequestDto request) {
        return ApiResponse.success(
                templateService.createTemplate(request),
                "Tạo mẫu truyền thông thành công"
        );
    }

    // Lấy danh sách mẫu (Cần cho trang thiết lập Workflow)
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_TEMPLATE_VIEW + "')")
    @GetMapping
    public ApiResponse<?> getAllTemplates() {
        return ApiResponse.success(templateService.getAllTemplates(), "Lấy danh sách mẫu thành công");
    }
}