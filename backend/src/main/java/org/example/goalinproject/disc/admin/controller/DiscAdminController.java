package org.example.goalinproject.disc.admin.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.constant.DiscPermissions; // Import Constant
import org.example.goalinproject.disc.admin.dto.request.*;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.disc.admin.dto.response.DiscImportResponse;
import org.example.goalinproject.disc.admin.dto.response.DiscTestDetailResponse;
import org.example.goalinproject.disc.admin.dto.response.DiscTestPreviewResponse;
import org.example.goalinproject.disc.admin.dto.response.DiscTestResponse;
import org.example.goalinproject.disc.admin.service.DiscTestService;
import org.example.goalinproject.disc.enums.DiscTestStatus;
import org.example.goalinproject.entity.DiscTest;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/admin/disc/templates")
@RequiredArgsConstructor
public class DiscAdminController {

    private final DiscTestService discTestService;

    @PostMapping
    // SỬ DỤNG PERMISSION CONSTANT TẠI ĐÂY
    // Spring sẽ check: Trong list authority của user có chuỗi "DISC_TEMPLATE_CREATE" không?
    @PreAuthorize("hasAuthority('" + DiscPermissions.DISC_TEMPLATE_CREATE + "')")
    public ApiResponse<Map<String, Object>> createTemplate(@RequestBody @Valid CreateDiscTestRequest request) {

        DiscTest newTest = discTestService.createTemplate(request);

        Map<String, Object> result = new HashMap<>();
        result.put("id", newTest.getId());
        result.put("code", newTest.getCode());
        result.put("status", newTest.getStatus());

        return ApiResponse.<Map<String, Object>>builder()
                .code(1000)
                .message("Tạo bài test thành công")
                .result(result)
                .build();
    }

    @PutMapping("/{templateId}")
    // Sử dụng Permission UPDATE (Đã định nghĩa ở file Constant và DB)
    @PreAuthorize("hasAuthority('" + DiscPermissions.DISC_TEMPLATE_UPDATE + "')")
    public ApiResponse<Map<String, Object>> updateTemplate(
            @PathVariable Long templateId,
            @RequestBody @Valid UpdateDiscTestRequest request) {

        DiscTest updatedTest = discTestService.updateTemplate(templateId, request);

        // Map kết quả trả về rút gọn
        Map<String, Object> result = new HashMap<>();
        result.put("id", updatedTest.getId());
        result.put("title", updatedTest.getTitle());
        // Có thể trả thêm nếu cần:
        // result.put("targetType", updatedTest.getTargetType());

        return ApiResponse.<Map<String, Object>>builder()
                .code(1000)
                .message("Cập nhật thành công")
                .result(result)
                .build();
    }

    @PostMapping("/{templateId}/clone")
    @PreAuthorize("hasAuthority('" + DiscPermissions.DISC_TEMPLATE_CREATE + "')")
    public ApiResponse<Map<String, Object>> cloneTemplate(@PathVariable Long templateId) {

        Map<String, Object> result = discTestService.cloneTemplate(templateId);

        return ApiResponse.<Map<String, Object>>builder()
                .code(1000)
                .message("Sao chép template thành công")
                .result(result)
                .build();
    }

    @PatchMapping("/{templateId}/status")
    @PreAuthorize("hasAuthority('" + DiscPermissions.DISC_TEMPLATE_UPDATE + "')")
    public ApiResponse<Void> updateStatus(
            @PathVariable Long templateId,
            @RequestBody @Valid UpdateDiscStatusRequest request) {

        discTestService.updateStatus(templateId, request.getStatus());

        return ApiResponse.<Void>builder()
                .code(1000)
                .message("Cập nhật trạng thái thành công")
                .build();
    }

    @GetMapping
    // Dùng quyền VIEW đã định nghĩa
    @PreAuthorize("hasAuthority('" + DiscPermissions.DISC_TEMPLATE_VIEW + "')")
    public ApiResponse<Page<DiscTestResponse>> getTemplates(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(required = false) DiscTestStatus status,
            @RequestParam(required = false) String keyword // Thêm search keyword cho tiện
    ) {

        Page<DiscTestResponse> result = discTestService.getTemplates(page, limit, status, keyword);

        return ApiResponse.<Page<DiscTestResponse>>builder()
                .code(1000)
                .message("Lấy danh sách thành công")
                .result(result)
                .build();
    }

    @GetMapping("/{templateId}")
    // Tái sử dụng quyền VIEW
    @PreAuthorize("hasAuthority('" + DiscPermissions.DISC_TEMPLATE_VIEW + "')")
    public ApiResponse<DiscTestDetailResponse> getTemplateDetail(@PathVariable Long templateId) {

        DiscTestDetailResponse result = discTestService.getTemplateDetail(templateId);

        return ApiResponse.<DiscTestDetailResponse>builder()
                .code(1000)
                .message("Lấy chi tiết template thành công")
                .result(result)
                .build();
    }

    @PatchMapping("/{templateId}/pricing")
    @PreAuthorize("hasAuthority('" + DiscPermissions.DISC_TEMPLATE_UPDATE_PRO + "')")
    public ApiResponse<Void> updatePricing(
            @PathVariable Long templateId,
            @RequestBody @Valid UpdateDiscPricingRequest request) {

        discTestService.updatePricing(templateId, request);

        return ApiResponse.<Void>builder()
                .code(1000)
                .message("Cập nhật giá thành công")
                .build();
    }

    @GetMapping("/{templateId}/preview")
    // Vẫn dùng quyền VIEW (hoặc tạo quyền PREVIEW riêng nếu muốn chặt chẽ)
    @PreAuthorize("hasAuthority('" + DiscPermissions.DISC_TEMPLATE_VIEW + "')")
    public ApiResponse<DiscTestPreviewResponse> previewTemplate(@PathVariable Long templateId) {

        DiscTestPreviewResponse result = discTestService.previewTemplate(templateId);

        return ApiResponse.<DiscTestPreviewResponse>builder()
                .code(1000)
                .message("Lấy dữ liệu xem trước thành công")
                .result(result)
                .build();
    }

    @PostMapping("/{templateId}/questions")
    // Dùng quyền UPDATE template vì thêm câu hỏi là sửa nội dung template
    @PreAuthorize("hasAuthority('" + DiscPermissions.DISC_TEMPLATE_UPDATE + "')")
    public ApiResponse<Map<String, Object>> createQuestion(
            @PathVariable Long templateId,
            @RequestBody @Valid CreateDiscQuestionRequest request) {

        Map<String, Object> result = discTestService.createQuestion(templateId, request);

        return ApiResponse.<Map<String, Object>>builder()
                .code(1000)
                .message("Thêm câu hỏi thành công")
                .result(result)
                .build();
    }

    @PostMapping(value = "/{templateId}/questions/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAuthority('" + DiscPermissions.DISC_TEMPLATE_UPDATE + "')")
    public ApiResponse<DiscImportResponse> importQuestions(
            @PathVariable Long templateId,
            @RequestParam("file") MultipartFile file) {

        DiscImportResponse result = discTestService.importQuestions(templateId, file);

        return ApiResponse.<DiscImportResponse>builder()
                .code(1000)
                .message("Import hoàn tất")
                .result(result)
                .build();
    }
}