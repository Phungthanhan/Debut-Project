package org.example.goalinproject.coaching_group.cron;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.coaching_group.service.BackgroundJobService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class CoachingGroupScheduler {

    private final BackgroundJobService backgroundJobService;

    // 1. Máy học Khớp lớp (Chạy mỗi 30 phút một lần)
    @Scheduled(cron = "0 0/30 * * * ?")
    public void runAutoMatching() {
        log.info("⏰ [SCHEDULER] Tự động chạy Job Khớp lớp (Matching)...");
        try {
            // Tận dụng luôn logic đã viết ở Service
            backgroundJobService.matchClasses();
        } catch (Exception e) {
            log.error("❌ Lỗi khi chạy Job Matching: {}", e.getMessage());
        }
    }

    // 2. Quét Phạt Hạn Chót (Chạy mỗi 1 tiếng)
    @Scheduled(fixedRate = 3600000)
    public void runDeadlineCheck() {
        log.info("⏰ [SCHEDULER] Tự động chạy Job Quét hạn chót 24h...");
        try {
            backgroundJobService.checkDeadlines();
        } catch (Exception e) {
            log.error("❌ Lỗi khi chạy Job Deadline Check: {}", e.getMessage());
        }
    }

    // 3. Cơ chế Nới lỏng (Chạy vào 2h sáng mỗi ngày)
    @Scheduled(cron = "0 0 2 * * ?")
    public void runFallbackLogic() {
        log.info("⏰ [SCHEDULER] Tự động chạy Job Cơ chế nới lỏng...");
        try {
            backgroundJobService.applyFallbackLogic();
        } catch (Exception e) {
            log.error("❌ Lỗi khi chạy Job Fallback: {}", e.getMessage());
        }
    }
}