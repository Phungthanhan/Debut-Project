package org.example.goalinproject.customer_relationship_management.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.constant.CrmPermissions;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.customer_relationship_management.dto.request.CrmTagRequest;
import org.example.goalinproject.customer_relationship_management.dto.response.CrmTagResponse;
import org.example.goalinproject.customer_relationship_management.service.CrmTagService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/crm")
@RequiredArgsConstructor
public class CrmTagController {

    private final CrmTagService crmTagService;

    // ==========================================
    // 🌟 NHÓM 1: DÀNH CHO NHÂN VIÊN SALE (Sử dụng Tag)
    // ==========================================

    // API Sale gọi để lấy danh sách Tag hiển thị lên Dropdown lúc gắn Tag cho khách
    @GetMapping("/tags/active")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_TAG_VIEW + "')")
    public ApiResponse<List<CrmTagResponse>> getActiveTags() {
        return ApiResponse.success(crmTagService.getActiveTagsForSale());
    }

    // ==========================================
    // 🌟 NHÓM 2: DÀNH CHO SẾP / ADMIN (Quản lý Master Data)
    // ==========================================

    // Quản lý xem toàn bộ Tag (Bao gồm cả cái đang tắt)
    @GetMapping("/settings/tags")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_TAG_MANAGE + "')")
    public ApiResponse<List<CrmTagResponse>> getAllTags() {
        return ApiResponse.success(crmTagService.getAllTagsForManager());
    }

    // Thêm Tag mới
    @PostMapping("/settings/tags")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_TAG_MANAGE + "')")
    public ApiResponse<Long> createTag(@RequestBody CrmTagRequest request) {
        return ApiResponse.created(crmTagService.createTag(request));
    }

    // Sửa thông tin Tag (Đổi tên, đổi màu)
    @PutMapping("/settings/tags/{id}")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_TAG_MANAGE + "')")
    public ApiResponse<Void> updateTag(@PathVariable Long id, @RequestBody CrmTagRequest request) {
        crmTagService.updateTag(id, request);
        return ApiResponse.success("Đã cập nhật Nhãn (Tag) thành công");
    }

    // Bật/Tắt Tag (Không xóa cứng để bảo toàn lịch sử dữ liệu của các Khách hàng cũ)
    @PatchMapping("/settings/tags/{id}/toggle")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_TAG_MANAGE + "')")
    public ApiResponse<Void> toggleTag(@PathVariable Long id) {
        crmTagService.toggleTagStatus(id);
        return ApiResponse.success("Đã thay đổi trạng thái hoạt động của Nhãn");
    }
}
