package org.example.goalinproject.coaching_group.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.coaching_group.dto.request.CreateDraftClassFromPoolRequest;
import org.example.goalinproject.coaching_group.dto.request.CreateEmptyDraftRequest;
import org.example.goalinproject.coaching_group.dto.request.MoveStudentRequest;
import org.example.goalinproject.coaching_group.dto.response.PoolHeatmapResponse;
import org.example.goalinproject.coaching_group.dto.response.ScheduleHeatmapResponse;
import org.example.goalinproject.coaching_group.dto.response.StudentInClassResponse;
import org.example.goalinproject.coaching_group.enums.BookingStatus;
import org.example.goalinproject.coaching_group.enums.DayOfWeekEnum;
import org.example.goalinproject.coaching_group.enums.JourneyStatus;
import org.example.goalinproject.coaching_group.service.AdminPoolManagementService;
import org.example.goalinproject.enrollment.enums.EClassType;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.enrollment.enums.ClassStatus;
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
public class AdminPoolManagementServiceImpl implements AdminPoolManagementService {

    private final ClassBookingRepository classBookingRepository;
    private final ClassRepository classRepository;

    // TIÊM THÊM REPO ĐỂ XỬ LÝ CHO VÀO LỚP LUÔN (Nếu học sinh đã thanh toán cả gói)
    private final ClassParticipationRepository classParticipationRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final ClassScheduleRepository classScheduleRepository;
    private final CoachingPathwayRepository pathwayRepository;
    private final SessionBlueprintRepository sessionBlueprintRepository;
    private final ClassTypeRepository classTypeRepository;
    private final BlueprintMatchingTagRepository blueprintMatchingTagRepository;
    private final TagRepository tagRepository;
    private final UserTagRepository userTagRepository;
    private final StudentJourneyRepository studentJourneyRepository;

    @Override
    @Transactional(readOnly = true)
    public List<ScheduleHeatmapResponse> getKickoffHeatmap(Long pathwayId) {
        List<Object[]> results = classBookingRepository.countWaitingStudentsForKickoff(pathwayId);
        return results.stream().map(row -> ScheduleHeatmapResponse.builder()
                .dayOfWeek(row[0] != null ? row[0].toString() : "MON")
                .timeSlot(row[1] != null ? row[1].toString() : "MORNING")
                .studentCount(((Number) row[2]).longValue())
                .build()
        ).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public Boolean moveStudent(MoveStudentRequest request) {
        log.info("Admin/CSKH is moving user {} from pool {} to class {}. Note: {}",
                request.getUserId(), request.getFromPoolId(), request.getToClassId(), request.getNote());

        // 1. Tìm bản ghi Đặt chỗ (Bể chờ) của học sinh
        ClassBooking booking = classBookingRepository.findById(request.getFromPoolId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy thông tin Bể chờ (Pool ID) này."));

        if (!booking.getStudentId().equals(request.getUserId())) {
            throw new RuntimeException("Dữ liệu không khớp: Bể chờ này không thuộc về User truyền vào.");
        }

        if (booking.getStatus() != BookingStatus.WAITING && booking.getStatus() != BookingStatus.PROPOSED_MATCH) {
            throw new RuntimeException("Chỉ có thể xếp lớp cho học sinh đang ở trạng thái WAITING hoặc PROPOSED_MATCH.");
        }

        // 2. Tìm lớp đích
        ClassEntity targetClass = classRepository.findById(request.getToClassId())
                .orElseThrow(() -> new RuntimeException("Lớp học đích không tồn tại."));

        // =========================================================
        // 🔥 FIX TẠI ĐÂY: BẢO VỆ CHÉO (CROSS-VALIDATION) GIÁO TRÌNH
        // =========================================================
        if (!booking.getBlueprintId().equals(targetClass.getBlueprintId())) {
            throw new RuntimeException("Lỗi: Không thể ghép! Học viên này đang chờ Buổi học/Khóa học khác với Giáo trình của Lớp nháp này.");
        }

        // 3. THỰC THI GÁN LỚP VỚI LOGIC THÔNG MINH
        booking.setMatchedClassId(targetClass.getId());

        if (targetClass.getStatus() == ClassStatus.DRAFT) {
            // Nhét vào lớp nháp -> Đợi Admin duyệt tổng thể -> Status = PROPOSED_MATCH
            booking.setStatus(BookingStatus.PROPOSED_MATCH);
            log.info("Đã ghép User {} vào Lớp Đề Xuất (DRAFT) {}.", request.getUserId(), targetClass.getId());

        } else {
            // Lớp đã KHAI GIẢNG hoặc MỞ (OPEN)
            int currentSession = booking.getTargetSessionIndex() != null ? booking.getTargetSessionIndex() : 1;

            if (currentSession == 1 && !Boolean.TRUE.equals(booking.getIsFullyPaid())) {
                // Đang chờ học Buổi 1 -> Cần đóng nốt 70% tiền -> Status = MATCHED
                booking.setStatus(BookingStatus.MATCHED);
                log.info("Đã ghép User {} vào Lớp {}. Chờ học viên thanh toán nốt 70%.", request.getUserId(), targetClass.getId());
            } else {
                // Từ Buổi 2 trở đi -> Vào thẳng lớp luôn!
                booking.setStatus(BookingStatus.CONFIRMED);

                // Sinh luôn thẻ học viên (ClassParticipation)
                ClassParticipation participation = new ClassParticipation();
                participation.setClassId(targetClass.getId());
                Long profileId = studentProfileRepository.findByUserId(request.getUserId()).get().getId();
                participation.setStudentId(profileId);
                participation.setLeadStatus(org.example.goalinproject.class_preparation.enums.LeadStatus.CONVERTED);
                participation.setStatus(org.example.goalinproject.enrollment.enums.ParticipationStatus.STUDYING);
                classParticipationRepository.save(participation);

                log.info("VIP: User {} được chuyển thẳng vào Lớp {} (Buổi {}). Không cần thanh toán thêm.",
                        request.getUserId(), targetClass.getId(), currentSession);
            }
        }

        classBookingRepository.save(booking);

        return true;
    }

    // =======================================================================
    // 6. TẠO LỚP NHÁP THỦ CÔNG TỪ POPUP POOL HEATMAP
    // =======================================================================
    @Override
    @Transactional
    public Boolean createDraftClassFromPool(org.example.goalinproject.coaching_group.dto.request.CreateDraftClassFromPoolRequest request) {
        log.info("Admin is creating a manual DRAFT class for {} students. TimeSlot: {}", request.getStudentIds().size(), request.getTimeSlot());

        if (request.getStudentIds() == null || request.getStudentIds().isEmpty()) {
            throw new RuntimeException("Phải chọn ít nhất 1 học sinh để tạo lớp.");
        }

        // Lấy đại 1 học sinh đầu tiên để dò ra BlueprintId và PathwayId
        Long firstStudentId = request.getStudentIds().get(0);
        ClassBooking referenceBooking = classBookingRepository.findByStudentIdAndStatusInOrderByUpdatedAtDesc(
                        firstStudentId, List.of(BookingStatus.WAITING, BookingStatus.PROPOSED_MATCH))
                .orElseThrow(() -> new RuntimeException("Lỗi: Không tìm thấy chứng từ Booking của học sinh."));

        Long blueprintId = referenceBooking.getBlueprintId();

        // Truy xuất Gói Lộ Trình
        org.example.goalinproject.entity.CoachingPathway pathway = pathwayRepository.findById(referenceBooking.getPathwayId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Gói Lộ Trình của học sinh này."));

        // 🔥 MỚI: Truy xuất Blueprint để lấy thời lượng (Duration) và Tên buổi học
        org.example.goalinproject.entity.SessionBlueprint blueprint = sessionBlueprintRepository.findById(blueprintId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Giáo trình (Blueprint)."));

        // Đề phòng db bị null, ta set fallback là 120 phút
        int durationMinutes = blueprint.getDurationMinutes() != null ? blueprint.getDurationMinutes() : 120;

        // 1. TẠO LỚP NHÁP (Lưu vào bảng classes)
        ClassEntity draftClass = new ClassEntity();
        draftClass.setStatus(ClassStatus.DRAFT);
        draftClass.setBlueprintId(blueprintId);
        draftClass.setInstructorId(request.getCoachId());
        draftClass.setTargetStudentCount(pathway.getMaxStudents() != null ? pathway.getMaxStudents() : 10);
        draftClass.setSchedulePattern(request.getTimeSlot());
        draftClass.setTitle(String.format("Lớp Nháp (Manual): %s - [%s]", request.getTargetType(), request.getTimeSlot()));

        draftClass.setRequiresPaymentBeforeConfirm(true);
        draftClass.setClassTypeId(classTypeRepository.findByCode(EClassType.GROUP_COACHING).get().getId()); // Chú ý: Đổi thành ID chuẩn của Coaching Group

        draftClass = classRepository.save(draftClass);

        // 2. TẠO LỊCH HỌC DỰ KIẾN (Lưu vào bảng class_schedules)
        if (request.getStartTime() != null) {
            org.example.goalinproject.entity.ClassSchedule schedule = org.example.goalinproject.entity.ClassSchedule.builder()
                    .classId(draftClass.getId())
                    .instructorId(request.getCoachId())
                    .startTime(request.getStartTime())
                    // 🔥 FIX: Cộng số phút chuẩn chỉ từ Blueprint
                    .endTime(request.getStartTime().plusMinutes(durationMinutes))
                    // 🔥 FIX: Lấy luôn tên của Blueprint làm tiêu đề buổi học cho đẹp
                    .title(blueprint.getName() != null ? blueprint.getName() : "Buổi 1")
                    .operatorStatus("PENDING")
                    .recapStatus("DRAFT")
                    .isCompleted(false)
                    .isCancelled(false)
                    .build();
            classScheduleRepository.save(schedule);
        }

        // 3. GẮP TỪNG HỌC SINH VÀO LỚP
        int successCount = 0;
        for (Long studentId : request.getStudentIds()) {

            // 🔥 FIX: Lấy Booking ra để kiểm tra.
            // KHÔNG dùng findBy...In nữa mà dùng thẳng hàm findByStudentId... của Jpa
            ClassBooking booking = classBookingRepository.findByStudentIdAndBlueprintId(studentId, blueprintId)
                    .orElse(null);

            if (booking != null) {
                // 🔥 KIỂM TRA LUẬT "HOA ĐÃ CÓ CHỦ"
                if (booking.getStatus() == BookingStatus.PROPOSED_MATCH && booking.getMatchedClassId() != null) {
                    log.warn("CẢNH BÁO: Học sinh {} đang kẹt ở Lớp Nháp ID: {}. Bỏ qua, không cho cướp!", studentId, booking.getMatchedClassId());
                    continue; // Bỏ qua thằng này, chuyển sang thằng tiếp theo
                }

                // Chỉ cho phép gắp nếu đang WAITING hoặc (CONFIRMED nhưng bị rớt lớp - matchedClassId is null)
                if (booking.getStatus() == BookingStatus.WAITING ||
                        (booking.getStatus() == BookingStatus.CONFIRMED && booking.getMatchedClassId() == null)) {

                    booking.setMatchedClassId(draftClass.getId());
                    booking.setStatus(BookingStatus.PROPOSED_MATCH);
                    classBookingRepository.save(booking);
                    successCount++;
                }
            }
        }

        // Nếu tạo lớp mà rốt cuộc không gắp được ai (toàn ông đã có chủ) thì báo lỗi luôn
        if (successCount == 0) {
            throw new RuntimeException("Tạo lớp thất bại! Tất cả học sinh bạn chọn đều đang nằm trong các Lớp Nháp khác. Vui lòng rút họ ra trước.");
        }

        return true;
    }

    // =======================================================================
    // 7. TÌM KIẾM HỌC SINH TỰ DO ĐỂ VỚT THỦ CÔNG
    // =======================================================================
    @Override
    public List<StudentInClassResponse> searchPoolStudents(String keyword, String targetType) {
        if (keyword == null) keyword = "";

        // 🔥 FIX: Nếu Frontend gửi chuỗi rỗng "" thì ép về null để Query SpEL chạy đúng
        if (targetType != null && targetType.trim().isEmpty()) {
            targetType = null;
        }

        // Gọi query tìm kiếm ở Repo
        List<ClassBooking> searchResults = classBookingRepository.searchStudentsForPool(keyword, targetType);

        return searchResults.stream().map(booking -> {
            StudentProfiles profile = studentProfileRepository.findByUserId(booking.getStudentId()).orElse(null);

            boolean isInOtherDraft = booking.getStatus() == BookingStatus.PROPOSED_MATCH;
            boolean isAlreadyMatched = booking.getStatus() == BookingStatus.MATCHED || booking.getStatus() == BookingStatus.CONFIRMED;

            return StudentInClassResponse.builder()
                    .studentId(booking.getStudentId())
                    .studentName(profile != null && profile.getFullName() != null ? profile.getFullName() : "Học viên")
                    .targetType(profile != null ? profile.getTargetType() : "UNKNOWN")
                    .discType(profile != null ? profile.getLatestDiscType() : "MIXED")
                    .createdAt(booking.getCreatedAt())
                    .isInOtherDraft(isInOtherDraft)
                    .isAlreadyMatched(isAlreadyMatched)
                    .build();
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentInClassResponse> getStudentsBySchedule(String dayOfWeek, String timeSlot, Long pathwayId) { // Bổ sung tham số
        DayOfWeekEnum dayEnum = DayOfWeekEnum.valueOf(dayOfWeek.toUpperCase());
        String shift = timeSlot.toUpperCase();

        List<ClassBooking> bookings = classBookingRepository.findKickoffBookingsBySchedule(dayEnum, shift, pathwayId);
        return mapBookingListToResponse(bookings);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ScheduleHeatmapResponse> getScheduleHeatmap() {
        List<Object[]> results = classBookingRepository.countWaitingStudentsBySchedule();

        return results.stream().map(row -> ScheduleHeatmapResponse.builder()
                .dayOfWeek(row[0] != null ? row[0].toString() : "MON")
                .timeSlot(row[1] != null ? row[1].toString() : "MORNING")
                .studentCount(((Number) row[2]).longValue())
                .build()
        ).collect(Collectors.toList());
    }

    // ==========================================================
    // 2. DEEP-DIVE POOL (TAG DRIVEN - TAB 2) - SMART BUCKET ENGINE
    // ==========================================================
    @Override
    public List<PoolHeatmapResponse> getDeepDiveHeatmap() {
        log.info("Admin is fetching Deep-dive Pool Heatmap data (Smart Bucket Engine)...");

        // 1. Lấy tất cả học sinh đang ở Bể chờ
        List<ClassBooking> allWaiting = classBookingRepository.findStudentsForAiMatching();
        if (allWaiting.isEmpty()) return new ArrayList<>();

        // 2. Lọc ra những booking thuộc diện TAG_DRIVEN (Chuyên sâu)
        List<Long> blueprintIds = allWaiting.stream().map(ClassBooking::getBlueprintId).distinct().collect(Collectors.toList());
        Map<Long, SessionBlueprint> bpMap = sessionBlueprintRepository.findAllById(blueprintIds).stream()
                .collect(Collectors.toMap(SessionBlueprint::getId, bp -> bp));

        List<ClassBooking> tagDrivenBookings = allWaiting.stream()
                .filter(b -> {
                    SessionBlueprint bp = bpMap.get(b.getBlueprintId());
                    return bp != null && "TAG_DRIVEN".equals(bp.getMatchingRule());
                })
                .collect(Collectors.toList());

        if (tagDrivenBookings.isEmpty()) return new ArrayList<>();

        // 3. Chuẩn bị "Ba lô" chứa Thẻ (Tags) của học sinh
        // 3. Chuẩn bị "Ba lô" chứa Thẻ (Tags) của học sinh (CÓ KÍNH LỌC THỜI GIAN)
        List<Long> studentIds = tagDrivenBookings.stream().map(ClassBooking::getStudentId).distinct().collect(Collectors.toList());

        List<StudentJourney> activeJourneys = studentJourneyRepository.findByStudentIdInAndStatus(studentIds, JourneyStatus.IN_PROGRESS);
        Map<Long, LocalDateTime> userJourneyStartMap = activeJourneys.stream()
                .collect(Collectors.toMap(StudentJourney::getStudentId, StudentJourney::getCreatedAt, (existing, replacement) -> existing));

        List<UserTag> allDynamicTags = userTagRepository.findByUserIdIn(studentIds);
        List<UserTag> dynamicUserTags = allDynamicTags.stream()
                .filter(tag -> {
                    LocalDateTime journeyStart = userJourneyStartMap.get(tag.getUserId());
                    if (journeyStart == null || tag.getAssignedAt() == null) return true;
                    return !tag.getAssignedAt().isBefore(journeyStart);
                })
                .collect(Collectors.toList());

        Map<Long, String> tagIdToKeyMap = tagRepository.findAll().stream().collect(Collectors.toMap(Tag::getId, Tag::getTagKey));

        Map<Long, List<String>> userDynamicTagsMap = dynamicUserTags.stream()
                .collect(Collectors.groupingBy(UserTag::getUserId,
                        Collectors.mapping(ut -> tagIdToKeyMap.getOrDefault(ut.getTagId(), ""), Collectors.toList())));

        Map<Long, List<String>> studentTagsMap = studentProfileRepository.findByUserIdIn(studentIds).stream()
                .collect(Collectors.toMap(p -> p.getUser().getId(), p -> {
                    List<String> tags = new ArrayList<>();
                    if (p.getLatestDiscType() != null) tags.add("DISC_" + p.getLatestDiscType());
                    if (p.getTargetType() != null) tags.add(p.getTargetType());
                    tags.addAll(userDynamicTagsMap.getOrDefault(p.getUser().getId(), new ArrayList<>()));
                    return tags;
                }));

        List<PoolHeatmapResponse> responses = new ArrayList<>();

        // 4. Nhóm học sinh theo [Pathway + SessionIndex + Blueprint]
        Map<String, List<ClassBooking>> groupedBookings = tagDrivenBookings.stream()
                .collect(Collectors.groupingBy(b -> b.getPathwayId() + "_" + b.getTargetSessionIndex() + "_" + b.getBlueprintId()));

        for (Map.Entry<String, List<ClassBooking>> entry : groupedBookings.entrySet()) {
            List<ClassBooking> group = entry.getValue();
            ClassBooking sample = group.get(0);
            Long blueprintId = sample.getBlueprintId();

            CoachingPathway pathway = pathwayRepository.findById(sample.getPathwayId()).orElse(null);
            String pathwayName = (pathway != null) ? pathway.getName() : "Lộ trình Coaching";
            String targetType = (pathway != null && pathway.getTargetAgeGroup() != null) ? pathway.getTargetAgeGroup() : "CHƯA PHÂN LOẠI";
            Integer sessionIndex = sample.getTargetSessionIndex() != null ? sample.getTargetSessionIndex() : 1;

            // 5. Tìm xem Blueprint này yêu cầu những Tag gì
            List<BlueprintMatchingTag> reqMappings = blueprintMatchingTagRepository.findByBlueprintId(blueprintId);
            List<String> blueprintTags = reqMappings.stream()
                    .map(m -> tagIdToKeyMap.getOrDefault(m.getTagId(), "UNKNOWN"))
                    .filter(t -> !t.equals("UNKNOWN"))
                    .collect(Collectors.toList());

            // 6. KHỞI TẠO CÁC XÔ ĐẾM (Đảm bảo Blueprint có tag gì thì hiển thị ra tag đó dù 0 người)
            Map<String, Long> tagCounts = new java.util.HashMap<>();
            for (String bTag : blueprintTags) {
                tagCounts.put(bTag, 0L);
            }
            String noTagBucket = "CHƯA LÀM KHẢO SÁT / THIẾU THẺ";
            tagCounts.put(noTagBucket, 0L);

            // 7. Thả học sinh vào các xô
            for (ClassBooking booking : group) {
                List<String> myTags = studentTagsMap.getOrDefault(booking.getStudentId(), new ArrayList<>());
                String assignedBucket = noTagBucket;

                for (String bTag : blueprintTags) {
                    if (myTags.contains(bTag)) {
                        assignedBucket = bTag;
                        break;
                    }
                }
                tagCounts.put(assignedBucket, tagCounts.get(assignedBucket) + 1);
            }

            // 8. Đóng gói kết quả gửi lên UI
            for (Map.Entry<String, Long> tagEntry : tagCounts.entrySet()) {
                if (tagEntry.getKey().equals(noTagBucket) && tagEntry.getValue() == 0) {
                    continue; // Ẩn xô "Chưa có thẻ" nếu rỗng cho đỡ rác UI
                }

                // Check cảnh báo chờ lâu (hasOverdue)
                boolean hasOverdue = group.stream().anyMatch(b -> {
                    List<String> myTags = studentTagsMap.getOrDefault(b.getStudentId(), new ArrayList<>());
                    boolean isThisBucket = false;
                    if (tagEntry.getKey().equals(noTagBucket)) {
                        isThisBucket = blueprintTags.stream().noneMatch(myTags::contains);
                    } else {
                        isThisBucket = myTags.contains(tagEntry.getKey());
                    }

                    if (isThisBucket) {
                        LocalDateTime waitTime = b.getWaitingSince() != null ? b.getWaitingSince() : b.getCreatedAt();
                        return waitTime.isBefore(LocalDateTime.now().minusDays(3));
                    }
                    return false;
                });

                responses.add(PoolHeatmapResponse.builder()
                        .timeSlot("FLEXIBLE") // Deep-dive ko cần giờ cụ thể
                        .tagKey(tagEntry.getKey())
                        .waitingCount(tagEntry.getValue())
                        .targetType(targetType)
                        .pathwayName(pathwayName)
                        .sessionIndex(sessionIndex)
                        .hasOverdue(hasOverdue)
                        .build());
            }
        }
        return responses;
    }

    @Override
    public List<StudentInClassResponse> getStudentsByHeatmapCell(String tagKey, String pathwayName, Integer sessionIndex) {
        log.info("Admin is viewing Deep-Dive Pool - Tag: {}, Pathway: {}, Session: {}", tagKey, pathwayName, sessionIndex);

        // 1. Lấy tất cả bookings thuộc TAG_DRIVEN
        List<ClassBooking> allWaiting = classBookingRepository.findStudentsForAiMatching();

        List<Long> blueprintIds = allWaiting.stream().map(ClassBooking::getBlueprintId).distinct().collect(Collectors.toList());
        Map<Long, SessionBlueprint> bpMap = sessionBlueprintRepository.findAllById(blueprintIds).stream()
                .collect(Collectors.toMap(SessionBlueprint::getId, bp -> bp));

        List<ClassBooking> tagDrivenBookings = allWaiting.stream()
                .filter(b -> {
                    SessionBlueprint bp = bpMap.get(b.getBlueprintId());
                    return bp != null && "TAG_DRIVEN".equals(bp.getMatchingRule());
                })
                .collect(Collectors.toList());

        // 2. Lọc chính xác theo Lộ trình và Buổi học (Tránh mix lộn xộn các Lộ trình với nhau)
        List<ClassBooking> targetBookings = tagDrivenBookings.stream()
                .filter(b -> {
                    CoachingPathway pathway = pathwayRepository.findById(b.getPathwayId()).orElse(null);
                    String pName = (pathway != null) ? pathway.getName() : "Lộ trình Coaching";
                    Integer sIndex = b.getTargetSessionIndex() != null ? b.getTargetSessionIndex() : 1;
                    return pName.equals(pathwayName) && sIndex.equals(sessionIndex);
                })
                .collect(Collectors.toList());

        if (targetBookings.isEmpty()) return new ArrayList<>();

        // 3. Phân bucket y như Heatmap để bốc đúng danh sách học sinh
        List<Long> studentIds = targetBookings.stream().map(ClassBooking::getStudentId).distinct().collect(Collectors.toList());
        List<UserTag> dynamicUserTags = userTagRepository.findByUserIdIn(studentIds);
        Map<Long, String> tagIdToKeyMap = tagRepository.findAll().stream().collect(Collectors.toMap(Tag::getId, Tag::getTagKey));

        Map<Long, List<String>> userDynamicTagsMap = dynamicUserTags.stream()
                .collect(Collectors.groupingBy(UserTag::getUserId,
                        Collectors.mapping(ut -> tagIdToKeyMap.getOrDefault(ut.getTagId(), ""), Collectors.toList())));

        Map<Long, List<String>> studentTagsMap = studentProfileRepository.findByUserIdIn(studentIds).stream()
                .collect(Collectors.toMap(p -> p.getUser().getId(), p -> {
                    List<String> tags = new ArrayList<>();
                    if (p.getLatestDiscType() != null) tags.add("DISC_" + p.getLatestDiscType());
                    if (p.getTargetType() != null) tags.add(p.getTargetType());
                    tags.addAll(userDynamicTagsMap.getOrDefault(p.getUser().getId(), new ArrayList<>()));
                    return tags;
                }));

        Long blueprintId = targetBookings.get(0).getBlueprintId();
        List<BlueprintMatchingTag> reqMappings = blueprintMatchingTagRepository.findByBlueprintId(blueprintId);
        List<String> blueprintTags = reqMappings.stream()
                .map(m -> tagIdToKeyMap.getOrDefault(m.getTagId(), "UNKNOWN"))
                .filter(t -> !t.equals("UNKNOWN"))
                .collect(Collectors.toList());

        String noTagBucket = "CHƯA LÀM KHẢO SÁT / THIẾU THẺ";
        List<ClassBooking> matchingBookings = new ArrayList<>();

        for (ClassBooking booking : targetBookings) {
            List<String> myTags = studentTagsMap.getOrDefault(booking.getStudentId(), new ArrayList<>());
            String assignedBucket = noTagBucket;

            // 🔥 LOGIC MỚI: AI quét các Thẻ của học sinh (đã được sắp xếp Mới Nhất -> Cũ Nhất)
            for (String myTag : myTags) {
                // Nếu thẻ mới nhất này nằm trong danh sách Blueprint đang tìm kiếm
                if (blueprintTags.contains(myTag)) {
                    assignedBucket = myTag;
                    break; // Thoát luôn! Phớt lờ các thẻ cũ nằm dưới đáy ba lô
                }
            }

            // Nếu học sinh nằm đúng trong Xô mà Admin đang click xem -> Thêm vào list trả về
            if (tagKey.equals(assignedBucket)) {
                matchingBookings.add(booking);
            }
        }

        return mapBookingListToResponse(matchingBookings);
    }

    private List<StudentInClassResponse> mapBookingListToResponse(List<ClassBooking> bookings) {
        return bookings.stream().map(booking -> {
            StudentProfiles profile = studentProfileRepository.findByUserId(booking.getStudentId()).orElse(null);
            boolean isInOtherDraft = booking.getStatus() == BookingStatus.PROPOSED_MATCH && booking.getMatchedClassId() != null;

            // 🔥 FIX 1: Lấy chuẩn xác DISC Type từ Hồ sơ học sinh
            String actualDiscType = (profile != null && profile.getLatestDiscType() != null)
                    ? profile.getLatestDiscType()
                    : "CHƯA TEST";

            // 🔥 FIX 2: Bổ sung Pathway (Lộ trình) để UI không bị null
            String pName = "N/A";
            if (booking.getPathwayId() != null) {
                CoachingPathway pathway = pathwayRepository.findById(booking.getPathwayId()).orElse(null);
                if (pathway != null) {
                    pName = pathway.getName();
                }
            }

            return StudentInClassResponse.builder()
                    .bookingId(booking.getId())
                    .studentId(booking.getStudentId())
                    .studentName(profile != null && profile.getFullName() != null ? profile.getFullName() : "Học viên ẩn danh")
                    .targetType(profile != null ? profile.getTargetType() : "UNKNOWN")

                    // Gắn lại đúng biến
                    .discType(actualDiscType)

                    .classId(booking.getMatchedClassId())
                    .createdAt(booking.getWaitingSince() != null ? booking.getWaitingSince() : booking.getCreatedAt())
                    .isInOtherDraft(isInOtherDraft)
                    .isAlreadyMatched(false)

                    // Gắn nốt các trường còn thiếu
                    .pathwayId(booking.getPathwayId())
                    .pathwayName(pName)
                    .bookingStatus(booking.getStatus() != null ? booking.getStatus().name() : null)
                    .build();
        }).collect(Collectors.toList());
    }

    private String formatTimeSlotDisplay(String dayOfWeek, String timeSlot) {
        try {
            String shortDay = dayOfWeek.length() >= 3 ? dayOfWeek.substring(0, 3).toUpperCase() : dayOfWeek;
            String shortTime = timeSlot.replace(":00", "").replace("-", "_").trim();
            return shortDay + "_" + shortTime;
        } catch (Exception e) {
            return dayOfWeek + "_" + timeSlot;
        }
    }

    // =======================================================================
    // 8. ĐẨY HỌC VIÊN TỪ LỚP NHÁP TRỞ LẠI BỂ CHỜ (KANBAN UNDO)
    // =======================================================================
    @Override
    @Transactional
    public Boolean returnStudentToPool(Long studentId, Long classId) {
        log.info("Admin is kicking Student {} out of Draft Class {} back to Pool", studentId, classId);

        // Tìm booking đang bị kẹt ở lớp nháp này
        ClassBooking booking = classBookingRepository.findByStudentIdAndMatchedClassIdAndStatus(
                        studentId, classId, BookingStatus.PROPOSED_MATCH)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy học viên này trong Lớp Nháp tương ứng."));

        // Trả về Bể chờ
        booking.setMatchedClassId(null);
        booking.setStatus(BookingStatus.WAITING);
        classBookingRepository.save(booking);

        return true;
    }

    // =======================================================================
    // 9. XÓA LỚP NHÁP (DRAFT) VÀ GIẢI PHÓNG HỌC VIÊN
    // =======================================================================
    @Override
    @Transactional
    public Boolean deleteDraftClass(Long classId) {
        log.info("Admin is deleting Draft Class {}", classId);
        ClassEntity draftClass = classRepository.findById(classId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Lớp Nháp này."));

        if (draftClass.getStatus() != ClassStatus.DRAFT) {
            throw new RuntimeException("Chỉ được xóa lớp ở trạng thái DRAFT (Nháp).");
        }

        // 1. Giải phóng toàn bộ học sinh đang bị kẹt trong lớp nháp này
        List<ClassBooking> stuckBookings = classBookingRepository.findByMatchedClassId(classId);
        for (ClassBooking booking : stuckBookings) {
            booking.setMatchedClassId(null);
            booking.setStatus(BookingStatus.WAITING);
        }
        classBookingRepository.saveAll(stuckBookings);

        // 2. Xóa Lịch dự kiến (nếu có)
        classScheduleRepository.findFirstByClassIdOrderByStartTimeAsc(classId)
                .ifPresent(classScheduleRepository::delete);

        // 3. Xóa bản ghi Lớp
        classRepository.delete(draftClass);

        return true;
    }

    // =======================================================================
    // 10. TẠO KHUNG LỚP NHÁP TRỐNG (ĐỂ ADMIN KÉO THẢ VÀO)
    // =======================================================================
    // =======================================================================
    // 10. TẠO KHUNG LỚP NHÁP TRỐNG (ĐỂ ADMIN KÉO THẢ VÀO)
    // =======================================================================
    @Override
    @Transactional
    public Boolean createEmptyDraft(CreateEmptyDraftRequest request) {
        log.info("Admin is creating an EMPTY Draft Class...");

        SessionBlueprint blueprint = sessionBlueprintRepository.findById(request.getBlueprintId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Blueprint."));

        // 🔥 LOGIC TẠO TIÊU ĐỀ LỚP BÀI BẢN VÀ CHUYÊN NGHIỆP
        String shiftInfo = "Linh hoạt";

        // 1. Ưu tiên xét theo Giờ cụ thể nếu Admin có chọn Ngày Giờ Khai Giảng
        if (request.getStartTime() != null) {
            int hour = request.getStartTime().getHour();
            if (hour >= 5 && hour < 12) {
                shiftInfo = "Ca Sáng";
            } else if (hour >= 12 && hour < 18) {
                shiftInfo = "Ca Chiều";
            } else {
                shiftInfo = "Ca Tối";
            }
        }
        // 2. Nếu Admin không chọn giờ cụ thể, dịch từ chữ tiếng Anh của TimeSlot (VD: MORNING)
        else if (request.getTimeSlot() != null) {
            String slotStr = request.getTimeSlot().toUpperCase();
            if (slotStr.contains("MORNING")) shiftInfo = "Ca Sáng";
            else if (slotStr.contains("AFTERNOON")) shiftInfo = "Ca Chiều";
            else if (slotStr.contains("EVENING") || slotStr.contains("NIGHT")) shiftInfo = "Ca Tối";
        }

        // Ghép Tên Blueprint + Ca học
        String bpName = blueprint.getName() != null ? blueprint.getName() : "Giáo trình Coaching";
        String professionalTitle = String.format("Đề xuất: %s - [%s]", bpName, shiftInfo);

        // ===========================================

        // 1. Tạo Lớp
        ClassEntity draftClass = new ClassEntity();
        draftClass.setStatus(ClassStatus.DRAFT);
        draftClass.setBlueprintId(blueprint.getId());
        draftClass.setInstructorId(request.getCoachId());
        draftClass.setTargetStudentCount(request.getCapacity() != null ? request.getCapacity() : 10);
        draftClass.setSchedulePattern(request.getTimeSlot());

        // GẮN TIÊU ĐỀ MỚI VÀO ĐÂY
        draftClass.setTitle(professionalTitle);

        draftClass.setRequiresPaymentBeforeConfirm(true);

        // Lấy ID loại lớp Coaching
        draftClass.setClassTypeId(classTypeRepository.findByCode(EClassType.GROUP_COACHING).get().getId());
        draftClass = classRepository.save(draftClass);

        // 2. Tạo lịch học dự kiến (nếu có chọn ngày)
        if (request.getStartTime() != null) {
            int duration = blueprint.getDurationMinutes() != null ? blueprint.getDurationMinutes() : 120;
            ClassSchedule schedule = ClassSchedule.builder()
                    .classId(draftClass.getId())
                    .instructorId(request.getCoachId())
                    .startTime(request.getStartTime())
                    .endTime(request.getStartTime().plusMinutes(duration))
                    .title(blueprint.getName() != null ? blueprint.getName() : "Buổi học")
                    .operatorStatus("PENDING")
                    .recapStatus("DRAFT")
                    .isCompleted(false)
                    .isCancelled(false)
                    .build();
            classScheduleRepository.save(schedule);
        }

        log.info("✅ Đã tạo Khung Lớp Nháp thành công: {}", professionalTitle);
        return true;
    }
}