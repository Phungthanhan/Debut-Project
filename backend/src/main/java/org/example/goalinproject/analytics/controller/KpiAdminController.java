package org.example.goalinproject.analytics.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.analytics.dto.response.KpiDefinitionResponse;
import org.example.goalinproject.analytics.service.AffiliateAnalyticsService;
import org.example.goalinproject.common.constant.AffiliatePermissions;
import org.example.goalinproject.common.response.ApiResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/admin/kpi-definitions")
@RequiredArgsConstructor
public class KpiAdminController {

    private final AffiliateAnalyticsService analyticsService;

    // API 5.4: Quản lý KPI (Danh sách)
    @GetMapping
    @PreAuthorize("hasAuthority('" + AffiliatePermissions.KPI_VIEW + "')")
    public ApiResponse<List<KpiDefinitionResponse>> getAllKpiDefinitions() {
        return ApiResponse.<List<KpiDefinitionResponse>>builder()
                .code(1000)
                .message("Success")
                .result(analyticsService.getAllKpiDefinitions())
                .build();
    }
}
