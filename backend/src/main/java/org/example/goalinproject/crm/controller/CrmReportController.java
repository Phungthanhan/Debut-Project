package org.example.goalinproject.crm.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.constant.CrmPermissions;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.crm.service.CrmReportService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/crm/reports")
@RequiredArgsConstructor
public class CrmReportController {

    private final CrmReportService reportService;

    // =========================================================================
    // API 1: BÁO CÁO TỶ LỆ CHUYỂN ĐỔI CỦA GIẢNG VIÊN
    // Method: GET /crm/reports/instructor-conversion
    // =========================================================================
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_LEAD_VIEW + "')")
    @GetMapping("/instructor-conversion")
    public ApiResponse<?> getInstructorConversionReport() {
        return ApiResponse.success(
                reportService.getInstructorConversionReport(),
                "Lấy dữ liệu báo cáo chuyển đổi Giảng viên thành công!"
        );
    }

    // =========================================================================
    // API 2: BÁO CÁO HIỆU SUẤT CỦA ĐỘI SALE
    // Method: GET /crm/reports/sale-performance
    // =========================================================================
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_LEAD_VIEW + "')")
    @GetMapping("/sale-performance")
    public ApiResponse<?> getSalePerformanceReport() {
        return ApiResponse.success(
                reportService.getSalePerformanceReport(),
                "Lấy dữ liệu báo cáo hiệu suất Sale thành công!"
        );
    }

    // =========================================================================
    // API 3: BÁO CÁO ROI (DOANH THU) THEO NHÃN NHU CẦU (TAG)
    // Method: GET /crm/reports/tag-roi
    // =========================================================================
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_LEAD_VIEW + "')")
    @GetMapping("/tag-roi")
    public ApiResponse<?> getTagRoiReport() {
        return ApiResponse.success(
                reportService.getTagRoiReport(),
                "Lấy dữ liệu phân tích ROI theo Tag thành công!"
        );
    }

    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_LEAD_VIEW + "')")
    @GetMapping("/daily-performance")
    public ApiResponse<?> getDailyPerformance(
            @org.springframework.web.bind.annotation.RequestParam("user_id") Long userId,
            @org.springframework.web.bind.annotation.RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {

        return ApiResponse.success(
                reportService.getDailyPerformance(userId, date),
                "Lấy dữ liệu báo cáo chi tiết ngày thành công!"
        );
    }

    // =========================================================================
    // API 5: BÁO CÁO TỔNG QUAN HIỆU SUẤT TOÀN ĐỘI SALE TRONG NGÀY
    // Method: GET /crm/reports/team-daily-summary?date=2026-03-20
    // =========================================================================
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_LEAD_VIEW + "')")
    @GetMapping("/team-daily-summary")
    public ApiResponse<?> getTeamDailySummary(
            @org.springframework.web.bind.annotation.RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {

        return ApiResponse.success(
                reportService.getTeamDailySummary(date),
                "Lấy dữ liệu tổng quan đội Sale thành công!"
        );
    }
}