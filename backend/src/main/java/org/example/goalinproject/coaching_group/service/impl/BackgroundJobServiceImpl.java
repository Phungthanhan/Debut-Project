package org.example.goalinproject.coaching_group.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.coaching_group.dto.response.DeadlineCheckJobResponse;
import org.example.goalinproject.coaching_group.dto.response.FallbackJobResponse;
import org.example.goalinproject.coaching_group.dto.response.MatchClassJobResponse;
import org.example.goalinproject.coaching_group.enums.BookingStatus;
import org.example.goalinproject.coaching_group.enums.JourneyStatus;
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
    private final SessionBlueprintRepository sessionBlueprintRepository;
    private final ClassScheduleRepository classScheduleRepository;
    // ... các repo cũ ...
    private final UserTagRepository userTagRepository;
    private final ClassTypeRepository classTypeRepository;
    private final PathwaySessionRepository pathwaySessionRepository;
    private final SurveyResponseRepository surveyResponseRepository;
    private final StudentJourneyRepository studentJourneyRepository;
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
            // --- 3.2. LẤY RỔ THẺ & LỊCH RẢNH CỦA HỌC SINH ---
            List<Long> studentIdsInPool = sessionPool.stream().map(ClassBooking::getStudentId).collect(Collectors.toList());
            List<Long> bookingIdsInPool = sessionPool.stream().map(ClassBooking::getId).collect(Collectors.toList());

            // 🔥 KÍNH LỌC THỜI GIAN: 1. Lấy danh sách Hành trình hiện tại của các học sinh
            List<StudentJourney> activeJourneys = studentJourneyRepository.findByStudentIdInAndStatus(studentIdsInPool, JourneyStatus.IN_PROGRESS);
            Map<Long, LocalDateTime> userJourneyStartMap = activeJourneys.stream()
                    .collect(Collectors.toMap(StudentJourney::getStudentId, StudentJourney::getCreatedAt, (existing, replacement) -> existing));

            // 🔥 KÍNH LỌC THỜI GIAN: 2. Lấy tất cả Thẻ và LỌC
            List<UserTag> allDynamicTags = userTagRepository.findByUserIdIn(studentIdsInPool);
            List<UserTag> dynamicUserTags = allDynamicTags.stream()
                    .filter(tag -> {
                        LocalDateTime journeyStart = userJourneyStartMap.get(tag.getUserId());
                        // Nếu không có hành trình, hoặc thẻ không có assignedAt (data cũ), hoặc Thẻ được gắn SAU khi mua gói -> GIỮ LẠI
                        if (journeyStart == null || tag.getAssignedAt() == null) return true;
                        return !tag.getAssignedAt().isBefore(journeyStart);
                    })
                    .sorted(java.util.Comparator.comparing(UserTag::getAssignedAt, java.util.Comparator.nullsLast(java.util.Comparator.naturalOrder())).reversed())
                    .collect(Collectors.toList());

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
                                // Identity Tags (Luôn giữ)
                                if (profile.getLatestDiscType() != null) tags.add("DISC_" + profile.getLatestDiscType());
                                if (profile.getTargetType() != null) tags.add(profile.getTargetType());
                                // Contextual Tags (Đã được lọc thời gian)
                                tags.addAll(userDynamicTagsMap.getOrDefault(uid, new ArrayList<>()));
                                return tags;
                            },
                            (existing, replacement) -> existing
                    ));

            Map<Long, List<BookingTimeSlot>> timeSlotsMap = bookingTimeSlotRepository.findByBookingIdIn(bookingIdsInPool)
                    .stream()
                    .collect(Collectors.groupingBy(BookingTimeSlot::getBookingId));

            // --- 3.3. PHÂN LOẠI HỌC SINH VÀO CÁC "CHẬU" (CLUSTERS) THEO THUẬT TOÁN TỐI ƯU ---
            org.example.goalinproject.entity.SessionBlueprint currentBlueprint =
                    sessionBlueprintRepository.findById(blueprintId).orElse(null);
            String matchingRule = (currentBlueprint != null && currentBlueprint.getMatchingRule() != null)
                    ? currentBlueprint.getMatchingRule() : "TAG_DRIVEN";

            // Khởi tạo map chứa các cụm (Clusters)
            Map<String, List<ClassBooking>> clusters = new java.util.HashMap<>();

            if ("SCHEDULE_DRIVEN".equals(matchingRule)) {
                // LOGIC 1: Gom chặt theo Lịch Rảnh (Dành cho Buổi 1)
                clusters = sessionPool.stream().collect(Collectors.groupingBy(booking -> {
                    List<BookingTimeSlot> mySlots = timeSlotsMap.getOrDefault(booking.getId(), new ArrayList<>());
                    if (!mySlots.isEmpty()) {
                        BookingTimeSlot firstSlot = mySlots.get(0);
                        return firstSlot.getDayOfWeek().name() + "_" + firstSlot.getTimeSlot() + " | Nhóm: MIXED_TAGS";
                    }
                    return "FLEXIBLE_TIME | Nhóm: MIXED_TAGS";
                }));
            } else {
                // LOGIC 2: Gom theo Độ tương đồng Tính cách/Thẻ (Dành cho Buổi 2 trở đi)
                // Thuật toán: Nhóm các học viên có thẻ (Tag) giống nhau nhất vào chung 1 lớp
//                List<ClassBooking> unassignedStudents = new ArrayList<>(sessionPool);
//                int clusterIndex = 1;
//
//                while (!unassignedStudents.isEmpty()) {
//                    // Lấy học sinh đầu tiên làm "Hạt nhân" (Centroid) cho cụm mới
//                    ClassBooking centroid = unassignedStudents.remove(0);
//                    List<String> centroidTags = studentTagsMap.getOrDefault(centroid.getStudentId(), new ArrayList<>());
//
//                    List<ClassBooking> currentCluster = new ArrayList<>();
//                    currentCluster.add(centroid);
//
//                    // Tìm chủ đề (Dominant Tag) của hạt nhân này dựa trên yêu cầu của Blueprint
//                    String dominantTag = "MIXED";
//                    for (String bTag : blueprintTags) {
//                        if (centroidTags.contains(bTag)) {
//                            dominantTag = bTag;
//                            break;
//                        }
//                    }
//
//                    // Quét các học sinh còn lại, nếu độ trùng khớp Tag > 50%, ném vào chung chậu
//                    java.util.Iterator<ClassBooking> iterator = unassignedStudents.iterator();
//                    while (iterator.hasNext()) {
//                        ClassBooking candidate = iterator.next();
//                        List<String> candidateTags = studentTagsMap.getOrDefault(candidate.getStudentId(), new ArrayList<>());
//
//                        // Tính điểm trùng khớp (Jaccard Index đơn giản)
//                        long commonTags = centroidTags.stream().filter(candidateTags::contains).count();
//                        int totalTags = Math.max(centroidTags.size(), candidateTags.size());
//
//                        // Nếu trùng Tag chủ đạo (dominantTag) HOẶC độ tương đồng chung > 50%
//                        boolean hasDominant = !dominantTag.equals("MIXED") && candidateTags.contains(dominantTag);
//                        boolean isSimilar = totalTags > 0 && ((double) commonTags / totalTags) >= 0.5;
//
//                        // Ở Deep-dive, ta cũng phải lỏng tay với Lịch (Ai cũng có thể học)
//                        // Nên ta ưu tiên ghép nếu tính cách hợp.
//                        if (hasDominant || isSimilar || unassignedStudents.size() < minStudents) {
//                            currentCluster.add(candidate);
//                            iterator.remove(); // Bốc ra khỏi hàng đợi
//                        }
//                    }
//
//                    clusters.put("Nhóm " + clusterIndex + ": " + dominantTag, currentCluster);
//                    clusterIndex++;
//                }
                // LOGIC 2: NÂNG CẤP - GOM THEO TAG VÀ BẮT BUỘC KHỚP LỊCH (Deep-dive)
                List<ClassBooking> unassignedStudents = new ArrayList<>(sessionPool);
                int clusterIndex = 1;

                while (!unassignedStudents.isEmpty()) {
                    // 1. Lấy học sinh đầu tiên làm "Hạt nhân" (Centroid)
                    ClassBooking centroid = unassignedStudents.remove(0);
                    List<String> centroidTags = studentTagsMap.getOrDefault(centroid.getStudentId(), new ArrayList<>());
                    List<BookingTimeSlot> centroidSlots = timeSlotsMap.getOrDefault(centroid.getId(), new ArrayList<>());

                    List<ClassBooking> currentCluster = new ArrayList<>();
                    currentCluster.add(centroid);

                    // 2. Tìm Tag chủ đạo (Dominant Tag) của hạt nhân
                    String dominantTag = "MIXED";
                    for (String bTag : blueprintTags) {
                        if (centroidTags.contains(bTag)) {
                            dominantTag = bTag;
                            break;
                        }
                    }

                    // 3. Quét các học sinh còn lại để ghép nhóm
                    java.util.Iterator<ClassBooking> iterator = unassignedStudents.iterator();
                    while (iterator.hasNext()) {
                        ClassBooking candidate = iterator.next();
                        List<String> candidateTags = studentTagsMap.getOrDefault(candidate.getStudentId(), new ArrayList<>());
                        List<BookingTimeSlot> candidateSlots = timeSlotsMap.getOrDefault(candidate.getId(), new ArrayList<>());

                        // --- ĐIỀU KIỆN 1: KHỚP LỊCH (BẮT BUỘC) ---
                        // Phải có ít nhất 1 slot (Thứ + Ca) giống với "Hạt nhân"
                        boolean hasMatchingSchedule = false;

                        // Nếu học sinh linh hoạt hoàn toàn (không đăng ký slot nào) -> Cho qua luôn
                        if (candidateSlots.isEmpty() || centroidSlots.isEmpty()) {
                            hasMatchingSchedule = true;
                        } else {
                            // Tìm xem có khung giờ nào rảnh chung không
                            for (BookingTimeSlot cSlot : centroidSlots) {
                                for (BookingTimeSlot candSlot : candidateSlots) {
                                    if (cSlot.getDayOfWeek() == candSlot.getDayOfWeek() &&
                                            cSlot.getTimeSlot().equals(candSlot.getTimeSlot())) {
                                        hasMatchingSchedule = true;
                                        break;
                                    }
                                }
                                if (hasMatchingSchedule) break;
                            }
                        }

                        // NẾU KHÔNG KHỚP LỊCH -> BỎ QUA NGAY LẬP TỨC, không cần xét Tag
                        if (!hasMatchingSchedule) {
                            continue;
                        }

                        // --- ĐIỀU KIỆN 2: KHỚP TAG (TỐI ƯU HÓA) ---
                        long commonTags = centroidTags.stream().filter(candidateTags::contains).count();
                        int totalTags = Math.max(centroidTags.size(), candidateTags.size());

                        boolean hasDominant = !dominantTag.equals("MIXED") && candidateTags.contains(dominantTag);
                        boolean isSimilar = totalTags > 0 && ((double) commonTags / totalTags) >= 0.5;

                        // Nếu khớp Lịch VÀ (Khớp Tag chủ đạo HOẶC Giống nhau > 50% HOẶC Lớp đang thiếu người)
                        if (hasDominant || isSimilar || currentCluster.size() < minStudents) {
                            currentCluster.add(candidate);
                            iterator.remove(); // Bốc ra khỏi hàng đợi
                        }
                    }

                    // 4. Lưu lại chậu (Cluster) đã gom
                    // Gắn thêm thông tin Lịch vào tên nhóm để dễ nhìn
                    String scheduleHint = centroidSlots.isEmpty() ? "FLEXIBLE" :
                            (centroidSlots.get(0).getDayOfWeek() + "_" + centroidSlots.get(0).getTimeSlot());

                    clusters.put("Nhóm " + clusterIndex + ": " + dominantTag + " | Lịch: " + scheduleHint, currentCluster);
                    clusterIndex++;
                }
            }

            // --- 3.4. CẮT BÁNH (CHUNKING) VÀ TỐI ƯU HÓA SĨ SỐ ---
            for (Map.Entry<String, List<ClassBooking>> clusterEntry : clusters.entrySet()) {
                String clusterRuleName = clusterEntry.getKey();
                List<ClassBooking> cluster = clusterEntry.getValue();

                // Xác định chính xác "Mã nhóm AI" của cái chậu (cluster) này
                String currentAiGroupId = "MIXED";
                if ("TAG_DRIVEN".equals(matchingRule)) {
                    if (clusterRuleName.contains(": ")) {
                        currentAiGroupId = clusterRuleName.split(": ")[1]; // Lấy "DISC_D"
                    }
                } else {
                    currentAiGroupId = clusterRuleName.split(" \\| ")[0]; // Lấy "WED_MORNING"
                }

                // 🔥 CHIẾN THUẬT 1: TOP-UP (NHỒI THÊM VÀO LỚP NHÁP CŨ)
                List<ClassEntity> existingDrafts = classRepository.findByBlueprintIdAndStatus(blueprintId, ClassStatus.DRAFT);

                for (ClassEntity draft : existingDrafts) {
                    // Dùng aiMatchingGroupId để so sánh, CHUẨN XÁC 100%
                    if (draft.getAiMatchingGroupId() != null && draft.getAiMatchingGroupId().equals(currentAiGroupId)) {

                        int currentSize = classBookingRepository.findByMatchedClassId(draft.getId()).size();
                        int availableSlots = effectiveMaxStudents - currentSize;

                        while (availableSlots > 0 && !cluster.isEmpty()) {
                            ClassBooking booking = cluster.remove(0);
                            booking.setMatchedClassId(draft.getId());
                            booking.setStatus(BookingStatus.PROPOSED_MATCH);
                            classBookingRepository.save(booking);

                            matchCount++;
                            availableSlots--;
                        }
                    }
                }

                // 🔥 CHIẾN THUẬT 2: CREATE (CHỈ ĐẺ LỚP NẾU SĨ SỐ >= MINIMUM)
                while (cluster.size() >= minStudents) {
                    int takeCount = Math.min(cluster.size(), effectiveMaxStudents);
                    List<ClassBooking> matchedChunk = new ArrayList<>(cluster.subList(0, takeCount));

                    ClassEntity draftClass = new ClassEntity();
                    draftClass.setStatus(ClassStatus.DRAFT);
                    draftClass.setBlueprintId(blueprintId);
                    draftClass.setTargetStudentCount(maxStudents);
                    draftClass.setTitle(String.format("Đề xuất: %s (Buổi %d) - [%s]", pathway.getName(), sessionIndex, clusterRuleName));
                    // 🔥 BỔ SUNG DÒNG NÀY ĐỂ LƯU DẤU ẤN CỦA AI:
                    if ("TAG_DRIVEN".equals(matchingRule)) {
                        String extractedTag = "MIXED";
                        if (clusterRuleName.contains(": ")) {
                            extractedTag = clusterRuleName.split(": ")[1];
                        }
                        draftClass.setAiMatchingGroupId(extractedTag);
                    } else {
                        // Lấy lịch rảnh (VD: "MON_MORNING")
                        draftClass.setAiMatchingGroupId(clusterRuleName.split(" \\| ")[0]);
                    }
                    draftClass.setClassTypeId(targetTypeId);
                    draftClass.setPrice(pathway.getPrice());
                    draftClass.setRequiresPaymentBeforeConfirm(true);

                    // Biến hứng Lịch rảnh của "hạt nhân" (người đứng đầu danh sách)
                    String hintSchedulePattern = "FLEXIBLE_TIME";
                    BookingTimeSlot hintSlot = null;

                    if ("TAG_DRIVEN".equals(matchingRule)) {
                        List<BookingTimeSlot> hintSlots = timeSlotsMap.getOrDefault(matchedChunk.get(0).getId(), new ArrayList<>());
                        if (!hintSlots.isEmpty()) {
                            hintSlot = hintSlots.get(0);
                            hintSchedulePattern = hintSlot.getDayOfWeek().name() + "_" + hintSlot.getTimeSlot();
                        }
                    } else {
                        hintSchedulePattern = clusterRuleName.split(" \\| ")[0];
                        // Rút trích DayOfWeek và TimeSlot từ chuỗi "MON_MORNING"
                        try {
                            String[] parts = hintSchedulePattern.split("_");
                            if (parts.length >= 2) {
                                hintSlot = new BookingTimeSlot();
                                hintSlot.setDayOfWeek(org.example.goalinproject.coaching_group.enums.DayOfWeekEnum.valueOf(parts[0]));
                                hintSlot.setTimeSlot(parts[1]);
                            }
                        } catch (Exception e) {
                            log.warn("Không thể parse Lịch rảnh: {}", hintSchedulePattern);
                        }
                    }

                    draftClass.setSchedulePattern(hintSchedulePattern);
                    draftClass = classRepository.save(draftClass);
                    newDraftClassesCount++;

                    // ====================================================================
                    // 🔥 NÂNG CẤP MỚI: TỰ ĐỘNG KHỞI TẠO BẢN GHI LỊCH HỌC DỰ KIẾN (SCHEDULE)
                    // Dựa vào "Gợi ý lịch rảnh" (hintSlot) và Thời lượng của Blueprint
                    // ====================================================================
                    LocalDateTime assumedStartTime = generateAssumedStartTime(hintSlot);
                    int durationMins = currentBlueprint != null && currentBlueprint.getDurationMinutes() != null
                            ? currentBlueprint.getDurationMinutes() : 120; // Mặc định 120 phút nếu quên set

                    ClassSchedule schedule = ClassSchedule.builder()
                            .classId(draftClass.getId())
                            // Để trống instructorId, chờ Nhân viên dùng Smart Booking tìm Giảng viên điền vào sau
                            .startTime(assumedStartTime)
                            .endTime(assumedStartTime.plusMinutes(durationMins))
                            .title(currentBlueprint != null ? currentBlueprint.getName() : "Buổi học " + sessionIndex)
                            .operatorStatus("PENDING")
                            .recapStatus("DRAFT")
                            .isCompleted(false)
                            .isCancelled(false)
                            .build();
                    classScheduleRepository.save(schedule);
                    // ====================================================================

                    for (ClassBooking booking : matchedChunk) {
                        booking.setMatchedClassId(draftClass.getId());
                        booking.setStatus(BookingStatus.PROPOSED_MATCH);
                        classBookingRepository.save(booking);
                        matchCount++;
                    }

                    cluster.subList(0, takeCount).clear();
                }

                // Những học sinh còn sót lại (size < minStudents) sẽ không được ghép ở Job này,
                // chúng sẽ bị đẩy sang chờ ngày hôm sau hoặc chờ Job 7.2 (Fallback - Nới lỏng sĩ số) cứu vớt.
            }
        }

        log.info("🤖 [AI MATCHER] Hoàn tất. Đã đẻ ra {} lớp nháp chứa {} học sinh.", newDraftClassesCount, matchCount);
        return MatchClassJobResponse.builder()
                .totalNewMatches(matchCount)
                .build();
    }

    // =======================================================================
    // JOB 7.2: CƠ CHẾ NỚI LỎNG (FALLBACK LOGIC - VỚT HỌC VIÊN CHỜ LÂU)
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

        // 2. Nhóm lại theo [Chặng học + Buổi học] để không ghép nhầm khóa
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

            // 🔥 NỚI LỎNG SĨ SỐ: Giảm đi 2 người so với cấu hình gốc (Tối thiểu là 1)
            int relaxedMinStudents = Math.max((pathway.getMinStudents() != null ? pathway.getMinStudents() : 6) - 2, 1);
            int maxStudents = pathway.getMaxStudents() != null ? pathway.getMaxStudents() : 12;

            // Lấy danh sách lịch rảnh của tất cả học sinh trong chặng này
            List<Long> bookingIdsInPool = sessionPool.stream().map(ClassBooking::getId).collect(Collectors.toList());
            Map<Long, List<BookingTimeSlot>> timeSlotsMap = bookingTimeSlotRepository.findByBookingIdIn(bookingIdsInPool)
                    .stream()
                    .collect(Collectors.groupingBy(BookingTimeSlot::getBookingId));

            // =================================================================
            // 🔥 THUẬT TOÁN GOM NHÓM: TÌM GIAO ĐIỂM LỊCH RẢNH (OVERLAP)
            // =================================================================
            Map<String, List<ClassBooking>> clusters = new java.util.HashMap<>();
            List<ClassBooking> unassignedStudents = new ArrayList<>(sessionPool);

            while (!unassignedStudents.isEmpty()) {
                // Lấy người đầu tiên làm "Hạt nhân"
                ClassBooking centroid = unassignedStudents.remove(0);
                List<BookingTimeSlot> centroidSlots = timeSlotsMap.getOrDefault(centroid.getId(), new ArrayList<>());

                List<ClassBooking> currentCluster = new ArrayList<>();
                currentCluster.add(centroid);

                // Khởi tạo lịch học đại diện cho nhóm (Mặc định lấy ca đầu của hạt nhân)
                String sharedTimeSlot = centroidSlots.isEmpty() ? "FLEXIBLE_TIME" :
                        (centroidSlots.get(0).getDayOfWeek().name() + "_" + centroidSlots.get(0).getTimeSlot());

                // Quét các người còn lại để xem ai có ca rảnh khớp không
                java.util.Iterator<ClassBooking> iterator = unassignedStudents.iterator();
                while (iterator.hasNext()) {
                    ClassBooking candidate = iterator.next();
                    List<BookingTimeSlot> candidateSlots = timeSlotsMap.getOrDefault(candidate.getId(), new ArrayList<>());

                    boolean hasMatchingSchedule = false;

                    // Nếu 1 trong 2 người linh hoạt giờ giấc (không đăng ký) -> Chấp nhận luôn
                    if (centroidSlots.isEmpty() || candidateSlots.isEmpty()) {
                        hasMatchingSchedule = true;
                    } else {
                        // So sánh chéo xem có bất kỳ ca nào trùng nhau không
                        for (BookingTimeSlot cSlot : centroidSlots) {
                            for (BookingTimeSlot candSlot : candidateSlots) {
                                if (cSlot.getDayOfWeek() == candSlot.getDayOfWeek() &&
                                        cSlot.getTimeSlot().equals(candSlot.getTimeSlot())) {

                                    hasMatchingSchedule = true;
                                    // Chốt ca trùng này làm lịch chính thức của nhóm
                                    sharedTimeSlot = cSlot.getDayOfWeek().name() + "_" + cSlot.getTimeSlot();
                                    break;
                                }
                            }
                            if (hasMatchingSchedule) break;
                        }
                    }

                    // Vớt vào nhóm nếu khớp lịch
                    if (hasMatchingSchedule) {
                        currentCluster.add(candidate);
                        iterator.remove();
                    }
                }

                // Tránh ghi đè nếu key trùng nhau, thêm random dể phân biệt các nhóm cùng giờ
                clusters.put(sharedTimeSlot + " (" + System.nanoTime() % 1000 + ")", currentCluster);
            }

            // =================================================================
            // TIẾN HÀNH RÃ LỚP DỰA TRÊN SĨ SỐ ĐÃ NỚI LỎNG
            // =================================================================
            for (Map.Entry<String, List<ClassBooking>> clusterEntry : clusters.entrySet()) {
                String timeSlotKey = clusterEntry.getKey().split(" \\(")[0]; // Bỏ phần random đi khi hiển thị
                List<ClassBooking> cluster = clusterEntry.getValue();

                // Dùng sĩ số đã nới lỏng (relaxedMinStudents) để ép tạo lớp
                while (cluster.size() >= relaxedMinStudents) {
                    int takeCount = Math.min(cluster.size(), maxStudents);
                    List<ClassBooking> matchedChunk = new ArrayList<>(cluster.subList(0, takeCount));

                    ClassEntity draftClass = new ClassEntity();
                    draftClass.setStatus(ClassStatus.DRAFT);
                    draftClass.setBlueprintId(blueprintId);
                    draftClass.setTargetStudentCount(maxStudents);

                    // Gắn nhãn FALLBACK + Giờ học để Admin biết
                    draftClass.setTitle(String.format("Đề xuất (FALLBACK): %s (Buổi %d) - [%s]", pathway.getName(), sessionIndex, timeSlotKey));

                    // Ghi nhận mã AI để Frontend hiển thị dễ dàng
                    draftClass.setAiMatchingGroupId(timeSlotKey);
                    draftClass.setSchedulePattern(timeSlotKey);

                    draftClass.setClassTypeId(targetTypeId);
                    draftClass.setPrice(pathway.getPrice());
                    draftClass.setRequiresPaymentBeforeConfirm(true);
                    draftClass = classRepository.save(draftClass);
                    classesUpscaled++;

                    // Chuyển học sinh vào Lớp Nháp vừa tạo
                    for (ClassBooking booking : matchedChunk) {
                        booking.setMatchedClassId(draftClass.getId());
                        booking.setStatus(BookingStatus.PROPOSED_MATCH);
                        classBookingRepository.save(booking);
                        notificationsSent++; // Tương lai có thể cắm logic Push Noti / Email ở đây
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
            booking.setWaitingSince(LocalDateTime.now());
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
                booking.setWaitingSince(LocalDateTime.now());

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

    // =======================================================================
// JOB 7.4: CLASS SPLITTING ENGINE (CƠ CHẾ RÃ LỚP LẠC QUAN & MÁY TRẠNG THÁI)
// =======================================================================
    @Override
    @Transactional
    public void executeClassSplitting() {
        log.info("🌪️ [SPLITTING ENGINE] Bắt đầu quét rã lớp và phân hóa học sinh...");
        int studentsSplit = 0;

        // BƯỚC A: Tìm các Booking đủ điều kiện rã lớp (Chỉ cần Lớp đã COMPLETED)
        List<ClassBooking> finishedBookings = classBookingRepository.findReadyToSplitBookings();
        log.info("Số lượng học viên cần rã lớp: {}", finishedBookings.size());

        for (ClassBooking booking : finishedBookings) {

            Integer currentSession = booking.getTargetSessionIndex() != null ? booking.getTargetSessionIndex() : 1;
            Integer nextSession = currentSession + 1;

            // 1. KIỂM TRA NỢ KHẢO SÁT CỦA BUỔI VỪA HỌC XONG (TRƯỚC KHI ĐỔI BLUEPRINT)
            boolean owesSurvey = false;
            SessionBlueprint oldBlueprint = sessionBlueprintRepository.findById(booking.getBlueprintId()).orElse(null);

            if (oldBlueprint != null && oldBlueprint.getSurveyId() != null) {
                // Nếu Blueprint cũ có gắn Survey, check xem User đã làm chưa
                boolean hasDoneSurvey = surveyResponseRepository.existsBySurveyIdAndStudentId(oldBlueprint.getSurveyId(), booking.getStudentId());
                owesSurvey = !hasDoneSurvey;
            }

            // 2. RÃ LỚP (Giải phóng Resource)
            booking.setMatchedClassId(null);
            booking.setWaitingSince(LocalDateTime.now());

            // Lấy thông tin Gói Lộ Trình (Pathway) để kiểm tra tổng số buổi
            CoachingPathway pathway = pathwayRepository.findById(booking.getPathwayId()).orElse(null);
            int totalSessions = (pathway != null && pathway.getTotalSessions() != null)
                    ? pathway.getTotalSessions() : 99;

            // 3. CẬP NHẬT TAPLO TRACKING (STUDENT JOURNEY)
            StudentJourney journey = studentJourneyRepository
                    .findByStudentIdAndPathwayId(booking.getStudentId(), booking.getPathwayId())
                    .orElse(null);

            // 4. PHÂN NHÁNH LOGIC TRẠNG THÁI
            if (nextSession > totalSessions) {
                // Đã học xong buổi cuối cùng -> Tốt nghiệp
                booking.setStatus(BookingStatus.COMPLETED);

                if (journey != null) {
                    journey.setStatus(JourneyStatus.COMPLETED);
                    studentJourneyRepository.save(journey);
                }
                log.info("🎓 [SPLITTING] TỐT NGHIỆP: User {} hoàn thành toàn bộ lộ trình.", booking.getStudentId());

            } else {
                // CHƯA học xong -> Chuyển sang buổi tiếp theo
                booking.setTargetSessionIndex(nextSession);

                if (journey != null) {
                    journey.setCurrentSessionIndex(nextSession);
                    studentJourneyRepository.save(journey);
                }

                // Gán trạng thái tùy thuộc vào việc có nợ khảo sát hay không
                if (owesSurvey) {
                    booking.setStatus(BookingStatus.PENDING_SURVEY);
                    log.warn("⚠️ [SPLITTING] User {} rã lớp buổi {} nhưng NỢ KHẢO SÁT. Trạng thái: PENDING_SURVEY.",
                            booking.getStudentId(), currentSession);
                } else {
                    booking.setStatus(BookingStatus.WAITING);
                    log.info("🌪️ [SPLITTING] RÃ LỚP: User {} học xong buổi {}, được đẩy xuống Pool chờ của buổi {}.",
                            booking.getStudentId(), currentSession, nextSession);
                }

                // 5. CẬP NHẬT BLUEPRINT MỚI (Lên tàu mới)
                Long nextBlueprintId = pathwaySessionRepository
                        .findByPathwayIdAndSessionIndex(booking.getPathwayId(), nextSession)
                        .map(PathwaySession::getBlueprintId)
                        .orElse(null);

                if (nextBlueprintId != null) {
                    booking.setBlueprintId(nextBlueprintId);
                } else {
                    log.warn("Lỗi Data: Lộ trình {} không có Blueprint cấu hình cho Buổi {}", booking.getPathwayId(), nextSession);
                }
            }

            classBookingRepository.save(booking);
            studentsSplit++;
        }

        log.info("🌪️ [SPLITTING ENGINE] Hoàn tất rã lớp cho {} học sinh.", studentsSplit);
    }

    // =======================================================================
    // HÀM PHỤ TRỢ: TÍNH TOÁN NGÀY GIỜ BẮT ĐẦU DỰ KIẾN CHO LỚP NHÁP
    // Dựa trên Gợi ý Thứ và Buổi rảnh của học viên hạt nhân
    // =======================================================================
    private LocalDateTime generateAssumedStartTime(BookingTimeSlot hintSlot) {
        // Nếu không có lịch rảnh, mặc định là ngày mốt lúc 19:30
        if (hintSlot == null || hintSlot.getDayOfWeek() == null || hintSlot.getTimeSlot() == null) {
            return LocalDateTime.now().plusDays(2).withHour(19).withMinute(30).withSecond(0).withNano(0);
        }

        // 1. Ánh xạ DayOfWeekEnum sang java.time.DayOfWeek
        java.time.DayOfWeek targetDay;
        switch (hintSlot.getDayOfWeek().name()) {
            case "MON": targetDay = java.time.DayOfWeek.MONDAY; break;
            case "TUE": targetDay = java.time.DayOfWeek.TUESDAY; break;
            case "WED": targetDay = java.time.DayOfWeek.WEDNESDAY; break;
            case "THU": targetDay = java.time.DayOfWeek.THURSDAY; break;
            case "FRI": targetDay = java.time.DayOfWeek.FRIDAY; break;
            case "SAT": targetDay = java.time.DayOfWeek.SATURDAY; break;
            case "SUN": targetDay = java.time.DayOfWeek.SUNDAY; break;
            default: targetDay = java.time.DayOfWeek.MONDAY;
        }

        // 2. Tìm ngày gần nhất trong tương lai khớp với Thứ đó (Cách ít nhất 2 ngày để có thời gian chuẩn bị)
        LocalDateTime assumedDate = LocalDateTime.now().plusDays(2);
        while (assumedDate.getDayOfWeek() != targetDay) {
            assumedDate = assumedDate.plusDays(1);
        }

        // 3. Set giờ theo Ca học
        int hour = 19;
        int minute = 30; // Mặc định là Tối
        if (hintSlot.getTimeSlot().contains("MORNING")) { hour = 8; minute = 30; }
        else if (hintSlot.getTimeSlot().contains("AFTERNOON")) { hour = 14; minute = 0; }

        return assumedDate.withHour(hour).withMinute(minute).withSecond(0).withNano(0);
    }
}