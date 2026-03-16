package org.example.goalinproject.crm.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.annotation.CurrentUser; // Import Annotation này
import org.example.goalinproject.common.constant.CrmPermissions;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.crm.dto.request.QuickCaptureRequestDto;
import org.example.goalinproject.crm.service.CrmLeadService;
import org.example.goalinproject.entity.User; // Import class User của team bạn
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/crm/leads")
@RequiredArgsConstructor
public class CrmLeadController {

    private final CrmLeadService leadService;

    // API-CRM-003: Giảng viên tạo Lead nhanh
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_LEAD_CREATE + "')")
    @PostMapping("/quick-capture")
    public ApiResponse<?> quickCaptureLead(
            @Valid @RequestBody QuickCaptureRequestDto request,
            @CurrentUser User currentUser
    ) {
        Long instructorId = currentUser.getId();

        return ApiResponse.success(
                leadService.createQuickLead(request, instructorId),
                "Lead captured and scored successfully"
        );
    }

    // API-CRM-004: Tính lại điểm Lead (Trigger ngầm)
    // Thường API này sẽ được gọi nội bộ giữa các Server,
    // nhưng tạm thời cứ để mở để test
    @PostMapping("/{id}/recalculate-score")
    public ApiResponse<?> recalculateScore(@PathVariable("id") Long leadId) {
        return ApiResponse.success(
                leadService.recalculateScore(leadId),
                "Đã tính toán lại điểm thành công"
        );
    }
}