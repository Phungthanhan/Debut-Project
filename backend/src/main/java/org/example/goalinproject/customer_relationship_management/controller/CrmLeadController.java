package org.example.goalinproject.customer_relationship_management.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.annotation.CurrentUser;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.customer_relationship_management.dto.request.*;
import org.example.goalinproject.customer_relationship_management.dto.response.*;
import org.example.goalinproject.customer_relationship_management.service.CrmLeadService;
import org.example.goalinproject.entity.CrmActivity;
import org.example.goalinproject.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController("newCrmLeadController")
@RequestMapping("/crm/leads")
@RequiredArgsConstructor
public class CrmLeadController {

    private final CrmLeadService leadService;

    // 1. Tìm kiếm Lead (Có phân trang)
    @GetMapping
    public ApiResponse<Page<LeadListResponse>> searchLeads(@ModelAttribute LeadSearchRequest request, Pageable pageable) {
        return ApiResponse.success(leadService.searchLeads(request, pageable));
    }

    // 2. Chi tiết 1 Lead
    @GetMapping("/{id}")
    public ApiResponse<LeadDetailResponse> getLeadDetail(@PathVariable Long id) {
        return ApiResponse.success(leadService.getLeadDetail(id));
    }

    // 3. Tạo Lead thủ công (Sales nội bộ)
    @PostMapping
    public ApiResponse<Long> createLead(@RequestBody LeadCreateRequest request) {
        // pipeline_id = 1 (Đường ống Sale Nội Bộ)
        return ApiResponse.created(leadService.createLead(request));
    }

    // 4. Cập nhật thông tin Lead
    @PutMapping("/{id}")
    public ApiResponse<Void> updateLeadInfo(@PathVariable Long id, @RequestBody LeadUpdateRequest request) {
        leadService.updateLeadInfo(id, request);
        return ApiResponse.success("Cập nhật thông tin Lead thành công");
    }

    // 5. Kéo thả chuyển bước
    @PatchMapping("/{id}/stage")
    public ApiResponse<Void> updateLeadStage(@PathVariable Long id, @RequestBody LeadStageUpdateRequest request) {
        leadService.updateLeadStage(id, request.getStageId());
        return ApiResponse.success("Chuyển bước thành công");
    }

    // 6. Giao Lead cho nhân viên
    @PatchMapping("/{id}/assign")
    public ApiResponse<Void> assignLead(@PathVariable Long id, @RequestBody LeadAssignRequest request) {
        leadService.assignLead(id, request.getAssigneeId());
        return ApiResponse.success("Giao Lead thành công");
    }

    // --- 1 & 2: NHẬT KÝ HOẠT ĐỘNG ---
    @PostMapping("/{id}/activities")
    public ApiResponse<Void> addActivity(@PathVariable Long id, @RequestBody ActivityCreateRequest request, @CurrentUser User user) {
        leadService.addActivity(id, request, user.getId());
        return ApiResponse.created("Thêm hoạt động thành công");
    }

    @GetMapping("/{id}/activities")
    public ApiResponse<List<CrmActivity>> getActivities(@PathVariable Long id) {
        return ApiResponse.success(leadService.getLeadActivities(id));
    }

    // --- 3 & 4: ĐÓNG LEAD (WON/LOST) ---
    @PatchMapping("/{id}/status/won")
    public ApiResponse<Void> markAsWon(@PathVariable Long id) {
        leadService.markAsWon(id);
        return ApiResponse.success("Đã đánh dấu Won");
    }

    @PatchMapping("/{id}/status/lost")
    public ApiResponse<Void> markAsLost(@PathVariable Long id, @RequestBody LeadLostRequest request) {
        leadService.markAsLost(id, request);
        return ApiResponse.success("Đã đánh dấu Lost");
    }

    // --- 5 & 6: QUẢN LÝ TAG (NHẬN) ---
    @PostMapping("/{id}/tags")
    public ApiResponse<Void> addTag(@PathVariable Long id, @RequestBody LeadTagRequest request) {
        leadService.addTag(id, request.getTagId());
        return ApiResponse.success("Thêm tag thành công");
    }

    @DeleteMapping("/{id}/tags/{tagId}")
    public ApiResponse<Void> removeTag(@PathVariable Long id, @PathVariable Long tagId) {
        leadService.removeTag(id, tagId);
        return ApiResponse.success("Xóa tag thành công");
    }

}