package org.example.goalinproject.crm.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.crm.dto.request.CreateTemplateRequestDto;
import org.example.goalinproject.crm.service.CrmTemplateService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/crm/templates")
@RequiredArgsConstructor
public class CrmTemplateController {

    private final CrmTemplateService templateService;

    // API Tạo Mẫu Truyền Thông (Marketing Automation)
    @PostMapping
    public ApiResponse<?> createTemplate(@Valid @RequestBody CreateTemplateRequestDto request) {
        return ApiResponse.success(
                templateService.createTemplate(request),
                "Tạo mẫu truyền thông thành công"
        );
    }

    @GetMapping
    public ApiResponse<?> getAllTemplates() {
        // Trả về toàn bộ danh sách Template từ DB
        return ApiResponse.success(templateService.getAllTemplates(), "Lấy danh sách mẫu thành công");
    }
}