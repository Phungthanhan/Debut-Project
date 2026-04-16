package org.example.goalinproject.customer_relationship_management.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.annotation.CurrentUser;
import org.example.goalinproject.common.constant.CrmPermissions;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.customer_relationship_management.dto.response.SalesDashboardResponse;
import org.example.goalinproject.customer_relationship_management.service.CrmSalesDashboardService;
import org.example.goalinproject.entity.User;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/crm/leads")
@RequiredArgsConstructor
public class CrmSalesDashboardController {

    private final CrmSalesDashboardService dashboardService;

    // API nối vào đường dẫn: GET /api/v1/crm/leads/dashboard
    @GetMapping("/dashboard")
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_DASHBOARD_VIEW + "')")
    public ApiResponse<SalesDashboardResponse> getSalesDashboard(@CurrentUser User user) {
        return ApiResponse.success(dashboardService.getDashboardData(user.getId()));
    }
}
