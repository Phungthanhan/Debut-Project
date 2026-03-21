package org.example.goalinproject.coaching_group.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.coaching_group.dto.response.DeadlineCheckJobResponse;
import org.example.goalinproject.coaching_group.dto.response.FallbackJobResponse;
import org.example.goalinproject.coaching_group.dto.response.MatchClassJobResponse;
import org.example.goalinproject.coaching_group.enums.BookingStatus;
import org.example.goalinproject.coaching_group.service.BackgroundJobService;
import org.example.goalinproject.enrollment.enums.ClassStatus;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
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
    private final BlueprintMatchingTagRepository blueprintMatchingTagRepository;
    private final TagRepository tagRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final BookingTimeSlotRepository bookingTimeSlotRepository;
    // ... các repo cũ ...
    private final UserTagRepository userTagRepository;
    private final ClassTypeRepository classTypeRepository;

    // =======================================================================
    // JOB 7.1: TRỢ LÝ MÁY HỌC GOM LỚP ĐỀ XUẤT (PROPOSED MATCHING)
    // =======================================================================
    // Bác nhớ tiêm (Inject) thêm 2 Repo này ở đầu class nhé:
    // private final BlueprintMatchingTagRepository blueprintMatchingTagRepository;
    // private final TagRepository tagRepository;
    // private final StudentProfileRepository studentProfileRepository; // (Dùng để lấy DISC/Tag của học sinh)

    // =======================================================================
    // JOB 7.1: TRỢ LÝ MÁY HỌC GOM LỚP ĐỀ XUẤT (SMART MATCHING 100% REAL)
    // =======================================================================
    @Override
    @Transactional
    public MatchClassJobResponse matchClasses() {
        log.info("🤖 [AI MATCHER] Bắt đầu tiến trình Smart Auto-Matching (Real Algorithm)...");
        int matchCount = 0;
        int newDraftClassesCount = 0;

        ClassType groupCoachingType = classTypeRepository.findByCode(org.example.goalinproject.enrollment.enums.EClassType.GROUP_COACHING)
                .orElseThrow(() -> new RuntimeException("Lỗi hệ thống: Không tìm thấy loại lớp GROUP_COACHING"));
        Long targetTypeId = groupCoachingType.getId();

        // 1. Quét học sinh đang ở Bể chờ
        List<ClassBooking> waitingPool = classBookingRepository.findStudentsForAiMatching();
        if (waitingPool.isEmpty()) {
            log.info("🤖 [AI MATCHER] Bể chờ trống. Kết thúc Job.");
            return MatchClassJobResponse.builder().totalNewMatches(0).build();
        }

        // 2. Nhóm học sinh theo [PathwayId_SessionIndex]
        Map<String, List<ClassBooking>> groupedBySession = waitingPool.stream()
                .filter(b -> b.getPathwayId() != null && b.getTargetSessionIndex() != null)
                .collect(Collectors.groupingBy(b -> b.getPathwayId() + "_" + b.getTargetSessionIndex()));

        // BƯỚC 3: XỬ LÝ GHÉP LỚP THÔNG MINH CHO TỪNG CHẶNG HỌC
        for (Map.Entry<String, List<ClassBooking>> entry : groupedBySession.entrySet()) {
            List<ClassBooking> sessionPool = entry.getValue();
            Long pathwayId = sessionPool.get(0).getPathwayId();
            Integer sessionIndex = sessionPool.get(0).getTargetSessionIndex();
            Long blueprintId = sessionPool.get(0).getBlueprintId();

            CoachingPathway pathway = pathwayRepository.findById(pathwayId).orElse(null);
            if (pathway == null) continue;

            int minStudents = pathway.getMinStudents() != null ? pathway.getMinStudents() : 6;
            int maxStudents = pathway.getMaxStudents() != null ? pathway.getMaxStudents() : 12;

            // 🔥 OVERBOOKING CHO BUỔI 1 (Cho lố 3 em)
            int overbookBuffer = (sessionIndex == 1) ? 3 : 0;
            int effectiveMaxStudents = maxStudents + overbookBuffer;

            // --- 3.1. LẤY RỔ THẺ "MATCHING TAGS" CỦA BLUEPRINT NÀY ---
            List<Long> requiredTagIds = blueprintMatchingTagRepository.findTagIdsByBlueprintId(blueprintId);
            List<String> blueprintTags = requiredTagIds.isEmpty() ? new ArrayList<>() :
                    tagRepository.findAllById(requiredTagIds)
                            .stream().map(Tag::getTagKey).collect(Collectors.toList());

            // --- 3.2. LẤY RỔ THẺ & LỊCH RẢNH CỦA HỌC SINH ---
            List<Long> studentIdsInPool = sessionPool.stream().map(ClassBooking::getStudentId).collect(Collectors.toList());
            List<Long> bookingIdsInPool = sessionPool.stream().map(ClassBooking::getId).collect(Collectors.toList());

            List<UserTag> dynamicUserTags = userTagRepository.findByUserIdIn(studentIdsInPool);
            List<Long> activeTagIds = dynamicUserTags.stream().map(UserTag::getTagId).collect(Collectors.toList());
            Map<Long, String> tagIdToKeyMap = activeTagIds.isEmpty() ? Map.of() :
                    tagRepository.findAllById(activeTagIds).stream()
                            .collect(Collectors.toMap(Tag::getId, Tag::getTagKey));

            Map<Long, List<String>> userDynamicTagsMap = dynamicUserTags.stream()
                    .collect(Collectors.groupingBy(
                            UserTag::getUserId,
                            Collectors.mapping(ut -> tagIdToKeyMap.getOrDefault(ut.getTagId(), ""), Collectors.toList())
                    ));

            Map<Long, List<String>> studentTagsMap = studentProfileRepository.findByUserIdIn(studentIdsInPool)
                    .stream()
                    .collect(Collectors.toMap(
                            profile -> profile.getUser().getId(),
                            profile -> {
                                Long uid = profile.getUser().getId();
                                List<String> tags = new ArrayList<>();
                                if (profile.getLatestDiscType() != null) tags.add("DISC_" + profile.getLatestDiscType());
                                if (profile.getTargetType() != null) tags.add(profile.getTargetType());
                                tags.addAll(userDynamicTagsMap.getOrDefault(uid, new ArrayList<>()));
                                return tags;
                            },
                            (existing, replacement) -> existing
                    ));

            Map<Long, List<BookingTimeSlot>> timeSlotsMap = bookingTimeSlotRepository.findByBookingIdIn(bookingIdsInPool)
                    .stream()
                    .collect(Collectors.groupingBy(BookingTimeSlot::getBookingId));

            // --- 3.3. PHÂN LOẠI HỌC SINH VÀO CÁC "CHẬU" (CLUSTERS) ---
            Map<String, List<ClassBooking>> clusters = sessionPool.stream().collect(Collectors.groupingBy(booking -> {
                List<BookingTimeSlot> mySlots = timeSlotsMap.getOrDefault(booking.getId(), new ArrayList<>());
                String timeSlotKey = "FLEXIBLE_TIME";
                if (!mySlots.isEmpty()) {
                    BookingTimeSlot firstSlot = mySlots.get(0);
                    timeSlotKey = firstSlot.getDayOfWeek().name() + "_" + firstSlot.getTimeSlot();
                }

                List<String> myTags = studentTagsMap.getOrDefault(booking.getStudentId(), new ArrayList<>());
                String dominantTag = "MIXED";

                for (String bTag : blueprintTags) {
                    if (myTags.contains(bTag)) {
                        dominantTag = bTag;
                        break;
                    }
                }
                return timeSlotKey + " | Nhóm: " + dominantTag;
            }));

            // --- 3.4. CẮT BÁNH (CHUNKING) VÀ TỐI ƯU HÓA SĨ SỐ ---
            for (Map.Entry<String, List<ClassBooking>> clusterEntry : clusters.entrySet()) {
                String clusterRuleName = clusterEntry.getKey();
                List<ClassBooking> cluster = clusterEntry.getValue();

                // 🔥 CHIẾN THUẬT 1: TOP-UP (NHỒI THÊM VÀO LỚP NHÁP CŨ)
                List<ClassEntity> existingDrafts = classRepository.findByBlueprintIdAndStatus(blueprintId, ClassStatus.DRAFT);

                for (ClassEntity draft : existingDrafts) {
                    if (draft.getTitle() != null && draft.getTitle().contains(clusterRuleName)) {
                        int currentSize = classBookingRepository.findByMatchedClassId(draft.getId()).size();

                        // Dùng Sĩ số Overbook để tính Slot trống
                        int availableSlots = effectiveMaxStudents - currentSize;

                        while (availableSlots > 0 && !cluster.isEmpty()) {
                            ClassBooking booking = cluster.remove(0);
                            booking.setMatchedClassId(draft.getId());
                            booking.setStatus(BookingStatus.PROPOSED_MATCH);
                            classBookingRepository.save(booking);

                            matchCount++;
                            availableSlots--;
                            log.info("🤖 [TOP-UP] Đã 'nhồi' thêm User {} vào Lớp Nháp cũ ID: {}", booking.getStudentId(), draft.getId());
                        }
                    }
                }

                // 🔥 CHIẾN THUẬT 2: CREATE (NẾU CÒN THỪA NGƯỜI ĐỦ CHUẨN THÌ MỚI ĐẺ LỚP MỚI)
                while (cluster.size() >= minStudents) {
                    // Dùng mức Overbook để cắt cụm (Nếu là Buổi 1 sẽ bốc lố 3 mạng)
                    int takeCount = Math.min(cluster.size(), effectiveMaxStudents);
                    List<ClassBooking> matchedChunk = new ArrayList<>(cluster.subList(0, takeCount));

                    ClassEntity draftClass = new ClassEntity();
                    draftClass.setStatus(ClassStatus.DRAFT);
                    draftClass.setBlueprintId(blueprintId);

                    // Mục tiêu lưu xuống DB vẫn là số gốc (Max), không lưu số Overbook
                    draftClass.setTargetStudentCount(maxStudents);
                    draftClass.setTitle(String.format("Đề xuất: %s (Buổi %d) - [%s]", pathway.getName(), sessionIndex, clusterRuleName));

                    // 🔥 BƠM ĐẦY ĐỦ THÔNG SỐ VÀO LỚP NHÁP
                    draftClass.setClassTypeId(targetTypeId);
                    draftClass.setServiceId(pathway.getId());
                    draftClass.setPrice(pathway.getPrice());
                    draftClass.setRequiresPaymentBeforeConfirm(true);

                    draftClass = classRepository.save(draftClass);
                    newDraftClassesCount++;

                    for (ClassBooking booking : matchedChunk) {
                        booking.setMatchedClassId(draftClass.getId());
                        booking.setStatus(BookingStatus.PROPOSED_MATCH);
                        classBookingRepository.save(booking);
                        matchCount++;
                        log.info("🤖 [NEW CLASS] Gắp User {} vào lớp mới ID: {}", booking.getStudentId(), draftClass.getId());
                    }

                    // Cắt bỏ những em đã được gắp khỏi cụm
                    cluster.subList(0, takeCount).clear();
                }
            }
        }

        log.info("🤖 [AI MATCHER] Hoàn tất. Đã đẻ ra {} lớp nháp chứa {} học sinh.", newDraftClassesCount, matchCount);
        return MatchClassJobResponse.builder()
                .totalNewMatches(matchCount)
                .build();
    }

    // =======================================================================
    // JOB 7.2: CƠ CHẾ NỚI LỎNG (FALLBACK LOGIC)
    // =======================================================================
    @Override
    @Transactional
    public FallbackJobResponse applyFallbackLogic() {
        log.info("🆘 [CRON JOB] Đang chạy thuật toán Nới lỏng (Fallback)...");
        int classesUpscaled = 0;
        int notificationsSent = 0;

        ClassType groupCoachingType = classTypeRepository.findByCode(org.example.goalinproject.enrollment.enums.EClassType.GROUP_COACHING)
                .orElseThrow(() -> new RuntimeException("Lỗi hệ thống: Không tìm thấy loại lớp GROUP_COACHING"));
        Long targetTypeId = groupCoachingType.getId();

        // 1. Tìm các học sinh đã nằm ở bể chờ QUÁ 3 NGÀY
        LocalDateTime threeDaysAgo = LocalDateTime.now().minusDays(3);
        List<ClassBooking> longWaitingPool = classBookingRepository.findByStatusAndUpdatedAtBefore(BookingStatus.WAITING, threeDaysAgo);

        if (longWaitingPool.isEmpty()) {
            log.info("🆘 [CRON JOB] Không có học sinh nào chờ quá lâu. Bỏ qua Fallback.");
            return FallbackJobResponse.builder().classesUpscaled(0).notificationsSent(0).build();
        }

        // 2. Nhóm lại theo Chặng học (Giống hệt bước 2 của matchClasses)
        Map<String, List<ClassBooking>> groupedBySession = longWaitingPool.stream()
                .filter(b -> b.getPathwayId() != null && b.getTargetSessionIndex() != null)
                .collect(Collectors.groupingBy(b -> b.getPathwayId() + "_" + b.getTargetSessionIndex()));

        for (Map.Entry<String, List<ClassBooking>> entry : groupedBySession.entrySet()) {
            List<ClassBooking> sessionPool = entry.getValue();
            Long pathwayId = sessionPool.get(0).getPathwayId();
            Integer sessionIndex = sessionPool.get(0).getTargetSessionIndex();
            Long blueprintId = sessionPool.get(0).getBlueprintId();

            CoachingPathway pathway = pathwayRepository.findById(pathwayId).orElse(null);
            if (pathway == null) continue;

            // 🔥 BƯỚC ĐỘT PHÁ: NỚI LỎNG SĨ SỐ MINIMUM (VD: Từ 6 xuống 4)
            int relaxedMinStudents = Math.max((pathway.getMinStudents() != null ? pathway.getMinStudents() : 6) - 2, 1);
            int maxStudents = pathway.getMaxStudents() != null ? pathway.getMaxStudents() : 12;

            // Để đơn giản logic Fallback (vì tụi nó chờ lâu quá rồi), ta KHÔNG CẦN NHÌN TAG NỮA, chỉ gom theo Giờ Rảnh
            List<Long> bookingIdsInPool = sessionPool.stream().map(ClassBooking::getId).collect(Collectors.toList());
            Map<Long, List<BookingTimeSlot>> timeSlotsMap = bookingTimeSlotRepository.findByBookingIdIn(bookingIdsInPool)
                    .stream()
                    .collect(Collectors.groupingBy(BookingTimeSlot::getBookingId));

            Map<String, List<ClassBooking>> clusters = sessionPool.stream().collect(Collectors.groupingBy(booking -> {
                List<BookingTimeSlot> mySlots = timeSlotsMap.getOrDefault(booking.getId(), new ArrayList<>());
                if (!mySlots.isEmpty()) {
                    BookingTimeSlot firstSlot = mySlots.get(0);
                    return firstSlot.getDayOfWeek().name() + "_" + firstSlot.getTimeSlot();
                }
                return "FLEXIBLE_TIME";
            }));

            for (Map.Entry<String, List<ClassBooking>> clusterEntry : clusters.entrySet()) {
                String timeSlotKey = clusterEntry.getKey();
                List<ClassBooking> cluster = clusterEntry.getValue();

                // Dùng sĩ số nới lỏng (relaxedMinStudents) để cắt lớp
                while (cluster.size() >= relaxedMinStudents) {
                    int takeCount = Math.min(cluster.size(), maxStudents);
                    List<ClassBooking> matchedChunk = new ArrayList<>(cluster.subList(0, takeCount));

                    ClassEntity draftClass = new ClassEntity();
                    draftClass.setStatus(ClassStatus.DRAFT);
                    draftClass.setBlueprintId(blueprintId);
                    draftClass.setTargetStudentCount(maxStudents);
                    // Đánh dấu chữ "FALLBACK" để Admin biết lớp này bị nới lỏng sĩ số/tag
                    draftClass.setTitle(String.format("Đề xuất (FALLBACK): %s (Buổi %d) - [%s]", pathway.getName(), sessionIndex, timeSlotKey));
                    draftClass.setClassTypeId(targetTypeId);
                    draftClass.setRequiresPaymentBeforeConfirm(true);
                    draftClass = classRepository.save(draftClass);
                    classesUpscaled++;

                    for (ClassBooking booking : matchedChunk) {
                        booking.setMatchedClassId(draftClass.getId());
                        booking.setStatus(BookingStatus.PROPOSED_MATCH);
                        classBookingRepository.save(booking);
                        notificationsSent++; // Tương lai có thể cắm logic gửi mail ở đây
                    }
                    cluster.subList(0, takeCount).clear();
                }
            }
        }

        log.info("🆘 [CRON JOB] Fallback hoàn tất. Đã vớt vát tạo được {} lớp cho {} học sinh.", classesUpscaled, notificationsSent);
        return FallbackJobResponse.builder().classesUpscaled(classesUpscaled).notificationsSent(notificationsSent).build();
    }

    // =======================================================================
    // JOB 7.3: QUÉT PHẠT HẠN CHÓT (DEADLINE CHECK)
    // =======================================================================
    @Override
    @Transactional
    public DeadlineCheckJobResponse checkDeadlines() {
        log.info("⏰ [CRON JOB] Đang quét các trường hợp vi phạm hạn chót...");

        int kickedCount = 0;
        int promotedCount = 0;

        // --- 1. QUÉT PHẠT THANH TOÁN (Học sinh đã MATCHED nhưng quá 24h không nộp tiền cọc/tiền học) ---
        LocalDateTime payDeadlineTime = LocalDateTime.now().minusHours(24);
        List<ClassBooking> expiredBookings = classBookingRepository.findExpiredMatches(payDeadlineTime, BookingStatus.MATCHED);
        for (ClassBooking booking : expiredBookings) {
            // Trả học sinh về Bể chờ
            booking.setStatus(BookingStatus.WAITING);
            booking.setMatchedClassId(null);
            classBookingRepository.save(booking);
            kickedCount++;
            log.info("⏰ Kicked User {} back to WAITING pool due to 24h unpaid deadline.", booking.getStudentId());
        }

        // --- 2. QUÉT PHẠT LÀM KHẢO SÁT (Học sinh đã COMPLETED nhưng quá 48h không nộp Survey) ---
        LocalDateTime surveyDeadlineTime = LocalDateTime.now().minusHours(48);
        // Lưu ý: Bác phải thêm hàm findExpiredSurveys trong Repo để tìm những em: status = COMPLETED_SESSION, targetSessionIndex = X, updatedAt < surveyDeadlineTime
        List<ClassBooking> expiredSurveys = classBookingRepository.findExpiredSurveys(
                surveyDeadlineTime,
                BookingStatus.CONFIRMED,
                ClassStatus.COMPLETED
        );
        for (ClassBooking booking : expiredSurveys) {

            // 1. Tăng index buổi học lên 1
            Integer nextSession = booking.getTargetSessionIndex() + 1;

            // 2. Lấy thông tin Gói Lộ Trình (Pathway) để kiểm tra tổng số buổi
            CoachingPathway pathway = pathwayRepository.findById(booking.getPathwayId()).orElse(null);

            // Lấy tổng số buổi của gói (Nếu lỗi không tìm thấy gói, đặt tạm mốc cao để không bị lỗi)
            int totalSessions = (pathway != null && pathway.getTotalSessions() != null)
                    ? pathway.getTotalSessions() : 99;

            // 3. SO SÁNH ĐỂ QUYẾT ĐỊNH SỐ PHẬN HỌC SINH
            if (nextSession > totalSessions) {
                // TRƯỜNG HỢP 1: Đã học xong buổi cuối cùng của khóa học
                booking.setStatus(BookingStatus.COMPLETED); // Đánh dấu Tốt nghiệp
                booking.setMatchedClassId(null);

                log.info("🎓 TỐT NGHIỆP: User {} đã hoàn thành toàn bộ lộ trình Pathway {} (Bỏ qua Survey cuối).", booking.getStudentId(), booking.getPathwayId());
            } else {
                // TRƯỜNG HỢP 2: Vẫn còn buổi học tiếp theo
                booking.setTargetSessionIndex(nextSession);
                booking.setStatus(BookingStatus.WAITING); // Tống xuống Bể chờ của buổi tiếp theo
                booking.setMatchedClassId(null);

                log.info("⏰ CHUYỂN GIAI ĐOẠN: User {} bị ép sang Bể chờ của Buổi {} do quá 48h không nộp Survey.", booking.getStudentId(), nextSession);
            }

            // 4. Lưu lại
            classBookingRepository.save(booking);
            promotedCount++;
        }

        log.info("⏰ [CRON JOB] Quét hạn chót hoàn tất. Đã giáng cấp {} em và ép chuyển giai đoạn {} em.", kickedCount, promotedCount);
        return DeadlineCheckJobResponse.builder()
                .usersKicked(kickedCount)
                .waitlistPromoted(promotedCount)
                .build();
    }
}