package org.example.goalinproject.coaching_group.cron;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.coaching_group.service.BackgroundJobService;
import org.example.goalinproject.enrollment.enums.ClassStatus;
import org.example.goalinproject.enrollment.enums.ParticipationStatus;
import org.example.goalinproject.entity.ClassEntity;
import org.example.goalinproject.entity.ClassParticipation;
import org.example.goalinproject.entity.ClassSchedule;
import org.example.goalinproject.repository.*;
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
    private final InstructorAvailabilityRepository instructorAvailabilityRepository;
    private final WalletOtpRepository otpRepository;
    private final BackgroundJobService backgroundJobService;
    // Chạy mỗi 15 phút một lần
    @Scheduled(cron = "0 0/1 * * * *")
    @Transactional
    public void autoCompleteClasses() {
        log.info("[CRONJOB] Đang quét các lớp học đã qua thời gian kết thúc...");

        // 1. Tìm các lịch học đã qua EndTime nhưng lớp vẫn đang IN_PROGRESS hoặc OPEN
        List<ClassSchedule> pastSchedules = classScheduleRepository.findSchedulesPastEndTime(LocalDateTime.now());
        boolean hasCompletedClasses = false;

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
                hasCompletedClasses = true;
            }
        }

        // 🔥 KÍCH HOẠT DÂY CHUYỀN RÃ LỚP NGAY SAU KHI CÓ LỚP KẾT THÚC
        if (hasCompletedClasses) {
            log.info("[CRONJOB LIFECYCLE] 2. Bắt đầu kích hoạt Động cơ Rã lớp (Splitting Engine)...");
            try {
                backgroundJobService.executeClassSplitting();
            } catch (Exception e) {
                log.error("❌ [CRONJOB] Lỗi khi chạy Động cơ Rã lớp: ", e);
            }
        } else {
            log.info("[CRONJOB LIFECYCLE] Không có lớp nào mới kết thúc. Bỏ qua bước rã lớp.");
        }
    }

    // =======================================================================
    // JOB 2: DỌN RÁC LỊCH RẢNH CỦA GIẢNG VIÊN (Chạy vào 2h sáng mỗi ngày)
    // =======================================================================
    @Scheduled(cron = "0 0 2 * * ?")
    @Transactional
    public void cleanUpInstructorAvailabilities() {
        log.info("🧹 [CRONJOB] Bắt đầu dọn dẹp lịch rảnh (Availability) đã qua hạn...");

        try {
            // Xóa tất cả các slot có thời gian kết thúc trước thời điểm hiện tại
            int deletedCount = instructorAvailabilityRepository.deletePastAvailabilities(LocalDateTime.now());
            log.info("🧹 [CRONJOB] Đã dọn dẹp thành công {} bản ghi lịch rảnh rác.", deletedCount);
        } catch (Exception e) {
            log.error("❌ [CRONJOB] Lỗi khi dọn dẹp lịch rảnh: ", e);
        }
    }

    @Scheduled(cron = "0 0 2 * * ?")
    @Transactional
    public void cleanUpWalletOtp(){
        log.info("[CRON JOB] Bắt đầu dọn dẹp otp ví đã qua hạn");
        try {
            // Xóa tất cả các slot có thời gian kết thúc trước thời điểm hiện tại
            int deletedCount = otpRepository.deleteExpiredOtps(LocalDateTime.now());
            log.info("🧹 [CRONJOB] Đã dọn dẹp thành công {} bản ghi lịch rảnh rác.", deletedCount);
        } catch (Exception e) {
            log.error("❌ [CRONJOB] Lỗi khi dọn dẹp lịch rảnh: ", e);
        }
    }
}
