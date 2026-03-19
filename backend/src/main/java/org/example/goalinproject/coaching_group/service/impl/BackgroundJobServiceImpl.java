package org.example.goalinproject.coaching_group.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.coaching_group.dto.response.DeadlineCheckJobResponse;
import org.example.goalinproject.coaching_group.dto.response.FallbackJobResponse;
import org.example.goalinproject.coaching_group.dto.response.MatchClassJobResponse;
import org.example.goalinproject.coaching_group.enums.BookingStatus;
import org.example.goalinproject.coaching_group.service.BackgroundJobService;
import org.example.goalinproject.enrollment.enums.ClassStatus;
import org.example.goalinproject.entity.ClassBooking;
import org.example.goalinproject.entity.ClassEntity;
import org.example.goalinproject.entity.CoachingPathway;
import org.example.goalinproject.repository.ClassBookingRepository;
import org.example.goalinproject.repository.ClassRepository;
import org.example.goalinproject.repository.CoachingPathwayRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class BackgroundJobServiceImpl implements BackgroundJobService {

    private final ClassRepository classRepository;
    private final ClassBookingRepository classBookingRepository;

    // TIÊM THÊM REPO GÓI LỘ TRÌNH ĐỂ LẤY SĨ SỐ MIN/MAX
    private final CoachingPathwayRepository pathwayRepository;

    // =======================================================================
    // JOB 7.1: TRỢ LÝ MÁY HỌC GOM LỚP ĐỀ XUẤT (PROPOSED MATCHING)
    // =======================================================================
    @Override
    @Transactional
    public MatchClassJobResponse matchClasses() {
        log.info("[CRON JOB] Bắt đầu tiến trình Auto-Matching (Gom Đề Xuất)...");
        int matchCount = 0;
        int newDraftClassesCount = 0;

        // 1. Quét toàn bộ học sinh đang nằm trong Bể chờ
        List<ClassBooking> waitingPool = classBookingRepository.findByStatus(BookingStatus.WAITING);

        // 2. Nhóm học sinh lại theo 2 tiêu chí: Cùng Gói Lộ Trình (Pathway) + Cùng Buổi học (Session Index)
        // Key map = "pathwayId_sessionIndex"
        Map<String, List<ClassBooking>> groupedBookings = waitingPool.stream()
                .filter(b -> b.getPathwayId() != null && b.getTargetSessionIndex() != null)
                .collect(Collectors.groupingBy(b -> b.getPathwayId() + "_" + b.getTargetSessionIndex()));

        // 3. Xử lý từng nhóm
        for (Map.Entry<String, List<ClassBooking>> entry : groupedBookings.entrySet()) {
            List<ClassBooking> pool = entry.getValue();
            if (pool.isEmpty()) continue;

            Long pathwayId = pool.get(0).getPathwayId();
            Long blueprintId = pool.get(0).getBlueprintId(); // Cùng buổi thì chắc chắn cùng blueprint
            Integer sessionIndex = pool.get(0).getTargetSessionIndex();

            CoachingPathway pathway = pathwayRepository.findById(pathwayId).orElse(null);
            if (pathway == null) continue;

            int minStudents = pathway.getMinStudents() != null ? pathway.getMinStudents() : 6;
            int maxStudents = pathway.getMaxStudents() != null ? pathway.getMaxStudents() : 12;

            // 4. Thuật toán cắt nhóm: Cứ đủ minStudents là cắt thành 1 Lớp DRAFT
            while (pool.size() >= minStudents) {
                // Lấy tối đa maxStudents cho 1 lớp
                int takeCount = Math.min(pool.size(), maxStudents);
                List<ClassBooking> matchedChunk = pool.subList(0, takeCount);

                // Tạo LỚP ĐỀ XUẤT (DRAFT)
                ClassEntity draftClass = new ClassEntity();
                draftClass.setStatus(ClassStatus.DRAFT); // Trạng thái nháp, chờ Admin duyệt
                draftClass.setBlueprintId(blueprintId);
                draftClass.setTargetStudentCount(maxStudents);
                draftClass.setTitle("Đề xuất: " + pathway.getName() + " - Buổi " + sessionIndex);
                draftClass = classRepository.save(draftClass);
                newDraftClassesCount++;

                // Chuyển trạng thái học sinh sang "PROPOSED_MATCH" để khóa lại
                for (ClassBooking booking : matchedChunk) {
                    booking.setMatchedClassId(draftClass.getId());
                    booking.setStatus(BookingStatus.PROPOSED_MATCH);
                    classBookingRepository.save(booking);
                    matchCount++;
                    log.info("Auto-matched User {} into DRAFT Class {}", booking.getStudentId(), draftClass.getId());
                }

                // Xóa những em đã được ghép khỏi danh sách chờ của vòng lặp này
                pool.subList(0, takeCount).clear();
            }
        }

        log.info("[CRON JOB] Matching hoàn tất. Tạo {} lớp đề xuất cho {} học sinh.", newDraftClassesCount, matchCount);
        return MatchClassJobResponse.builder().totalNewMatches(matchCount).build();
    }

    // =======================================================================
    // JOB 7.2: CƠ CHẾ NỚI LỎNG (FALLBACK)
    // =======================================================================
    @Override
    @Transactional
    public FallbackJobResponse applyFallbackLogic() {
        log.info("[CRON JOB] Đang chạy thuật toán Nới lỏng (Fallback)...");
        // Giữ nguyên logic của bác, hoặc sau này nâng cấp thành:
        // Quét các Lớp DRAFT tồn tại quá 3 ngày mà chưa được Admin duyệt -> Thông báo nhắc nhở Admin.
        return FallbackJobResponse.builder()
                .notificationsSent(0)
                .classesUpscaled(0)
                .build();
    }

    // =======================================================================
    // JOB 7.3: QUÉT PHẠT HẠN CHÓT (DEADLINE CHECK)
    // =======================================================================
    @Override
    @Transactional
    public DeadlineCheckJobResponse checkDeadlines() {
        log.info("[CRON JOB] Đang quét các trường hợp vi phạm hạn chót thanh toán...");

        int kickedCount = 0;
        int promotedCount = 0;

        // Mốc thời gian: 24h
        LocalDateTime deadlineTime = LocalDateTime.now().minusHours(24);

        // Tìm học sinh đã được duyệt lớp (MATCHED) nhưng không chịu đóng 70% tiền
        // Lưu ý: Bác cần định nghĩa hàm findExpiredMatches trong Repo để tìm đúng status = MATCHED và updated_at < deadlineTime
        List<ClassBooking> expiredBookings = classBookingRepository.findExpiredMatches(deadlineTime);

        for (ClassBooking booking : expiredBookings) {

            // Trả học sinh về Bể chờ
            booking.setStatus(BookingStatus.WAITING);
            booking.setMatchedClassId(null);
            classBookingRepository.save(booking);
            kickedCount++;

            log.info("Kicked User {} back to WAITING pool due to 24h unpaid deadline.", booking.getStudentId());
        }

        // TODO: Viết thêm 1 vòng lặp để quét HẠN CHÓT LÀM KHẢO SÁT (Survey Deadline)
        // Nếu quá hạn làm Survey -> Ép Tag mặc định -> Đẩy vào WAITING pool của chặng tiếp theo.

        return DeadlineCheckJobResponse.builder()
                .usersKicked(kickedCount)
                .waitlistPromoted(promotedCount)
                .build();
    }
}