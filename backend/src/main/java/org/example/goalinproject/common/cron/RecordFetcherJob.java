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
                if (schedule.getClassId() == null) continue;

                ClassEntity clazz = classRepo.findById(schedule.getClassId()).orElse(null);
                if (clazz == null || clazz.getGoogleEventId() == null || clazz.getCreateBy() == null) continue;

                Long adminId = userRepo.findByEmail(clazz.getCreateBy()).map(User::getId).orElse(null);

                if (adminId != null) {
                    // 🛠️ WORKSHOP VẪN DÙNG LOGIC CŨ LẤY 1 LINK
                    String recordUrl = googleMeetService.getRecordingUrlFromEvent(adminId, clazz.getGoogleEventId());
                    if (recordUrl != null && !recordUrl.isEmpty()) {
                        schedule.setRecordingUrl(recordUrl);
                        classScheduleRepo.save(schedule);
                        log.info("✅ [WORKSHOP] Đã lưu link Record cho Schedule ID: " + schedule.getId());
                    }
                }
            } catch (Exception e) {
                log.error("❌ [WORKSHOP] Lỗi xử lý Schedule ID {}: {}", schedule.getId(), e.getMessage());
            }
        }
    }

    // ==========================================
    // NHIỆM VỤ 2: QUÉT COACHING 1:1 (Có lọc phễu chống trùng lặp)
    // ==========================================
    private void fetchCoachingRecords(LocalDateTime start, LocalDateTime end) {
        List<CoachingSlot> slots = coachingSlotRepo.findByEndTimeBetweenAndRecordingUrlIsNull(start, end);

        for (CoachingSlot slot : slots) {
            try {
                if (slot.getSessionId() == null) continue;

                CoachingSession session = coachingSessionRepo.findById(slot.getSessionId()).orElse(null);
                if (session == null || session.getGoogleEventId() == null || session.getCreatedBy() == null) continue;

                Long adminId = userRepo.findByEmail(session.getCreatedBy()).map(User::getId).orElse(null);

                if (adminId != null) {
                    // 1. 🛠️ Lấy TẤT CẢ video từ Google Meet của Event Coaching này
                    List<String> allGoogleUrls = googleMeetService.getAllRecordingUrlsFromEvent(adminId, session.getGoogleEventId());

                    if (allGoogleUrls != null && !allGoogleUrls.isEmpty()) {

                        // 2. Lấy danh sách các Video ĐÃ ĐƯỢC LƯU ở các buổi học (Slot) trước đó
                        List<String> usedUrls = coachingSlotRepo.findBySessionIdAndRecordingUrlIsNotNull(session.getId())
                                .stream()
                                .map(CoachingSlot::getRecordingUrl)
                                .toList(); // Dùng .collect(Collectors.toList()) nếu dùng Java bản cũ

                        // 3. Lọc ra cái Video MỚI TINH (Chưa từng có trong Database)
                        String newRecordUrl = allGoogleUrls.stream()
                                .filter(url -> !usedUrls.contains(url))
                                .findFirst()
                                .orElse(null);

                        // 4. Lưu cái video mới đó vào Slot hiện tại
                        if (newRecordUrl != null) {
                            slot.setRecordingUrl(newRecordUrl);
                            coachingSlotRepo.save(slot);
                            log.info("✅ [COACHING] Đã lưu link Record mới nhất cho Slot ID: " + slot.getId());
                        }
                    }
                }
            } catch (Exception e) {
                log.error("❌ [COACHING] Lỗi xử lý Slot ID {}: {}", slot.getId(), e.getMessage());
            }
        }
    }
}