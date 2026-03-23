package org.example.goalinproject.crm.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.annotation.CurrentUser; // Import Annotation này
import org.example.goalinproject.common.constant.CrmPermissions;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.crm.dto.request.AssignLeadRequestDto;
import org.example.goalinproject.crm.dto.request.ConvertLeadRequestDto;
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
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_LEAD_UPDATE + "')")
    @PostMapping("/{id}/recalculate-score")
    public ApiResponse<?> recalculateScore(@PathVariable("id") Long leadId) {
        return ApiResponse.success(
                leadService.recalculateScore(leadId),
                "Đã tính toán lại điểm thành công"
        );
    }

    // API-CRM-106: Chốt đơn (Convert Lead to Student)
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_LEAD_CONVERT + "')")
    @PostMapping("/{id}/convert")
    public ApiResponse<?> convertLead(
            @PathVariable("id") Long leadId,
            @Valid @RequestBody ConvertLeadRequestDto request,
            @CurrentUser User currentUser // Lấy ID Sale trực tiếp từ Token
    ) {
        Long saleId = currentUser.getId();

        return ApiResponse.success(
                leadService.convertLead(leadId, request, saleId),
                "Chuyển đổi khách hàng thành công! Đã ghi danh vào lớp."
        );
    }


    //Lấy danh sách nhân viên Sale
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_LEAD_VIEW + "')")
    @GetMapping("/sales-staff")
    public ApiResponse<?> getSalesStaffList() {
        return ApiResponse.success(
                leadService.getSalesStaffList(),
                "Lấy danh sách nhân viên Sale thành công"
        );
    }

    //Admin/Manager chỉ định Lead thủ công
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_LEAD_UPDATE + "')")
    @PutMapping("/{id}/assign")
    public ApiResponse<?> assignLeadManually(
            @PathVariable("id") Long leadId,
            @Valid @RequestBody AssignLeadRequestDto request,
            @CurrentUser User currentUser
    ) {
        Long assignerId = currentUser.getId(); // Lấy ID của Admin đang thực hiện gán
        return ApiResponse.success(
                leadService.assignLeadManually(leadId, request, assignerId),
                "Phân công Lead thủ công thành công"
        );
    }

    //Lấy danh sách toàn bộ Lead
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_LEAD_VIEW + "')")
    @GetMapping
    public ApiResponse<?> getAllLeads() {
        return ApiResponse.success(
                leadService.getAllLeads(),
                "Lấy danh sách Lead thành công"
        );
    }
}