package org.example.goalinproject.crm.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.constant.CrmPermissions;
import org.example.goalinproject.crm.dto.request.SendBulkRequestDto;
import org.example.goalinproject.crm.service.CrmCampaignService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/crm/campaigns")
@RequiredArgsConstructor
public class CrmCampaignController {

    private final CrmCampaignService campaignService;

    // API-CRM-005: Gửi Chiến dịch hàng loạt (Bất đồng bộ)
    @PreAuthorize("hasAuthority('" + CrmPermissions.CRM_CAMPAIGN_SEND + "')")
    @PostMapping("/send-bulk")
    public ResponseEntity<?> sendBulkAsync(@RequestBody SendBulkRequestDto request) {
        // 1. Tạo một mã Job ID ngẫu nhiên để theo dõi tiến trình
        String jobId = "JOB-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        // 2. Giao việc cho Service xử lý ngầm (Non-blocking)
        campaignService.processBulkEmailAsync(request, jobId);

        // 3. Trả về ngay lập tức cho Frontend mà không cần chờ gửi mail xong
        Map<String, Object> response = new HashMap<>();
        response.put("code", 202);
        response.put("message", "Lệnh gửi mail đã được đưa vào hàng đợi xử lý.");

        Map<String, Object> data = new HashMap<>();
        data.put("job_id", jobId);
        data.put("estimated_audience", 50); // Có thể query count để ra số thật
        response.put("data", data);

        return ResponseEntity.accepted().body(response);
    }
}