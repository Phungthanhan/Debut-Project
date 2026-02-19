package org.example.goalinproject.class_service_management.service;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.enrollment.enums.ClassStatus;
import org.example.goalinproject.entity.ClassEntity;
import org.example.goalinproject.entity.ClassChangeLog;
import org.example.goalinproject.repository.ClassChangeLogRepository;
import org.example.goalinproject.repository.ClassRepository;
import org.example.goalinproject.repository.ClassParticipationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ClassDeadlineScheduler {

    private final ClassRepository classRepository;
    private final ClassParticipationRepository participationRepository;
    private final ClassChangeLogRepository logRepository;

    // 🔥 Inject Service Thông báo
    private final NotificationService notificationService;

    private static final Logger logger = LoggerFactory.getLogger(ClassDeadlineScheduler.class);

    // ⏰ Chạy mỗi 1 tiếng một lần (3600000 ms)
//    @Scheduled(fixedRate = 3600000)
     @Scheduled(fixedRate = 10000) // Bật dòng này khi muốn test nhanh (10s/lần)
    @Transactional
    public void scanExpiredClasses() {
        logger.info("🤖 [Scheduler] Bắt đầu quét các lớp đến hạn đăng ký...");

        LocalDateTime now = LocalDateTime.now();

        // 1. Tìm các lớp đang OPEN mà đã quá hạn Deadline
        List<ClassEntity> expiredClasses = classRepository.findExpiredOpenClasses(now);

        if (expiredClasses.isEmpty()) {
            logger.info("-> Không có lớp nào hết hạn.");
            return;
        }

        for (ClassEntity clazz : expiredClasses) {
            // 2. Đếm số lượng học viên hiện tại
            long currentStudents = participationRepository.countCurrentStudents(clazz.getId());
            long target = clazz.getTargetStudentCount() != null ? clazz.getTargetStudentCount() : 0;

            logger.info("-> Checking Class ID {}: Current={} / Target={}", clazz.getId(), currentStudents, target);

            // 3. Logic xử lý
            if (currentStudents >= target) {
                // Trường hợp A: Đã đủ người -> Tự động chốt lớp (CONFIRMED) luôn cho tiện
                logger.info("   => ĐỦ NGƯỜI -> Tự động CONFIRMED.");
                updateClassStatus(clazz, ClassStatus.CONFIRMED, "CONFIRMED (Auto - Đủ người)");
            } else {
                // Trường hợp B: Thiếu người -> Chuyển sang PENDING_DECISION (Chờ sếp duyệt)
                logger.info("   => THIẾU NGƯỜI -> Chuyển PENDING_DECISION.");
                updateClassStatus(clazz, ClassStatus.PENDING_DECISION, "PENDING_DECISION (Auto - Thiếu người)");

                // 🔥 GỌI THÔNG BÁO CHO ADMIN/OPERATOR
                notificationService.notifyAdminPendingClass(clazz);
            }
        }
    }

    // Hàm phụ để update và ghi log cho gọn
    private void updateClassStatus(ClassEntity clazz, ClassStatus newStatus, String logReason) {
        String oldStatus = clazz.getStatus().name();

        clazz.setStatus(newStatus);
        classRepository.save(clazz);

        // Ghi Log hệ thống
        ClassChangeLog log = ClassChangeLog.builder()
                .classId(clazz.getId())
                .editorId(0L) // 0L là System
                .editorName("System Scheduler")
                .actionType("AUTO_UPDATE")
                .fieldChanged("Trạng thái")
                .oldValue(oldStatus)
                .newValue(logReason)
                .timestamp(LocalDateTime.now())
                .build();
        logRepository.save(log);
    }
}