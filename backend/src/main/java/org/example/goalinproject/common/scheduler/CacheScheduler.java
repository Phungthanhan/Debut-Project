package org.example.goalinproject.common.scheduler;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;

@Component
@EnableScheduling
@Slf4j
public class CacheScheduler {

    // Chạy mỗi 10 phút (600.000 ms) một lần
    // allEntries = true: Xóa sạch mọi số liệu cũ trong cache "template_stats"
    @Scheduled(fixedRate = 600000)
    @CacheEvict(value = "template_stats", allEntries = true)
    public void clearStatsCache() {
        log.info("🧹 Đã dọn dẹp Cache thống kê DISC (10 phút/lần) để cập nhật số liệu mới.");
    }
}
