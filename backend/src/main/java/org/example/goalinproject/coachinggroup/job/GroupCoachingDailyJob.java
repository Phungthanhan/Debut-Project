package org.example.goalinproject.coachinggroup.job;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.coachinggroup.service.GroupCoachingService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class GroupCoachingDailyJob {

    private final GroupCoachingService groupCoachingService;

    /**
     * Cron Expression: "0 0 0 * * *"
     * Ý nghĩa: Chạy vào đúng 00:00:00 mỗi đêm.
     */
    @Scheduled(cron = "0 0 0 * * *")
    public void runDailyGroupCoachingJobs() {
        log.info("--- [START] CRON JOB: QUÉT HOÀN TIỀN & NHẮC PHÍ HÀNG NGÀY ---");

        try {
            // Gọi sang Service xử lý logic mà mình đã viết
            groupCoachingService.processDailyJobs();
            log.info("--- [END] CRON JOB HOÀN TẤT THÀNH CÔNG ---");
        } catch (Exception e) {
            log.error("!!! [ERROR] CRON JOB GẶP LỖI: {}", e.getMessage());
        }
    }

    /**
     * Nếu sếp muốn test nhanh mà không đợi đến nửa đêm,
     * hãy dùng: fixedDelay = 60000 (Chạy lại sau mỗi 1 phút)
     */
    // @Scheduled(fixedDelay = 60000)
    // public void testJob() { ... }
}
