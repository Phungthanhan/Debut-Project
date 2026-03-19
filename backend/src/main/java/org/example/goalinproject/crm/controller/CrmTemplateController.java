package org.example.goalinproject.crm.controller;
<<<<<<< HEAD
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.crm.repository.CrmTemplateRepository;
import org.example.goalinproject.entity.CrmTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;
=======

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.constant.CrmPermissions;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.crm.dto.request.CreateTemplateRequestDto;
import org.example.goalinproject.crm.service.CrmTemplateService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
>>>>>>> 85948888546c943235a89129afc7dcde84e3c284

@RestController
@RequestMapping("/crm/templates")
@RequiredArgsConstructor
public class CrmTemplateController {
<<<<<<< HEAD
    private final CrmTemplateRepository templateRepository;

    @GetMapping
    public ApiResponse<List<CrmTemplate>> getAllTemplates(
            @RequestParam(required = false) String discType) {

        List<CrmTemplate> allTemplates = templateRepository.findAll();

        if (discType != null && !discType.isBlank()) {
            List<CrmTemplate> filteredTemplates = allTemplates.stream()
                    .filter(t -> t.getName().contains("Nhóm " + discType) || t.getName().contains("Chung"))
                    .collect(Collectors.toList());

            return ApiResponse.<List<CrmTemplate>>builder()
                    .code(1000)
                    .result(filteredTemplates)
                    .build();
        }

        // Nếu không truyền, trả về tất cả
        return ApiResponse.<List<CrmTemplate>>builder()
                .code(1000)
                .result(allTemplates)
                .build();
    }
}
=======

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
>>>>>>> 85948888546c943235a89129afc7dcde84e3c284
