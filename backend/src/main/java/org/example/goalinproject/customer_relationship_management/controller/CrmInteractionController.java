package org.example.goalinproject.customer_relationship_management.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.constant.CrmPermissions;
import org.example.goalinproject.common.response.ApiResponse; // 🌟 Thêm import này
import org.example.goalinproject.customer_relationship_management.service.CrmInteractionService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/crm")
@RequiredArgsConstructor
public class CrmInteractionController {

    private final CrmInteractionService interactionService;

    /**
     * 1. Đổ dữ liệu vào Timeline của 1 khách (Dành cho CrmLeadDetailDrawer)
     */
    @GetMapping("/leads/{leadId}/interactions")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_ACTIVITY_VIEW + "')")
    public ApiResponse<?> getLeadInteractions(@PathVariable Long leadId) {
        // 🌟 Sửa ResponseEntity.ok thành ApiResponse.success
        return ApiResponse.success(interactionService.getLeadInteractions(leadId));
    }

    /**
     * 2. Xem danh sách các tương tác của 1 chiến dịch cụ thể (Dành cho Báo cáo Campaign)
     */
    @GetMapping("/automation/campaigns/{id}/interactions")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_AUTOMATION_VIEW + "')")
    public ApiResponse<?> getCampaignInteractions(@PathVariable Long id) {
        // 🌟 Sửa ResponseEntity.ok thành ApiResponse.success
        return ApiResponse.success(interactionService.getCampaignInteractions(id));
    }
}