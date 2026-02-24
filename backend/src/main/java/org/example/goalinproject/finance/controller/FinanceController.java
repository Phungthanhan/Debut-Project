package org.example.goalinproject.finance.controller;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.constant.FinancePermissions; // Dùng Constant
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.finance.service.FinanceService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/finance")
@RequiredArgsConstructor
public class FinanceController {

    private final FinanceService financeService;

    // Yêu cầu quyền FINANCE_VIEW hoặc là SUPER_ADMIN
    @PreAuthorize("hasAuthority('" + FinancePermissions.FINANCE_VIEW + "') or hasRole('SUPER_ADMIN')")
    @GetMapping("/dashboard")
    public ResponseEntity<?> getDashboard(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @RequestParam(defaultValue = "month") String groupBy) {

        return ResponseEntity.ok(ApiResponse.builder()
                .code(1000)
                .message("Lấy dữ liệu tài chính thành công")
                .result(financeService.getDashboardStats(startDate, endDate, groupBy))
                .build());
    }

    // Yêu cầu quyền FINANCE_EXPORT hoặc là SUPER_ADMIN
    @PreAuthorize("hasAuthority('" + FinancePermissions.FINANCE_EXPORT + "') or hasRole('SUPER_ADMIN')")
    @GetMapping("/export")
    public void exportCsv(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            HttpServletResponse response) throws IOException {

        response.setContentType("text/csv; charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"Bao_Cao_Doanh_Thu_" + LocalDateTime.now() + ".csv\"");

        // Thêm BOM UTF-8 để chống lỗi font tiếng Việt khi mở bằng Excel
        response.getOutputStream().write(new byte[] { (byte)0xEF, (byte)0xBB, (byte)0xBF });

        financeService.exportToCsv(response.getWriter(), startDate, endDate);
    }
}