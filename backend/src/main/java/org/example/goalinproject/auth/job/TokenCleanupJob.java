package org.example.goalinproject.auth.job;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.repository.InvalidatedTokenRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Date;

@Slf4j
@Component
@RequiredArgsConstructor
public class TokenCleanupJob {

    private final InvalidatedTokenRepository invalidatedTokenRepository;

    /**
     * Chạy mỗi 1 giờ
     * Dọn dẹp các JWT đã hết hạn trong blacklist
     */
    @Scheduled(fixedRate = 60 * 60 * 1000)
    @Transactional
    public void cleanupExpiredTokens() {
        log.info("[TOKEN CLEANUP] Start cleanup expired invalidated tokens");
        invalidatedTokenRepository.deleteByExpiryTimeBefore(new Date());
        log.info("[TOKEN CLEANUP] Cleanup finished");
    }
}

