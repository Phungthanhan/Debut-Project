package org.example.goalinproject.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.repository.InvalidatedTokenRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
@RequiredArgsConstructor
@Slf4j
public class TokenCleanupService {

    private final InvalidatedTokenRepository invalidatedTokenRepository;

    /**
     * Chạy định kỳ mỗi 1 giờ (3600000 ms)
     * Cron job này sẽ xóa các token đã hết hạn khỏi bảng invalidated_tokens
     * để tránh bảng bị phình to (nặng) theo thời gian.
     */
    @Scheduled(fixedRate = 3600000)
    @Transactional
    public void cleanupExpiredTokens() {
        log.info("Bắt đầu dọn dẹp các token đã hết hạn trong bảng đen...");
        Date now = new Date();
        invalidatedTokenRepository.deleteByExpiryTimeBefore(now);
        log.info("Dọn dẹp hoàn tất!");
    }
}
