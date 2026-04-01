package org.example.goalinproject.analytics.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.analytics.dto.response.UserAlertResponse;
import org.example.goalinproject.analytics.service.LmsAnalyticsService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class SkillGapAlertTask {

    private final LmsAnalyticsService analyticsService;
    // Tương lai bạn có thể inject thêm EmailService hoặc NotificationService vào đây

    /**
     * Chạy tự động vào lúc 02:00 AM mỗi ngày
     * Cron format: Giây - Phút - Giờ - Ngày - Tháng - Thứ
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void checkAndAlertSkillGaps() {
        log.info("[ANALYTICS] Bắt đầu quét dữ liệu Skill Gap (Năng lực yếu kém)...");

        List<UserAlertResponse> atRiskUsers = analyticsService.getAtRiskUsers();

        if (atRiskUsers.isEmpty()) {
            log.info("[ANALYTICS] Tuyệt vời! Không có nhân sự nào nằm trong diện cảnh báo đỏ.");
            return;
        }

        log.warn("[ANALYTICS] Phát hiện {} nhân sự có nguy cơ hổng kiến thức nghiêm trọng!", atRiskUsers.size());

        for (UserAlertResponse user : atRiskUsers) {
            // Lấy email và số lần rớt
            String email = user.getEmail();
            Long failedCount = user.getFailedAttempts();

            // Thực tế: Gửi Email cho Quản lý hoặc bắn thông báo In-app
            String alertMessage = String.format(
                    "CẢNH BÁO: Nhân sự %s đã thi trượt %d lần. Đề nghị cấp quản lý can thiệp đào tạo lại 1:1.",
                    email, failedCount
            );

            log.warn(">> ALERT: {}", alertMessage);
            // emailService.sendAlert(managerEmail, alertMessage);
        }

        log.info("[ANALYTICS] Quét Skill Gap hoàn tất.");
    }
}