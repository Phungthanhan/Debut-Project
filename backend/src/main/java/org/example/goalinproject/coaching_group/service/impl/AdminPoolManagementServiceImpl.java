package org.example.goalinproject.coaching_group.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.coaching_group.dto.request.CreateDraftClassFromPoolRequest;
import org.example.goalinproject.coaching_group.dto.request.MoveStudentRequest;
import org.example.goalinproject.coaching_group.dto.response.PoolHeatmapResponse;
import org.example.goalinproject.coaching_group.dto.response.ScheduleHeatmapResponse;
import org.example.goalinproject.coaching_group.dto.response.StudentInClassResponse;
import org.example.goalinproject.coaching_group.enums.BookingStatus;
import org.example.goalinproject.coaching_group.enums.DayOfWeekEnum;
import org.example.goalinproject.coaching_group.service.AdminPoolManagementService;
import org.example.goalinproject.enrollment.enums.EClassType;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.enrollment.enums.ClassStatus;
import org.example.goalinproject.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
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

    @Override
    public List<PoolHeatmapResponse> getPoolHeatmap() {
        log.info("Admin is fetching Pool Heatmap data...");

        List<Object[]> results = classBookingRepository.getPoolHeatmapData();

        return results.stream().map(row -> {
            String dayOfWeek = row[0].toString();
            String rawTimeSlot = row[1].toString();
            String tagKey = row[2].toString();
            Long count = (Long) row[3];

            // Bốc 3 trường mới ra (Nhớ check null cho an toàn)
            String targetType = row[4] != null ? row[4].toString() : "UNKNOWN";
            String pathwayName = row[5] != null ? row[5].toString() : "Lộ trình Coaching";
            Integer sessionIndex = row[6] != null ? (Integer) row[6] : 1;

            String formattedTimeSlot = formatTimeSlotDisplay(dayOfWeek, rawTimeSlot);

            return PoolHeatmapResponse.builder()
                    .timeSlot(formattedTimeSlot)
                    .tagKey(tagKey)
                    .waitingCount(count)
                    .targetType(targetType)      // Map vào DTO
                    .pathwayName(pathwayName)    // Map vào DTO
                    .sessionIndex(sessionIndex)  // Map vào DTO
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

        // Cập nhật: Cho phép lôi học sinh từ cả WAITING và PROPOSED_MATCH (Lỡ AI xếp sai, Admin tự bốc ra xếp lại)
        if (booking.getStatus() != BookingStatus.WAITING && booking.getStatus() != BookingStatus.PROPOSED_MATCH) {
            throw new RuntimeException("Chỉ có thể xếp lớp cho học sinh đang ở trạng thái WAITING hoặc PROPOSED_MATCH.");
        }

        // 2. Tìm lớp đích
        ClassEntity targetClass = classRepository.findById(request.getToClassId())
                .orElseThrow(() -> new RuntimeException("Lớp học đích không tồn tại."));

        // 3. THỰC THI GÁN LỚP VỚI LOGIC THÔNG MINH
        booking.setMatchedClassId(targetClass.getId());

        if (targetClass.getStatus() == ClassStatus.DRAFT) {
            // Nhét vào lớp nháp -> Đợi Admin duyệt tổng thể -> Status = PROPOSED_MATCH
            booking.setStatus(BookingStatus.PROPOSED_MATCH);
            log.info("Đã ghép User {} vào Lớp Đề Xuất (DRAFT) {}.", request.getUserId(), targetClass.getId());

        } else {
            // Lớp đã KHAI GIẢNG hoặc MỞ (OPEN)
            int currentSession = booking.getTargetSessionIndex() != null ? booking.getTargetSessionIndex() : 1;

            if (currentSession == 1) {
                // Đang chờ học Buổi 1 -> Cần đóng nốt 70% tiền -> Status = MATCHED
                booking.setStatus(BookingStatus.MATCHED);
                log.info("Đã ghép User {} vào Lớp {}. Chờ học viên thanh toán nốt 70%.", request.getUserId(), targetClass.getId());
            } else {
                // Từ Buổi 2 trở đi (Đã thanh toán full nguyên gói từ trước) -> Vào thẳng lớp luôn!
                booking.setStatus(BookingStatus.CONFIRMED);

                // Sinh luôn thẻ học viên (ClassParticipation)
                ClassParticipation participation = new ClassParticipation();
                participation.setClassId(targetClass.getId());
                Long profileId = studentProfileRepository.findByUserId(request.getUserId()).get().getId();
                participation.setStudentId(profileId);
                participation.setLeadStatus(org.example.goalinproject.class_preparation.enums.LeadStatus.CONVERTED);
                classParticipationRepository.save(participation);

                log.info("VIP: User {} được chuyển thẳng vào Lớp {} (Buổi {}). Không cần thanh toán thêm.",
                        request.getUserId(), targetClass.getId(), currentSession);
            }
        }

        classBookingRepository.save(booking);

        return true;
    }

    // =======================================================================
    // 5. LẤY CHI TIẾT HỌC SINH ĐANG CHỜ TRONG 1 Ô HEATMAP (Bổ sung cờ hiệu)
    // =======================================================================
    @Override
    public List<StudentInClassResponse> getStudentsByHeatmapCell(String tagKey, String timeSlot) {
        log.info("Admin is viewing Pool Group - Tag: {}", tagKey);
        List<ClassBooking> waitingBookings = classBookingRepository.findWaitingBookingsByTag(tagKey);

        return waitingBookings.stream().map(booking -> {
            StudentProfiles profile = studentProfileRepository.findByUserId(booking.getStudentId()).orElse(null);
            boolean isInOtherDraft = booking.getStatus() == BookingStatus.PROPOSED_MATCH && booking.getMatchedClassId() != null;

            return StudentInClassResponse.builder()
                    .studentId(booking.getStudentId())
                    .studentName(profile != null && profile.getFullName() != null ? profile.getFullName() : "Học viên ẩn danh")
                    .targetType(profile != null ? profile.getTargetType() : "UNKNOWN")
                    .discType(profile != null ? profile.getLatestDiscType() : tagKey)
                    .classId(booking.getMatchedClassId())
                    .createdAt(booking.getUpdatedAt() != null ? booking.getUpdatedAt() : booking.getCreatedAt())
                    .isInOtherDraft(isInOtherDraft)
                    .isAlreadyMatched(false)
                    .build();
        }).collect(Collectors.toList());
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
    public List<StudentInClassResponse> getStudentsBySchedule(String dayOfWeek, String timeSlot) {
        // Parse String sang Enum
        DayOfWeekEnum dayEnum = DayOfWeekEnum.valueOf(dayOfWeek.toUpperCase());
        String shift = timeSlot.toUpperCase();

        // Gọi Repo
        List<ClassBooking> bookings = classBookingRepository.findWaitingBookingsBySchedule(dayEnum, shift);

        // Map sang DTO trả về cho Frontend (Dùng chung DTO với hàm getStudentsInHeatmapCell)
        return bookings.stream().map(booking -> {
            StudentProfiles student = studentProfileRepository.findByUserId(booking.getStudentId()).orElse(null);
            String studentName = student != null ? student.getFullName() : "Unknown";
            String targetType = student != null ? student.getTargetType() : "N/A";

            // Lấy tag_key từ BlueprintMatchingTag (nếu có) để hiển thị DISC tag
            String discType = "N/A";
            List<BlueprintMatchingTag> tags = blueprintMatchingTagRepository.findByBlueprintId((booking.getBlueprintId()));
            if (!tags.isEmpty()) {
                Tag tag = tagRepository.findById(tags.get(0).getTagId()).orElse(null);
                if (tag != null) discType = tag.getTagKey();
            }

            return StudentInClassResponse.builder()
                    .studentId(booking.getStudentId())
                    .studentName(studentName)
                    .bookingStatus(booking.getStatus().name())
                    .createdAt(booking.getCreatedAt())
                    .targetType(targetType)
                    .discType(discType)
                    .build();
        }).collect(Collectors.toList());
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
}