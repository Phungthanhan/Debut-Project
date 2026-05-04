package org.example.goalinproject.coaching_group.controller.job;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.coaching_group.dto.response.DeadlineCheckJobResponse;
import org.example.goalinproject.coaching_group.dto.response.FallbackJobResponse;
import org.example.goalinproject.coaching_group.dto.response.MatchClassJobResponse;
import org.example.goalinproject.coaching_group.service.BackgroundJobService;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.customer_relationship_management.service.CrmLeadPoolService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/jobs")
@RequiredArgsConstructor
@Slf4j
public class BackgroundJobController {

    private final BackgroundJobService backgroundJobService;
    private final CrmLeadPoolService crmLeadPoolService;

    // Mật khẩu cứng để Server ngoài gọi vào (Bảo mật)
    private static final String CRON_SECRET = "MY_SUPER_SECRET_CRON_KEY_2026";

    // Hàm phụ trợ kiểm tra bảo mật
    private void validateCronSecret(String secretHeader) {
        if (!CRON_SECRET.equals(secretHeader)) {
            log.warn("Cảnh báo: Có nỗ lực truy cập API Cron Job trái phép!");
            throw new RuntimeException("Unauthorized Cron Call");
        }
    }

    // 7.1. Khớp Lớp
    @PostMapping("/match-classes")
    public ApiResponse<MatchClassJobResponse> triggerMatchClasses(
            @RequestHeader(value = "X-Cron-Secret", required = false) String secret) {

        validateCronSecret(secret);
        return ApiResponse.<MatchClassJobResponse>builder()
                .code(1000).message("Khớp lớp thành công")
                .result(backgroundJobService.matchClasses()).build();
    }

    // 7.2. Fallback
    @PostMapping("/fallback-logic")
    public ApiResponse<FallbackJobResponse> triggerFallback(
            @RequestHeader(value = "X-Cron-Secret", required = false) String secret) {

        validateCronSecret(secret);
        return ApiResponse.<FallbackJobResponse>builder()
                .code(1000).message("Sử dụng giải pháp thay thế thành công")
                .result(backgroundJobService.applyFallbackLogic()).build();
    }

    // 7.3. Quét Phạt Hạn chót
    @PostMapping("/deadline-check")
    public ApiResponse<DeadlineCheckJobResponse> triggerDeadlineCheck(
            @RequestHeader(value = "X-Cron-Secret", required = false) String secret) {

        validateCronSecret(secret);
        return ApiResponse.<DeadlineCheckJobResponse>builder()
                .code(1000).message("Deadline check completed")
                .result(backgroundJobService.checkDeadlines()).build();
    }

    @PostMapping("/crm/check-sla")
    public ApiResponse<Integer> triggerCrmSlaCheck(
            @RequestHeader(value = "X-Cron-Secret", required = false) String secret) {

        // Chốt chặn bảo mật
        validateCronSecret(secret);

        // Gọi thẳng xuống Service của CRM
        int revokedCount = crmLeadPoolService.revokeOverdueLeads();

        return ApiResponse.<Integer>builder()
                .code(1000)
                .message("Đã quét và thu hồi thành công " + revokedCount + " khách hàng vi phạm SLA.")
                .result(revokedCount)
                .build();
    }

    // =======================================================================
    // API GỌI JOB 7.4: CLASS SPLITTING (RÃ LỚP SAU KHI HỌC XONG)
    // =======================================================================
    @PostMapping("/split-classes")
    public ApiResponse<String> triggerClassSplitting(
            @RequestHeader(value = "X-Cron-Secret", required = false) String secretHeader) {

        // 1. Kiểm tra bảo mật (Chỉ Server cron mới được gọi)
        validateCronSecret(secretHeader);

        log.info("🚀 Nhận request kích hoạt tiến trình Class Splitting...");

        // 2. Thực thi rã lớp
        backgroundJobService.executeClassSplitting();

        return ApiResponse.<String>builder()
                .code(1000)
                .message("Tiến trình rã lớp chuyên sâu (Class Splitting) đã chạy thành công!")
                .build();
    }
}
