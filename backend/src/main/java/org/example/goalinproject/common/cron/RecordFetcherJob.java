package org.example.goalinproject.common.cron;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.common.gg_meet.GoogleMeetService;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.repository.*;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class RecordFetcherJob {
    private final ClassScheduleRepository classScheduleRepo;
    private final ClassRepository classRepo;
    private final UserRepository userRepo;
    private final GoogleMeetService googleMeetService;
    private final CoachingSlotRepository coachingSlotRepo;
    private final CoachingSessionRepository coachingSessionRepo;

    @Scheduled(cron = "0 0/30 * * * ?")
    //0 * * * * ?
    //0 0/30 * * * ?
    public void fetchMeetRecordings() {
        log.info("🤖 [CRON-JOB] Đang quét link Google Meet Record cho TẤT CẢ các lớp...");

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime yesterday = now.minusHours(24);

        // Quét cả 2 luồng
        fetchWorkshopRecords(yesterday, now);
        fetchCoachingRecords(yesterday, now);
    }

    // ==========================================
    // NHIỆM VỤ 1: QUÉT WORKSHOP (Lớp đại trà)
    // ==========================================
    private void fetchWorkshopRecords(LocalDateTime start, LocalDateTime end) {
        List<ClassSchedule> schedules = classScheduleRepo.findByEndTimeBetweenAndRecordingUrlIsNull(start, end);

        for (ClassSchedule schedule : schedules) {
            try {
                // 🔥 SỬA: Kiểm tra GoogleEventId nằm trên SCHEDULE, không phải clazz!
                if (schedule.getGoogleEventId() == null) continue;

                // 🔥 SỬA: Truyền null vào adminId vì Bot là người tạo phòng
                String recordUrl = googleMeetService.getRecordingUrlFromEvent(null, schedule.getGoogleEventId());

                if (recordUrl != null && !recordUrl.isEmpty()) {
                    schedule.setRecordingUrl(recordUrl);
                    classScheduleRepo.save(schedule);
                    log.info("✅ [WORKSHOP] Đã lưu link Record cho Schedule ID: " + schedule.getId());
                }
            } catch (Exception e) {
                log.error("❌ [WORKSHOP] Lỗi xử lý Schedule ID {}: {}", schedule.getId(), e.getMessage());
            }
        }
    }

    // ==========================================
    // NHIỆM VỤ 2: QUÉT COACHING 1:1
    // ==========================================
    private void fetchCoachingRecords(LocalDateTime start, LocalDateTime end) {
        List<CoachingSlot> slots = coachingSlotRepo.findByEndTimeBetweenAndRecordingUrlIsNull(start, end);

        for (CoachingSlot slot : slots) {
            try {
                // 🔥 SỬA: Kiểm tra GoogleEventId nằm trên SLOT, không phải session!
                if (slot.getGoogleEventId() == null) continue;

                // 🔥 SỬA: Truyền null vào adminId
                List<String> allGoogleUrls = googleMeetService.getAllRecordingUrlsFromEvent(null, slot.getGoogleEventId());

                if (allGoogleUrls != null && !allGoogleUrls.isEmpty()) {

                    // Logic chống trùng lặp giữ nguyên
                    List<String> usedUrls = coachingSlotRepo.findBySessionIdAndRecordingUrlIsNotNull(slot.getSessionId())
                            .stream()
                            .map(CoachingSlot::getRecordingUrl)
                            .toList();

                    String newRecordUrl = allGoogleUrls.stream()
                            .filter(url -> !usedUrls.contains(url))
                            .findFirst()
                            .orElse(null);

                    if (newRecordUrl != null) {
                        slot.setRecordingUrl(newRecordUrl);
                        coachingSlotRepo.save(slot);
                        log.info("✅ [COACHING] Đã lưu link Record mới nhất cho Slot ID: " + slot.getId());
                    }
                }
            } catch (Exception e) {
                log.error("❌ [COACHING] Lỗi xử lý Slot ID {}: {}", slot.getId(), e.getMessage());
            }
        }
    }
}