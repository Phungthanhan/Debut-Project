package org.example.goalinproject.coaching_group.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.class_service_management.enums.EOperatorStatus;
import org.example.goalinproject.coaching_group.dto.request.OpenClassRequest;
import org.example.goalinproject.coaching_group.dto.response.*;
import org.example.goalinproject.coaching_group.enums.BookingStatus;
import org.example.goalinproject.coaching_group.enums.CoachingGroupActivityAction;
import org.example.goalinproject.coaching_group.service.AdminClassManagementService;
import org.example.goalinproject.enrollment.enums.ClassStatus;
import org.example.goalinproject.enrollment.enums.EClassType;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdminClassManagementServiceImpl implements AdminClassManagementService {

    private final SessionBlueprintRepository blueprintRepository;
    private final ClassRepository classRepository;
    private final ClassScheduleRepository classScheduleRepository;

    // TIÊM THÊM ĐỂ PHỤC VỤ LOGIC DUYỆT LỚP CỦA AI
    private final ClassBookingRepository classBookingRepository;
    private final ClassParticipationRepository classParticipationRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final ClassTypeRepository classTypeRepository;
    private final InstructorProfileRepository instructorProfileRepository;
    private final CoachingGroupActivityLogRepository coachingGroupActivityLogRepository;
    private final UserRepository userRepository; // Nhớ tiêm cái này vào nhé bác

    @Override
    @Transactional
    public OpenClassResponse openClass(OpenClassRequest request, Long adminId) {
        log.info("Admin is manually opening a new class for blueprint ID: {}", request.getBlueprintId());
        ClassType classType = classTypeRepository.findByCode(EClassType.GROUP_COACHING).orElseThrow(() -> new RuntimeException("Class type not found"));

        SessionBlueprint blueprint = blueprintRepository.findById(request.getBlueprintId())
                .orElseThrow(() -> new RuntimeException("Blueprint không tồn tại"));

        ClassEntity newClass = new ClassEntity();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        String formattedDate = request.getTimeSlot().format(formatter);
        String classTitle = request.getTitle() != null ? request.getTitle() : (blueprint.getName() + " - " + formattedDate);

        newClass.setTitle(classTitle);
        newClass.setClassTypeId(classType.getId());
        newClass.setBlueprintId(blueprint.getId());
        newClass.setOperatorId(request.getOperatorId());
        newClass.setRequiresPaymentBeforeConfirm(Boolean.TRUE);
        newClass.setInstructorId(request.getCoachId());
        newClass.setTargetStudentCount(request.getMaxSize());
        newClass.setPrice(BigDecimal.ZERO);
        newClass.setStatus(ClassStatus.OPEN);
        newClass.setSchedulePattern("Khai giảng lúc: " + request.getTimeSlot().format(DateTimeFormatter.ofPattern("HH:mm")));

        // Lưu lớp để lấy ID
        newClass = classRepository.save(newClass);
// Lấy thời lượng từ Blueprint (Giả sử mặc định là 120 phút nếu chưa nhập)
        int durationMinutes = blueprint.getDurationMinutes() != null ? blueprint.getDurationMinutes() : 120;

        ClassSchedule firstSchedule = new ClassSchedule();
        firstSchedule.setClassId(newClass.getId());
        firstSchedule.setInstructorId(request.getCoachId());
        firstSchedule.setOperatorId(request.getOperatorId());
        firstSchedule.setStartTime(request.getTimeSlot());
        firstSchedule.setEndTime(request.getTimeSlot().plusMinutes(durationMinutes)); // 🔥 Tự tính giờ kết thúc
        firstSchedule.setIsCancelled(false);
        classScheduleRepository.save(firstSchedule);

        // 🔥 LOGIC MỚI: BỐC HỌC SINH TỪ BỂ CHỜ NHÉT VÀO LỚP
        Pageable limit = PageRequest.of(0, request.getMaxSize()); // Lấy đúng bằng capacity của lớp
        List<ClassBooking> waitingStudents = classBookingRepository
                .findByBlueprintIdAndStatusOrderByCreatedAtAsc(blueprint.getId(), BookingStatus.WAITING, limit)
                .getContent();

        for (ClassBooking booking : waitingStudents) {
            // Gắn mã lớp vào vé của học sinh
            booking.setMatchedClassId(newClass.getId());

            int currentSession = booking.getTargetSessionIndex() != null ? booking.getTargetSessionIndex() : 1;

            if (currentSession == 1) {
                // Đợi buổi 1 -> Cọc 30% -> Chuyển MATCHED để giục đóng nốt
                booking.setStatus(BookingStatus.MATCHED);
            } else {
                // Từ buổi 2 -> Full tiền -> Cho thẳng vào lớp
                booking.setStatus(BookingStatus.CONFIRMED);

                ClassParticipation participation = new ClassParticipation();
                participation.setClassId(newClass.getId());
                Long profileId = studentProfileRepository.findByUserId(booking.getStudentId()).get().getId();
                participation.setStudentId(profileId);
                participation.setLeadStatus(org.example.goalinproject.class_preparation.enums.LeadStatus.CONVERTED);
                classParticipationRepository.save(participation);
            }
            classBookingRepository.save(booking);
        }

        log.info("Lớp {} đã tạo thành công. Đã bốc {} học sinh từ bể chờ vào lớp.", newClass.getId(), waitingStudents.size());
        logActivity(newClass.getId(), adminId, userRepository.findById(adminId).get().getEmail(), CoachingGroupActivityAction.CREATE_CLASS, "Khởi tạo lớp mới từ Blueprint " + request.getBlueprintId());
        return OpenClassResponse.builder()
                .classId(newClass.getId())
                .build();
    }

    // =======================================================================
    // 2. DUYỆT LỚP ĐỀ XUẤT (ADMIN CHỐT GIẢNG VIÊN CHO LỚP DO AI GOM)
    // =======================================================================
    @Override
    @Transactional
    public OpenClassResponse approveDraftClass(Long classId, Long coachId, LocalDateTime timeSlot) {
        log.info("Admin is approving DRAFT class ID {} with coach {}", classId, coachId);

        // 1. Tìm lớp DRAFT
        ClassEntity draftClass = classRepository.findById(classId)
                .orElseThrow(() -> new RuntimeException("Lớp học không tồn tại"));

        if (draftClass.getStatus() != ClassStatus.DRAFT) {
            throw new RuntimeException("Chỉ có thể duyệt lớp đang ở trạng thái Đề xuất (DRAFT)");
        }

        // 2. Cập nhật thông tin Lớp thành OPEN
        draftClass.setInstructorId(coachId);
        draftClass.setStatus(ClassStatus.OPEN);
        draftClass.setSchedulePattern("Khai giảng lúc: " + timeSlot.format(DateTimeFormatter.ofPattern("HH:mm")));
        classRepository.save(draftClass);

        // 3. Tạo Lịch học
        ClassSchedule firstSchedule = new ClassSchedule();
        firstSchedule.setClassId(draftClass.getId());
        firstSchedule.setInstructorId(coachId);
        firstSchedule.setStartTime(timeSlot);
        firstSchedule.setEndTime(timeSlot.plusHours(2));
        firstSchedule.setIsCancelled(false);
        classScheduleRepository.save(firstSchedule);

        // 4. MỞ KHÓA CHO HỌC SINH (Chuyển từ PROPOSED_MATCH sang MATCHED hoặc CONFIRMED)
        List<ClassBooking> proposedBookings = classBookingRepository.findByMatchedClassIdAndStatus(classId, BookingStatus.PROPOSED_MATCH);

        for (ClassBooking booking : proposedBookings) {
            int currentSession = booking.getTargetSessionIndex() != null ? booking.getTargetSessionIndex() : 1;

            if (currentSession == 1) {
                // Đang đợi buổi 1 -> Mới cọc 30% -> Chuyển thành MATCHED để giục đi đóng tiền nốt
                booking.setStatus(BookingStatus.MATCHED);
            } else {
                // Từ buổi 2 trở đi -> Đã full tiền -> Chuyển thành CONFIRMED và cho vào lớp luôn
                booking.setStatus(BookingStatus.CONFIRMED);

                ClassParticipation participation = new ClassParticipation();
                participation.setClassId(draftClass.getId());
                Long profileId = studentProfileRepository.findByUserId(booking.getStudentId()).get().getId();
                participation.setStudentId(profileId);
                participation.setLeadStatus(org.example.goalinproject.class_preparation.enums.LeadStatus.CONVERTED);
                classParticipationRepository.save(participation);
            }
            classBookingRepository.save(booking);
        }

        log.info("Successfully approved DRAFT class ID {}. Unlocked {} students.", classId, proposedBookings.size());

        return OpenClassResponse.builder()
                .classId(draftClass.getId())
                .build();
    }

    // Nhớ khai báo hàm này trong interface AdminClassManagementService nữa nhé
    // Nhớ tiêm thêm cái này ở đầu file nhé:
    // private final ClassTypeRepository classTypeRepository;

    @Override
    public List<CoachingClassAdminResponse> getClassesByStatus(String statusStr) {

        // 1. Lấy ID của phân hệ GROUP_COACHING
        ClassType groupCoachingType = classTypeRepository.findByCode(EClassType.GROUP_COACHING)
                .orElseThrow(() -> new RuntimeException("Lỗi cấu hình hệ thống"));

        Long targetTypeId = groupCoachingType.getId();

        List<ClassEntity> classes;

        // 2. Lọc lớp theo Status
        if (statusStr != null && !statusStr.isBlank()) {
            try {
                ClassStatus status = ClassStatus.valueOf(statusStr.toUpperCase());
                classes = classRepository.findByStatusAndClassTypeIdOrderByCreatedAtDesc(status, targetTypeId);
            } catch (IllegalArgumentException e) {
                classes = classRepository.findByClassTypeIdOrderByCreatedAtDesc(targetTypeId);
            }
        } else {
            classes = classRepository.findByClassTypeIdOrderByCreatedAtDesc(targetTypeId);
        }

        // 3. MAP SANG DTO ĐỂ FRONTEND HIỂN THỊ ĐẸP
        return classes.stream().map(clazz -> {
            // Lấy tên giảng viên
            String instructorName = null;
            if (clazz.getInstructorId() != null) {
                instructorName = instructorProfileRepository.findById(clazz.getInstructorId())
                        .map(org.example.goalinproject.entity.InstructorProfile::getFullName)
                        .orElse("N/A");
            }

            String opName = null;
            if (clazz.getOperatorId() != null) {
                opName = userRepository.findById(clazz.getOperatorId())
                        .map(User::getFullName)
                        .orElse("Không xác định");
            }

            // Lấy lịch khai giảng (buổi học đầu tiên)
            LocalDateTime startDate = classScheduleRepository.findFirstByClassIdOrderByStartTimeAsc(clazz.getId())
                    .map(ClassSchedule::getStartTime)
                    .orElse(null);

            // Lấy sĩ số thực tế (Dùng lại hàm count có sẵn của bác)
            long enrolledCount = classParticipationRepository.countConfirmedParticipants(clazz.getId());

            return CoachingClassAdminResponse.builder()
                    .id(clazz.getId())
                    .title(clazz.getTitle())
                    .blueprintId(clazz.getBlueprintId())
                    .instructorId(clazz.getInstructorId())
                    .instructorName(instructorName)
                    .operatorId(clazz.getOperatorId())
                    .operatorName(opName)
                    .operatorStatus(clazz.getOperatorStatus())
                    .capacity(clazz.getTargetStudentCount()) // DB của bác dùng trường này
                    .enrolledCount(enrolledCount)
                    .startDate(startDate) // 🔥 Đã có lịch khai giảng!
                    .status(clazz.getStatus().name())
                    .build();
        }).collect(java.util.stream.Collectors.toList());
    }

    @Override
    public List<StudentInClassResponse> getStudentsByClassId(Long classId) {
        log.info("Fetching students for class ID: {}", classId);

        // 1. Tìm tất cả các Booking đang được gán vào lớp này
        // (Bao gồm cả PROPOSED_MATCH, MATCHED, CONFIRMED)
        List<ClassBooking> bookings = classBookingRepository.findByMatchedClassId(classId);

        // 2. Map sang DTO và chọc vào Profile để lấy Tên + Tính cách
        return bookings.stream().map(booking -> {

            // Theo cấu trúc DB của bác: studentId trong bảng class_bookings chính là user_id
            StudentProfiles profile = studentProfileRepository.findByUserId(booking.getStudentId())
                    .orElse(null);

            return StudentInClassResponse.builder()
                    .studentId(booking.getStudentId())
                    .studentName(profile != null && profile.getFullName() != null ? profile.getFullName() : "Học viên ẩn danh")
                    .targetType(profile != null ? profile.getTargetType() : "Chưa rõ")
                    .discType(profile != null ? profile.getLatestDiscType() : null)
                    .classId(classId)
                    .build();

        }).collect(java.util.stream.Collectors.toList());
    }

    // ... (Giữ nguyên code cũ của bác) ...

    // =======================================================================
    // 3. SỬA THÔNG TIN LỚP (ĐỔI MENTOR, ĐỔI GIỜ)
    // =======================================================================
    @Override
    @Transactional
    public Boolean updateClassInfo(Long classId, OpenClassRequest request, Long adminId) {
        log.info("Admin is updating class ID: {}", classId);

        ClassEntity clazz = classRepository.findById(classId)
                .orElseThrow(() -> new RuntimeException("Lớp học không tồn tại"));

        // Cập nhật thông tin cơ bản
        clazz.setTitle(request.getTitle() != null ? request.getTitle() : clazz.getTitle());
        clazz.setInstructorId(request.getCoachId());
        clazz.setTargetStudentCount(request.getMaxSize() != null ? request.getMaxSize() : clazz.getTargetStudentCount());

        if (request.getOperatorId() != null && !request.getOperatorId().equals(clazz.getOperatorId())) {
            clazz.setOperatorId(request.getOperatorId());
            clazz.setOperatorStatus(EOperatorStatus.PENDING); // Đổi người thì phải reset status về PENDING để chờ họ duyệt lại
        }
        // Nếu admin force đổi status
        if (request.getStatus() != null) {
            clazz.setStatus(ClassStatus.valueOf(request.getStatus().toUpperCase()));
        }

        if (request.getTimeSlot() != null) {
            clazz.setSchedulePattern("Khai giảng lúc: " + request.getTimeSlot().format(DateTimeFormatter.ofPattern("HH:mm")));

            // Tìm và sửa lại lịch học buổi đầu tiên
            classScheduleRepository.findFirstByClassIdOrderByStartTimeAsc(classId)
                    .ifPresent(schedule -> {
                        schedule.setInstructorId(request.getCoachId());
                        schedule.setOperatorId(request.getOperatorId());
                        schedule.setStartTime(request.getTimeSlot());
                        schedule.setEndTime(request.getTimeSlot().plusHours(2));
                        classScheduleRepository.save(schedule);
                    });
        }
        logActivity(classId, adminId, userRepository.findById(adminId).get().getEmail(), CoachingGroupActivityAction.UPDATE_CLASS, "Đã cập nhật thông tin lớp");
        classRepository.save(clazz);
        return true;
    }

    // =======================================================================
    // 4. HỦY LỚP & NHẢ CÁ VỀ BỂ CHỜ
    // =======================================================================
    @Override
    @Transactional
    public Boolean cancelClassAndReleaseStudents(Long classId) {
        log.info("Admin is cancelling class ID: {}", classId);

        ClassEntity clazz = classRepository.findById(classId)
                .orElseThrow(() -> new RuntimeException("Lớp học không tồn tại"));

        // 1. Chuyển trạng thái lớp thành CANCELLED
        clazz.setStatus(ClassStatus.CANCELLED);
        classRepository.save(clazz);


        // 2. Hủy các buổi học trong Schedule
        List<ClassSchedule> schedules = classScheduleRepository.findByClassId(classId);
        for (ClassSchedule schedule : schedules) {
            schedule.setIsCancelled(true);
            classScheduleRepository.save(schedule);
        }

        // 3. NHẢ HỌC SINH VỀ LẠI BỂ CHỜ
        // Tìm tất cả các vé (bookings) đang được gắn với lớp này
        List<ClassBooking> bookings = classBookingRepository.findByMatchedClassId(classId);

        for (ClassBooking booking : bookings) {
            // Xóa mã lớp đã ghép, đổi lại thành WAITING để AI ghép lại vào đợt sau
            booking.setMatchedClassId(null);
            booking.setStatus(BookingStatus.WAITING);
            classBookingRepository.save(booking);

            // Tìm và xóa Participation (Danh sách học sinh chính thức trong lớp) nếu có
            studentProfileRepository.findByUserId(booking.getStudentId())
                    .flatMap(profile -> classParticipationRepository.findByStudentIdAndClassId(profile.getId(), classId))
                    .ifPresent(classParticipationRepository::delete);
        }

        log.info("Class {} has been cancelled. Released {} students back to waiting pool.", classId, bookings.size());
        return true;
    }

    @Override
    @Transactional
    public Boolean removeStudentAndReturnToPool(Long classId, Long userId, Long adminId) {
        // 1. Xóa trong danh sách chính thức (Participation)
        studentProfileRepository.findByUserId(userId).ifPresent(profile -> {
            classParticipationRepository.findByStudentIdAndClassId(profile.getId(), classId)
                    .ifPresent(classParticipationRepository::delete);
        });

        // 2. Tìm vé Booking, xóa mã lớp đã ghép, đổi thành WAITING
        classBookingRepository.findByStudentIdAndMatchedClassId(userId, classId).ifPresent(booking -> {
            booking.setMatchedClassId(null);
            booking.setStatus(BookingStatus.WAITING);
            classBookingRepository.save(booking);
        });
        logActivity(classId, adminId, userRepository.findById(adminId).get().getEmail(), CoachingGroupActivityAction.REMOVE_STUDENT, "Đưa học sinh ID " + userId + " về bể chờ");

        return true;
    }

    @Override
    public List<StudentInClassResponse> getAvailableStudentsForClass(Long classId) {
        ClassEntity clazz = classRepository.findById(classId).orElseThrow(() -> new RuntimeException("Lớp không tồn tại"));

        // Tìm tất cả học sinh đang WAITING của cái Blueprint này
        List<ClassBooking> waitingBookings = classBookingRepository.findByBlueprintIdAndStatusOrderByCreatedAtAsc(clazz.getBlueprintId(), BookingStatus.WAITING, Pageable.unpaged()).getContent();

        return waitingBookings.stream().map(booking -> {
            StudentProfiles profile = studentProfileRepository.findByUserId(booking.getStudentId()).orElse(null);
            return StudentInClassResponse.builder()
                    .studentId(booking.getStudentId())
                    .studentName(profile != null && profile.getFullName() != null ? profile.getFullName() : "Học viên ẩn danh")
                    .targetType(profile != null ? profile.getTargetType() : "Chưa rõ")
                    .discType(profile != null ? profile.getLatestDiscType() : null)
                    .classId(classId)
                    .build();
        }).collect(java.util.stream.Collectors.toList());
    }

    @Override
    @Transactional
    public Boolean addStudentToClass(Long classId, Long userId) {
        ClassEntity clazz = classRepository.findById(classId).orElseThrow();

        // Check xem lớp có bị Full không
        long enrolledCount = classParticipationRepository.countConfirmedParticipants(classId);
        if (enrolledCount >= clazz.getTargetStudentCount()) {
            throw new RuntimeException("Lớp đã đạt sĩ số tối đa, không thể thêm!");
        }

        // Tìm vé trong bể chờ của học sinh này
        ClassBooking booking = classBookingRepository.findByBlueprintIdAndStatusOrderByCreatedAtAsc(clazz.getBlueprintId(), BookingStatus.WAITING, Pageable.unpaged())
                .getContent().stream()
                .filter(b -> b.getStudentId().equals(userId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Học sinh này không còn trong bể chờ của chặng này."));

        // Nhét vào lớp
        booking.setMatchedClassId(classId);
        int currentSession = booking.getTargetSessionIndex() != null ? booking.getTargetSessionIndex() : 1;

        if (currentSession == 1) {
            booking.setStatus(BookingStatus.MATCHED);
        } else {
            booking.setStatus(BookingStatus.CONFIRMED);
            ClassParticipation participation = new ClassParticipation();
            participation.setClassId(classId);
            Long profileId = studentProfileRepository.findByUserId(userId).get().getId();
            participation.setStudentId(profileId);
            participation.setLeadStatus(org.example.goalinproject.class_preparation.enums.LeadStatus.CONVERTED);
            classParticipationRepository.save(participation);
        }
        classBookingRepository.save(booking);

        return true;
    }

    private void logActivity(Long classId, Long adminId, String adminName, CoachingGroupActivityAction action, String details) {
        CoachingGroupActivityLog log = CoachingGroupActivityLog.builder()
                .classId(classId)
                .userId(adminId)
                .userName(adminName)
                .action(action)
                .details(details)
                .build();
        coachingGroupActivityLogRepository.save(log);
    }

    @Override
    public List<CoachingGroupActivityLog> getClassActivityLogs(Long classId) {
        log.info("Fetching activity logs for coaching class ID: {}", classId);
        List<CoachingGroupActivityLog> logs = coachingGroupActivityLogRepository.findByClassIdOrderByCreatedAtDesc(classId);

        // Lấy danh sách user IDs từ các log (bỏ qua những log do hệ thống tự sinh không có user_id)
        Set<Long> userIds = logs.stream()
                .map(CoachingGroupActivityLog::getUserId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        // Truy vấn 1 lần duy nhất lấy tất cả User liên quan
        Map<Long, User> userMap = userRepository.findAllById(userIds).stream()
                .collect(Collectors.toMap(User::getId, u -> u));

        // Đắp tên và email vào từng Log
        for (CoachingGroupActivityLog logItem : logs) {
            if (logItem.getUserId() != null && userMap.containsKey(logItem.getUserId())) {
                User u = userMap.get(logItem.getUserId());
                // Format tên hiển thị: "Tên (Email)"
                logItem.setUserName(u.getFullName() + " (" + u.getEmail() + ")");
            } else {
                logItem.setUserName("Hệ thống tự động");
            }
        }

        return logs;
    }



    // =======================================================================
    // TÌM KIẾM NHÂN VIÊN VẬN HÀNH
    // =======================================================================
    @Override
    public List<OperatorResponse> searchCoachingOperators(String keyword, int page, int limit) {
        log.info("Searching coaching operators with keyword: '{}', page: {}, limit: {}", keyword, page, limit);

        Pageable pageable = PageRequest.of(page - 1, limit);
        Page<User> pageResult = userRepository.searchOperators(keyword, pageable);

        return pageResult.getContent().stream().map(u ->
                OperatorResponse.builder()
                        .id(u.getId())
                        .fullName(u.getFullName())
                        .email(u.getEmail())
                        .build()
        ).collect(Collectors.toList());
    }

    // =======================================================================
    // API THỐNG KÊ DASHBOARD COACHING
    // =======================================================================
    @Override
    public ClassStatisticsResponse getClassStatistics() {
        log.info("Admin is fetching Coaching Class Statistics...");

        // 1. Lấy ID của phân hệ GROUP_COACHING
        ClassType groupCoachingType = classTypeRepository.findByCode(EClassType.GROUP_COACHING)
                .orElseThrow(() -> new RuntimeException("Lỗi cấu hình hệ thống ClassType"));

        Long targetTypeId = groupCoachingType.getId();

        // 2. Query trực tiếp lấy 3 con số (Đếm siêu nhanh)
        long inProgressCount = classRepository.countByStatusAndClassTypeId(ClassStatus.OPEN, targetTypeId);
        long draftCount = classRepository.countByStatusAndClassTypeId(ClassStatus.DRAFT, targetTypeId);
        long totalStudents = classParticipationRepository.countTotalStudentsInCoaching(targetTypeId);

        // 3. Trả về DTO
        return ClassStatisticsResponse.builder()
                .inProgressCount(inProgressCount)
                .draftCount(draftCount)
                .totalEnrolledStudents(totalStudents)
                .build();
    }


}