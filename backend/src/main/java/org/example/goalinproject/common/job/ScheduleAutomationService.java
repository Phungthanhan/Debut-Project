package org.example.goalinproject.common.job;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.entity.ClassSchedule;
import org.example.goalinproject.entity.CoachingSlot;
import org.example.goalinproject.repository.ClassScheduleRepository;
import org.example.goalinproject.repository.CoachingSlotRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ScheduleAutomationService {

    private final ClassScheduleRepository classScheduleRepository;
    private final CoachingSlotRepository coachingSlotRepository;

    @Scheduled(cron = "0 */15 * * * *")
    @Transactional
    public void autoCloseExpiredSchedules() {
        LocalDateTime now = LocalDateTime.now();
        log.info(">>> Bắt đầu quét các lớp học đã kết thúc lúc: {}", now);

        // 1. XỬ LÝ CLASS SCHEDULE
        // Tìm các lớp chưa completed và giờ kết thúc < hiện tại
        List<ClassSchedule> expiredClasses = classScheduleRepository.findByIsCompletedFalseAndEndTimeBefore(now);

        if (!expiredClasses.isEmpty()) {
            for (ClassSchedule schedule : expiredClasses) {
                schedule.setIsCompleted(true);
                // Có thể update thêm status = "COMPLETED" nếu entity có trường này
            }
            classScheduleRepository.saveAll(expiredClasses);
            log.info("Đã tự động hoàn thành {} lớp học.", expiredClasses.size());
        }

        // 2. XỬ LÝ COACHING SLOT (Nếu cần)
        // Ví dụ: CoachingSlot dùng status String chứ không phải boolean
        List<CoachingSlot> expiredSlots = coachingSlotRepository.findByStatusAndEndTimeBefore("SCHEDULED", now);
        if (!expiredSlots.isEmpty()) {
            for (CoachingSlot slot : expiredSlots) {
                slot.setStatus("COMPLETED");
            }
            coachingSlotRepository.saveAll(expiredSlots);
            log.info("Đã tự động hoàn thành {} slot coaching.", expiredSlots.size());
        }
    }
}
