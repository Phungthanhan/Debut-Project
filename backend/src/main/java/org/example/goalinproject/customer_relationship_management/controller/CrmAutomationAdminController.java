package org.example.goalinproject.customer_relationship_management.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.customer_relationship_management.service.CrmAutomationDashboardService;
import org.example.goalinproject.customer_relationship_management.service.CrmBlacklistService;
import org.example.goalinproject.customer_relationship_management.service.CrmIntegrationService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/crm/automation/admin")
@RequiredArgsConstructor
public class CrmAutomationAdminController {

    private final CrmBlacklistService blacklistService;
    private final CrmAutomationDashboardService dashboardService;
    private final CrmIntegrationService integrationService;

    // --- 1. BLACKLIST APIs ---
    @GetMapping("/blacklist")
    public ApiResponse<?> getBlacklists() {
        return ApiResponse.success(blacklistService.getAllBlacklists());
    }

    @PostMapping("/blacklist/import")
    public ApiResponse<String> importBlacklist(@RequestBody Map<String, Object> payload) {
        List<String> emails = (List<String>) payload.get("emails");
        String reason = (String) payload.get("reason");
        return ApiResponse.success(blacklistService.importBlacklist(emails, reason));
    }

    @DeleteMapping("/blacklist/{id}")
    public ApiResponse<String> removeFromBlacklist(@PathVariable Long id) {
        blacklistService.removeFromBlacklist(id);
        return ApiResponse.success("Đã xóa khỏi danh sách đen");
    }

    // --- 2. DASHBOARD APIs ---
    @GetMapping("/dashboard/metrics")
    public ApiResponse<?> getDashboardMetrics() {
        return ApiResponse.success(dashboardService.getGlobalMetrics());
    }

    @GetMapping("/dashboard/recent-activities")
    public ApiResponse<?> getRecentActivities() {
        return ApiResponse.success(dashboardService.getRecentActivities());
    }

    // --- 3. INTEGRATION TEST API ---
    @PostMapping("/settings/test-brevo-connection")
    public ApiResponse<String> testBrevoConnection(@RequestBody Map<String, String> payload) {
        String apiKey = payload.get("apiKey");
        boolean isConnected = integrationService.testBrevoConnection(apiKey);

        if (isConnected) {
            return ApiResponse.success("Kết nối thành công! API Key hợp lệ.");
        } else {
            throw new RuntimeException("Kết nối thất bại. Vui lòng kiểm tra lại API Key.");
        }
    }
}
