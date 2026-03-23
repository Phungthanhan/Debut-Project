package org.example.goalinproject.crm.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.common.constant.CrmPermissions;
import org.example.goalinproject.crm.dto.request.CrmTagRequestDto;
import org.example.goalinproject.crm.service.CrmConfigService; // Vẫn gọi chung Service cũ, hoặc bạn có thể tách Service sau nếu thích
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/crm/tags")
@RequiredArgsConstructor
public class CrmTagController {

    private final CrmConfigService configService;

    // 1. API Xem danh sách Tag (Sale lúc tạo Lead cũng cần gọi API này để đổ vào Dropdown)
    // -> Cho phép quyền CREATE LEAD hoặc VIEW LEAD hoặc VIEW TAG được xem
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_LEAD_CREATE + "') or hasAuthority('" + CrmPermissions.CRM_LEAD_VIEW + "') or hasAuthority('" + CrmPermissions.CRM_TAG_VIEW + "')")
    @GetMapping
    public ApiResponse<?> getTags() {
        return ApiResponse.success(configService.getActiveTags(), "Lấy danh sách Tag thành công");
    }

    // 2. API Tạo Tag mới (Chỉ Admin)
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_TAG_CREATE + "')")
    @PostMapping
    public ApiResponse<?> createTag(@RequestBody CrmTagRequestDto request) {
        return ApiResponse.success(configService.createTag(request), "Đã tạo Tag mới thành công");
    }

    // 3. API Sửa Tag (Chỉ Admin)
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_TAG_UPDATE + "')")
    @PutMapping("/{id}")
    public ApiResponse<?> updateTag(
            @PathVariable("id") Long tagId,
            @RequestBody CrmTagRequestDto request) {
        return ApiResponse.success(configService.updateTag(tagId, request), "Cập nhật Tag thành công");
    }

    // 4. API Xóa Tag (Chỉ Admin)
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_TAG_DELETE + "')")
    @DeleteMapping("/{id}")
    public ApiResponse<?> deleteTag(@PathVariable("id") Long tagId) {
        configService.deleteTag(tagId);
        return ApiResponse.success(null, "Đã xóa Tag thành công");
    }
}