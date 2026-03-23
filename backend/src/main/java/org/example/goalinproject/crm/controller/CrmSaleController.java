package org.example.goalinproject.crm.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.common.constant.CrmPermissions;
import org.example.goalinproject.crm.service.CrmLeadService;
import org.example.goalinproject.crm.service.CrmSaleService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/crm/sales-staff")
@RequiredArgsConstructor
public class CrmSaleController {

    private final CrmSaleService saleService; // 🌟 Trỏ sang Service mới

    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_SALE_VIEW + "')")
    @GetMapping
    public ApiResponse<?> getSalesStaffList() {
        return ApiResponse.success(saleService.getSalesStaffList(), "Lấy danh sách đội ngũ Sale thành công");
    }

    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_SALE_UPDATE + "')")
    @PutMapping("/{id}/toggle-assign")
    public ApiResponse<?> toggleAutoAssign(
            @PathVariable("id") Long userId,
            @RequestParam("status") boolean status) {

        saleService.toggleSaleAutoReceive(userId, status);
        return ApiResponse.success(null, "Đã cập nhật trạng thái nhận khách cho nhân viên");
    }
}