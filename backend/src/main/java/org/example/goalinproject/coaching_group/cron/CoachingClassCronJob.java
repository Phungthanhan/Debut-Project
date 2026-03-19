package org.example.goalinproject.coaching_group.cron;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.enrollment.enums.ClassStatus;
import org.example.goalinproject.enrollment.enums.ParticipationStatus;
import org.example.goalinproject.entity.ClassEntity;
import org.example.goalinproject.entity.ClassParticipation;
import org.example.goalinproject.entity.ClassSchedule;
import org.example.goalinproject.repository.ClassParticipationRepository;
import org.example.goalinproject.repository.ClassRepository;
import org.example.goalinproject.repository.ClassScheduleRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class CoachingClassCronJob {

    private final ClassRepository classRepository;
    private final ClassScheduleRepository classScheduleRepository;
    private final ClassParticipationRepository participationRepository;

    // Chạy mỗi 15 phút một lần
    @Scheduled(cron = "0 0/15 * * * *")
    @Transactional
    public void autoCompleteClasses() {
        log.info("[CRONJOB] Đang quét các lớp học đã qua thời gian kết thúc...");

        // 1. Tìm các lịch học đã qua EndTime nhưng lớp vẫn đang IN_PROGRESS hoặc OPEN
        List<ClassSchedule> pastSchedules = classScheduleRepository.findSchedulesPastEndTime(LocalDateTime.now());

        for (ClassSchedule schedule : pastSchedules) {
            ClassEntity clazz = classRepository.findById(schedule.getClassId()).orElse(null);

            if (clazz != null && clazz.getStatus() == ClassStatus.OPEN) {

                // Đổi trạng thái lớp thành COMPLETED
                clazz.setStatus(ClassStatus.COMPLETED);
                classRepository.save(clazz);

                // Đổi trạng thái toàn bộ học sinh trong lớp thành COMPLETED
                // 👉 CỰC KỲ QUAN TRỌNG: Trạng thái này sẽ trigger việc bắt học sinh làm Survey!
                List<ClassParticipation> participations = participationRepository.findByClassId(clazz.getId());
                for (ClassParticipation p : participations) {
                    p.setStatus(ParticipationStatus.COMPLETED);
                    participationRepository.save(p);
                }

                log.info("[CRONJOB] Lớp ID {} đã tự động chuyển sang COMPLETED.", clazz.getId());
            }
        }
    }
}
