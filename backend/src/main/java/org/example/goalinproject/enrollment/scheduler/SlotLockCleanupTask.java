package org.example.goalinproject.enrollment.scheduler;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.repository.SlotLockRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class SlotLockCleanupTask {

    private final SlotLockRepository slotLockRepository;

    // Chạy mỗi 1 phút một lần
    @Scheduled(fixedRate = 60000)
    @Transactional
    public void cleanupExpiredLocks() {
        // Xóa tất cả các lock có expiredAt < giờ hiện tại
        slotLockRepository.deleteByExpiredAtBefore(LocalDateTime.now());
        // System.out.println("Đã dọn dẹp các slot lock hết hạn.");
    }
}