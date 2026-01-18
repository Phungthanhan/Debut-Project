package org.example.goalinproject.disc.admin.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.constant.DiscPermissions; // Import Constant
import org.example.goalinproject.disc.admin.dto.request.CreateDiscTestRequest;
import org.example.goalinproject.disc.admin.dto.request.UpdateDiscTestRequest;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.disc.admin.service.DiscTestService;
import org.example.goalinproject.entity.DiscTest;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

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
}