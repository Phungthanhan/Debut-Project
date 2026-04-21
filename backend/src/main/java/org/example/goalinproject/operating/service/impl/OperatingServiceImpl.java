package org.example.goalinproject.operating.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.class_service_management.enums.EOperatorStatus;
import org.example.goalinproject.common.gg_meet.GoogleMeetService;
import org.example.goalinproject.common.notification.email.EmailService;
import org.example.goalinproject.enrollment.enums.CheckInMethod;
import org.example.goalinproject.enrollment.enums.ClassStatus;
import org.example.goalinproject.enrollment.enums.ParticipationStatus;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.operating.dto.ConflictWarning;
import org.example.goalinproject.operating.dto.RecapAttachmentDto;
import org.example.goalinproject.operating.dto.request.AttendanceUpdateRequest;
import org.example.goalinproject.operating.dto.request.CreateIncidentRequest;
import org.example.goalinproject.operating.dto.request.PublishRecapRequest;
import org.example.goalinproject.operating.dto.request.SaveRecapRequest;
import org.example.goalinproject.operating.dto.response.*;
import org.example.goalinproject.operating.enums.IncidentSeverity;
import org.example.goalinproject.operating.enums.IncidentType;
import org.example.goalinproject.operating.service.OperatingService;
import org.example.goalinproject.repository.*;
import org.example.goalinproject.user.enums.UserStatus;
import org.example.goalinproject.user.service.UserService;
import org.springframework.security.access.AccessDeniedException; // Thêm exception này
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class OperatingServiceImpl implements OperatingService {

    private final ClassScheduleRepository classScheduleRepository;
    private final CoachingSlotRepository coachingSlotRepository;
    private final ClassRepository classRepository;
    private final CoachingSessionRepository coachingSessionRepository;
    private final UserService userService;
    private final ClassParticipationRepository classParticipationRepository;
    private final InstructorProfileRepository instructorProfileRepository;
    private final StudentScheduleAttendanceRepository studentScheduleAttendanceRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final ClassScheduleIncidentRepository classScheduleIncidentRepository;
    private final EmailService emailService;
    private final CoachingScheduleIncidentRepository coachingIncidentRepository;
    private final GoogleMeetService googleMeetService;
    private final ClassTypeRepository classTypeRepository;

    // --- HELPER: CHỐT CHẶN BẢO MẬT (PERMISSION CHECK) ---
    private void checkPermission(Long assignedOperatorId, Long currentUserId, String actionName) {
        // 1. Nếu là người được phân công -> OK
        if (assignedOperatorId != null && assignedOperatorId.equals(currentUserId)) {
            return;
        }

        // 2. Nếu là Manager -> OK (Cần bổ sung logic check Role trong UserService)
        // Ví dụ: if (userService.hasRole(currentUserId, "ROLE_OPERATOR_MANAGER")) return;
        // Hiện tại tạm thời comment để tránh lỗi biên dịch nếu bạn chưa có hàm hasRole
        /* if (userService.hasRole(currentUserId, "ROLE_OPERATOR_MANAGER")) {
             return;
        }
        */

        // 3. Nếu không phải cả 2 -> CHẶN
        log.warn("User ID {} cố gắng thực hiện hành động '{}' trên lớp của Operator ID {}",
                currentUserId, actionName, assignedOperatorId);
        throw new AccessDeniedException("Bạn không có quyền thực hiện thao tác này (Không phải người phụ trách).");
    }

    @Override
    public List<MyScheduleResponse> getMySchedules(Long operatorId, LocalDate fromDate, LocalDate toDate, String status, String keyword) {

        LocalDateTime startDateTime;
        LocalDateTime endDateTime;

        // 1. XỬ LÝ KHOẢNG THỜI GIAN (TIME RANGE)
        if (fromDate != null) {
            // Nếu có fromDate
            startDateTime = fromDate.atStartOfDay();
            if (toDate != null) {
                // Có cả toDate -> Lấy đến cuối ngày toDate
                endDateTime = toDate.atTime(LocalTime.MAX);
            } else {
                // Chỉ có fromDate -> Lấy trong ngày đó
                endDateTime = fromDate.atTime(LocalTime.MAX);
            }
        } else {
            // Không truyền ngày nào -> Logic mặc định
            if ("PENDING".equalsIgnoreCase(status)) {
                startDateTime = LocalDateTime.now();
                endDateTime = LocalDateTime.now().plusMonths(3); // Xem trước 3 tháng
            } else {
                // ACCEPTED/REJECTED -> Xem hôm nay
                LocalDate today = LocalDate.now();
                startDateTime = today.atStartOfDay();
                endDateTime = today.atTime(LocalTime.MAX);
            }
        }

        // Chuẩn hóa keyword để tìm kiếm (chữ thường)
        String searchKey = (keyword != null && !keyword.trim().isEmpty()) ? keyword.trim().toLowerCase() : null;

        List<MyScheduleResponse> result = new ArrayList<>();

        // =========================================================
        // PHẦN 1: CLASS SCHEDULE & GROUP COACHING
        // =========================================================
        List<ClassSchedule> classSchedules = classScheduleRepository.findByOperatorIdAndOperatorStatusAndStartTimeBetween(
                operatorId, status, startDateTime, endDateTime
        );

        // Tải trước Map các loại lớp để tránh N+1 Query
        Map<Long, String> classTypeMap = classTypeRepository.findAll().stream()
                .collect(Collectors.toMap(ClassType::getId, ct -> ct.getCode().name()));

        for (ClassSchedule s : classSchedules) {
            try {
                String className = "Unknown Class";
                String teacherName = "Unknown Teacher";
                String scheduleType = "CLASS"; // Mặc định

                if (s.getClassId() != null) {
                    var clazzOpt = classRepository.findById(s.getClassId());
                    if (clazzOpt.isPresent()) {
                        var clazz = clazzOpt.get();

                        // 🔥 KIỂM TRA HỦY: Bỏ qua hoàn toàn nếu Lớp Học đã bị hủy
                        if (String.valueOf(clazz.getStatus()).contains("CANCEL")) {
                            continue;
                        }

                        className = clazz.getTitle();

                        // PHÂN LOẠI LỚP: Nếu là GROUP_COACHING thì đổi type
                        if (clazz.getClassTypeId() != null && classTypeMap.containsKey(clazz.getClassTypeId())) {
                            if ("GROUP_COACHING".equals(classTypeMap.get(clazz.getClassTypeId()))) {
                                scheduleType = "GROUP_COACHING";
                            }
                        }

                        if (clazz.getInstructorId() != null) {
                            var profileOpt = instructorProfileRepository.findById(clazz.getInstructorId());
                            if (profileOpt.isPresent()) {
                                teacherName = profileOpt.get().getFullName();
                            } else {
                                var user = userService.findById(clazz.getInstructorId());
                                if (user != null) teacherName = user.getEmail();
                            }
                        }
                    }
                }

                // --- LOGIC LỌC TỪ KHÓA ---
                if (searchKey != null) {
                    boolean matchClass = className.toLowerCase().contains(searchKey);
                    boolean matchTeacher = teacherName.toLowerCase().contains(searchKey);
                    if (!matchClass && !matchTeacher) {
                        continue;
                    }
                }

                String calculatedStatus;
                LocalDateTime now = LocalDateTime.now();

                if (Boolean.TRUE.equals(s.getIsCompleted())) {
                    calculatedStatus = "COMPLETED";
                } else if (now.isBefore(s.getStartTime())) {
                    calculatedStatus = "UPCOMING";
                } else if (now.isAfter(s.getStartTime()) && now.isBefore(s.getEndTime())) {
                    calculatedStatus = "LIVE";
                } else {
                    calculatedStatus = "COMPLETED";
                }

                result.add(MyScheduleResponse.builder()
                        .id(s.getId())
                        .type(scheduleType)
                        .className(className)
                        .startTime(s.getStartTime())
                        .endTime(s.getEndTime())
                        .teacherName(teacherName)
                        .operatorStatus(s.getOperatorStatus() != null ? EOperatorStatus.valueOf(s.getOperatorStatus()) : null)
                        .updatedAt(s.getUpdatedAt())
                        .scheduleStatus(calculatedStatus)
                        .recordingUrl(s.getRecordingUrl())
                        .meetingLink(s.getMeetingUrl())
                        .build());
            } catch (Exception e) {
                log.error("Error processing ClassSchedule ID {}: {}", s.getId(), e.getMessage());
            }
        }

        // =========================================================
        // PHẦN 2: COACHING (LOGIC PHÂN NHÁNH)
        // =========================================================

        if ("PENDING".equalsIgnoreCase(status)) {
            // === CASE A: PENDING -> Lấy COACHING SESSION (Gói to) ===
            List<CoachingSession> sessions = coachingSessionRepository.findByOperatorIdAndOperatorStatus(operatorId, EOperatorStatus.PENDING);

            for (CoachingSession session : sessions) {
                try {
                    // 🔥 KIỂM TRA HỦY: Bỏ qua hoàn toàn nếu Khóa Coaching đã bị hủy
                    if (String.valueOf(session.getStatus()).contains("CANCEL")) {
                        continue;
                    }

                    String teacherName = "Unknown";
                    // Lấy thông tin GV từ Session
                    if (session.getInstructorId() != null) {
                        var profileOpt = instructorProfileRepository.findByUserId(session.getInstructorId());
                        if (profileOpt.isPresent()) {
                            teacherName = profileOpt.get().getFullName();
                        } else {
                            var user = userService.findById(session.getInstructorId());
                            if (user != null) teacherName = user.getEmail();
                        }
                    }

                    String displayTitle = "Coaching Session: " + session.getTitle();

                    // Lọc Keyword
                    if (searchKey != null) {
                        boolean matchTopic = displayTitle.toLowerCase().contains(searchKey);
                        boolean matchTeacher = teacherName.toLowerCase().contains(searchKey);
                        if (!matchTopic && !matchTeacher) continue;
                    }

                    List<CoachingSlot> slots = coachingSlotRepository.findBySessionId(session.getId());
                    LocalDateTime sessionStart = LocalDateTime.now();
                    LocalDateTime sessionEnd = LocalDateTime.now();

                    if (!slots.isEmpty()) {
                        sessionStart = slots.stream().map(CoachingSlot::getStartTime).min(LocalDateTime::compareTo).orElse(LocalDateTime.now());
                        sessionEnd = slots.stream().map(CoachingSlot::getEndTime).max(LocalDateTime::compareTo).orElse(LocalDateTime.now());
                    }

                    result.add(MyScheduleResponse.builder()
                            .id(session.getId())
                            .type("COACHING_SESSION")
                            .className(displayTitle + " (" + slots.size() + " buổi)")
                            .startTime(sessionStart)
                            .endTime(sessionEnd)
                            .teacherName(teacherName)
                            .operatorStatus(session.getOperatorStatus())
                            .scheduleStatus("PENDING")
                            .recordingUrl(null)
                            .meetingLink(null)
                            .build());
                } catch (Exception e) {
                    log.error("Error processing CoachingSession ID {}: {}", session.getId(), e.getMessage());
                }
            }

        } else {
            // === CASE B: ACCEPTED/REJECTED -> Lấy COACHING SLOT (Buổi lẻ) ===
            List<CoachingSlot> coachingSlots = coachingSlotRepository.findByOperatorIdAndOperatorStatusAndStartTimeBetween(
                    operatorId, status, startDateTime, endDateTime
            );

            for (CoachingSlot s : coachingSlots) {
                try {
                    // 🔥 KIỂM TRA HỦY: Bỏ qua nếu chính buổi học lẻ (Slot) này bị hủy
                    if (String.valueOf(s.getStatus()).contains("CANCEL")) {
                        continue;
                    }

                    String teacherName = "Unknown";
                    String topic = (s.getTopic() != null ? s.getTopic() : "N/A");

                    if (s.getSessionId() != null) {
                        var sessionOpt = coachingSessionRepository.findById(s.getSessionId());
                        if (sessionOpt.isPresent()) {
                            var session = sessionOpt.get();

                            // 🔥 KIỂM TRA HỦY: Bỏ qua nếu cả Khóa (Session) chứa buổi học này đã bị hủy
                            if (String.valueOf(session.getStatus()).contains("CANCEL")) {
                                continue;
                            }

                            if (s.getTopic() == null) topic = session.getTitle();

                            if (session.getInstructorId() != null) {
                                var profileOpt = instructorProfileRepository.findByUserId(session.getInstructorId());
                                if (profileOpt.isPresent()) {
                                    teacherName = profileOpt.get().getFullName();
                                } else {
                                    var user = userService.findById(session.getInstructorId());
                                    if (user != null) teacherName = user.getEmail();
                                }
                            }
                        }
                    }

                    String displayTitle = "Coaching 1:1 - " + topic;

                    // Lọc Keyword
                    if (searchKey != null) {
                        boolean matchTopic = displayTitle.toLowerCase().contains(searchKey);
                        boolean matchTeacher = teacherName.toLowerCase().contains(searchKey);
                        if (!matchTopic && !matchTeacher) {
                            continue;
                        }
                    }

                    result.add(MyScheduleResponse.builder()
                            .id(s.getId())
                            .type("COACHING")
                            .className(displayTitle)
                            .startTime(s.getStartTime())
                            .endTime(s.getEndTime())
                            .teacherName(teacherName)
                            .operatorStatus(s.getOperatorStatus() != null ? EOperatorStatus.valueOf(s.getOperatorStatus()) : null)
                            .updatedAt(s.getUpdatedAt())
                            .scheduleStatus(s.getStatus())
                            .recordingUrl(s.getRecordingUrl())
                            .meetingLink(s.getMeetingLink())
                            .build());
                } catch (Exception e) {
                    log.error("Error processing CoachingSlot ID {}: {}", s.getId(), e.getMessage());
                }
            }
        }

        // Sắp xếp theo thời gian tăng dần
        result.sort(Comparator.comparing(MyScheduleResponse::getStartTime));
        return result;
    }

    @Override
    @Transactional
    public void updateOperatorStatus(Long id, String type, String status, Long currentUserId) {
        String normalizedStatus = status.toUpperCase();
        if (!normalizedStatus.equals("ACCEPTED") && !normalizedStatus.equals("REJECTED")) {
            throw new IllegalArgumentException("Status phải là ACCEPTED hoặc REJECTED");
        }

        if ("CLASS".equalsIgnoreCase(type) || "GROUP_COACHING".equalsIgnoreCase(type)) {
            ClassSchedule schedule = classScheduleRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy lịch học với ID: " + id));

            ClassEntity classEntity = classRepository.findById(schedule.getClassId()).get();
            checkPermission(schedule.getOperatorId(), currentUserId, "HANDSHAKE_CLASS");

            schedule.setOperatorStatus(normalizedStatus);
            EOperatorStatus operatorStatus = EOperatorStatus.valueOf(normalizedStatus);
            classEntity.setOperatorStatus(operatorStatus);

            classRepository.save(classEntity);
            classScheduleRepository.save(schedule);

            // 🔥 LOGIC MỚI: ADD TRỢ GIẢNG VÀO CALENDAR ĐỂ VÀO THẲNG PHÒNG
            if (normalizedStatus.equals("ACCEPTED") && schedule.getGoogleEventId() != null) {
                try {
                    String operatorEmail = userService.findById(currentUserId).getEmail();
                    googleMeetService.addAttendeeToEvent(null, schedule.getGoogleEventId(), operatorEmail);
                    log.info("Đã add Trợ giảng {} vào Calendar của ClassSchedule ID {}", operatorEmail, id);
                } catch (Exception e) {
                    log.error("Lỗi khi add Trợ giảng vào Calendar (Class): {}", e.getMessage());
                }
            }

        } else if ("COACHING".equalsIgnoreCase(type)) {
            CoachingSlot slot = coachingSlotRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy slot coaching với ID: " + id));

            checkPermission(slot.getOperatorId(), currentUserId, "HANDSHAKE_COACHING");

            slot.setOperatorStatus(normalizedStatus);
            coachingSlotRepository.save(slot);

            // 🔥 LOGIC MỚI: ADD TRỢ GIẢNG VÀO CALENDAR
            if (normalizedStatus.equals("ACCEPTED") && slot.getGoogleEventId() != null) {
                try {
                    String operatorEmail = userService.findById(currentUserId).getEmail();
                    googleMeetService.addAttendeeToEvent(null, slot.getGoogleEventId(), operatorEmail);
                    log.info("Đã add Trợ giảng {} vào Calendar của CoachingSlot ID {}", operatorEmail, id);
                } catch (Exception e) {
                    log.error("Lỗi khi add Trợ giảng vào Calendar (Coaching): {}", e.getMessage());
                }
            }
        } else {
            throw new IllegalArgumentException("Type phải là CLASS hoặc COACHING");
        }
    }

    // ... (Giữ nguyên getScheduleDetail, getAttendanceParticipants vì là method GET, có thể cho phép xem rộng hơn hoặc check ở Controller) ...
    // Nếu muốn bảo mật cả xem chi tiết, bạn có thể inject checkPermission vào đầu 2 hàm này.

    @Override
    public ScheduleDetailResponse getScheduleDetail(Long id, String type) {
        if ("CLASS".equalsIgnoreCase(type) || "GROUP_COACHING".equalsIgnoreCase(type)) {
            return getClassScheduleDetail(id);
        } else if ("COACHING".equalsIgnoreCase(type)) {
            return getCoachingSlotDetail(id);
        } else {
            throw new IllegalArgumentException("Type không hợp lệ (CLASS hoặc COACHING)");
        }
    }

    // ... (Giữ nguyên các hàm helper private getClassScheduleDetail, getCoachingSlotDetail) ...
    private ScheduleDetailResponse getClassScheduleDetail(Long scheduleId) {
        ClassSchedule schedule = classScheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy lịch học ID: " + scheduleId));

        // Lấy thông tin Class (No-Relation: Dùng ID tìm)
        ClassEntity clazz = classRepository.findById(schedule.getClassId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy thông tin lớp học"));

        // Lấy thông tin Giảng viên (Từ InstructorProfile)
        String teacherName = "Chưa cập nhật";
        String teacherPhone = "";
        String teacherAvatar = "";

        // ✅ LOGIC MỚI: Dùng InstructorProfileRepository
        if (clazz.getInstructorId() != null) {
            var profileOpt = instructorProfileRepository.findById(clazz.getInstructorId()); // Sửa ở đây
            if (profileOpt.isPresent()) {
                var profile = profileOpt.get();
                teacherName = profile.getFullName();
                teacherPhone = profile.getPhone();
                teacherAvatar = profile.getAvatar();
            }
        }

        List<ParticipationStatus> activeStatuses = Arrays.asList(
                ParticipationStatus.REGISTERED,
                ParticipationStatus.STUDYING,
                ParticipationStatus.COMPLETED
        );

        // Đếm số học viên ĐANG HỌC (STUDYING)
        int studentCount = (int) classParticipationRepository.countByClassIdAndStatusIn(
                clazz.getId(),
                activeStatuses
        );

        return ScheduleDetailResponse.builder()
                .id(schedule.getId())
                .type("CLASS")
                .className(clazz.getTitle())
                .meetingLink(schedule.getMeetingUrl())
                .documents(Collections.emptyList()) // TODO: Parse JSON Attachments nếu cần
                .startTime(schedule.getStartTime()) // [MỚI]
                .recordingUrl(schedule.getRecordingUrl())
                .isCustomMeetingLink(schedule.getIsCustomMeetingLink())
                .endTime(schedule.getEndTime())
                .teacher(ScheduleDetailResponse.TeacherInfo.builder()
                        .name(teacherName)
                        .phone(teacherPhone)
                        .avatar(teacherAvatar)
                        .build())
                .totalStudents(studentCount)
                .build();
    }

    // --- Helper: Lấy chi tiết Coaching ---
    private ScheduleDetailResponse getCoachingSlotDetail(Long slotId) {
        CoachingSlot slot = coachingSlotRepository.findById(slotId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy slot coaching ID: " + slotId));

        CoachingSession session = coachingSessionRepository.findById(slot.getSessionId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy session gốc"));

        // Lấy thông tin Giảng viên (Từ User ID -> InstructorProfile)
        String teacherName = "Chưa cập nhật";
        String teacherPhone = "";
        String teacherAvatar = "";

        // ✅ LOGIC MỚI: Dùng InstructorProfileRepository
        if (session.getInstructorId() != null) {
            var profileOpt = instructorProfileRepository.findByUserId(session.getInstructorId());
            if (profileOpt.isPresent()) {
                var profile = profileOpt.get();
                teacherName = profile.getFullName();
                teacherPhone = profile.getPhone();
                teacherAvatar = profile.getAvatar();
            }
        }

        // Coaching 1:1 thì sĩ số luôn là 1
        int studentCount = 1;

        return ScheduleDetailResponse.builder()
                .id(slot.getId())
                .type("COACHING")
                .className("Coaching 1:1 - " + (slot.getTopic() != null ? slot.getTopic() : session.getTitle()))
                .meetingLink(slot.getMeetingLink())
                .documents(Collections.emptyList())
                .startTime(slot.getStartTime()) // [MỚI]
                .endTime(slot.getEndTime())
                .recordingUrl(slot.getRecordingUrl())
                .isCustomMeetingLink(slot.getIsCustomMeetingLink())
                .teacher(ScheduleDetailResponse.TeacherInfo.builder()
                        .name(teacherName)
                        .phone(teacherPhone)
                        .avatar(teacherAvatar)
                        .build())
                .totalStudents(studentCount)
                .build();
    }

    @Override
    public List<AttendanceParticipantResponse> getAttendanceParticipants(Long scheduleId, String type) {
        List<AttendanceParticipantResponse> result = new ArrayList<>();

        if ("CLASS".equalsIgnoreCase(type) || "GROUP_COACHING".equalsIgnoreCase(type)) {
            // --- A. LỚP HỌC ---
            ClassSchedule schedule = classScheduleRepository.findById(scheduleId)
                    .orElseThrow(() -> new RuntimeException("Lịch học không tồn tại"));

            // Lấy danh sách đã điểm danh
            List<StudentScheduleAttendance> attendanceList = studentScheduleAttendanceRepository.findByScheduleId(scheduleId);
            Map<Long, StudentScheduleAttendance> attendanceMap = attendanceList.stream()
                    .collect(Collectors.toMap(StudentScheduleAttendance::getStudentId, Function.identity()));

            // 2. Lấy danh sách học viên CẦN điểm danh
            // LOGIC MỚI: Lấy cả 'registered' và 'studying'
            // Bạn cần đảm bảo Repository có hàm findByClassIdAndStatusIn
            List<ParticipationStatus> activeStatuses = Arrays.asList(
                    ParticipationStatus.REGISTERED,
                    ParticipationStatus.STUDYING,
                    ParticipationStatus.COMPLETED
            );

            List<ClassParticipation> participations = classParticipationRepository.findByClassIdAndStatusIn(
                    schedule.getClassId(),
                    activeStatuses
            );

            for (ClassParticipation p : participations) {
                Long studentId = p.getStudentId();
                String name = "Unknown Student";
                String avatar = "";
                String phone = ""; // [MỚI]
                String email = ""; // [MỚI]

                // ✅ LOGIC MỚI: Lấy tên từ StudentProfile
                var studentProfileOpt = studentProfileRepository.findById(studentId);
                if (studentProfileOpt.isPresent()) {
                    var profile = studentProfileOpt.get();
                    name = profile.getFullName();
                    avatar = profile.getAvatar();
                    phone = profile.getPhone();
                    if (profile.getUser() != null) {
                        email = profile.getUser().getEmail(); // Lấy Email từ User
                    }
                } else {
                    // Fallback Email
                    var user = userService.findById(studentId);
                    if (user != null) name = user.getEmail();
                }

                StudentScheduleAttendance record = attendanceMap.get(studentId);
                boolean isCheckedIn = (record != null && Boolean.TRUE.equals(record.getIsCheckedIn()));
                // 🔥 THÊM DÒNG NÀY: Kiểm tra xem đã từng có checkInTime chưa
                boolean hasCheckInHistory = (record != null && record.getCheckInTime() != null);
                String note = (record != null) ? record.getNote() : "";

                result.add(AttendanceParticipantResponse.builder()
                        .studentId(studentId)
                        .studentName(name)
                        .avatar(avatar)
                        .phone(phone)
                        .email(email)
                        .isCheckedIn(isCheckedIn)
                        .hasCheckInHistory(hasCheckInHistory) // 🔥 TRUYỀN XUỐNG FRONTEND
                        .note(note)
                        .build());
            }

        } else if ("COACHING".equalsIgnoreCase(type)) {
            // --- B. COACHING ---
            CoachingSlot slot = coachingSlotRepository.findById(scheduleId)
                    .orElseThrow(() -> new RuntimeException("Slot không tồn tại"));
            CoachingSession session = coachingSessionRepository.findById(slot.getSessionId())
                    .orElseThrow(() -> new RuntimeException("Session không tồn tại"));

            Long studentId = session.getStudentId();
            String name = "Unknown Student";
            String avatar = "";
            String phone = ""; // [MỚI]
            String email = ""; // [MỚI]

            // ✅ LOGIC MỚI: Lấy tên từ StudentProfile
            var studentProfileOpt = studentProfileRepository.findByUserId(studentId);
            if (studentProfileOpt.isPresent()) {
                var profile = studentProfileOpt.get();
                name = profile.getFullName();
                avatar = profile.getAvatar();
                phone = profile.getPhone();
                if (profile.getUser() != null) {
                    email = profile.getUser().getEmail(); // Lấy Email từ User
                }
            } else {
                var user = userService.findById(studentId);
                if (user != null) name = user.getEmail();
            }

            // Với Coaching, coi COMPLETED là đã điểm danh
            boolean isCheckedIn = "COMPLETED".equalsIgnoreCase(slot.getStatus());

            result.add(AttendanceParticipantResponse.builder()
                    .studentId(studentId)
                    .studentName(name)
                    .avatar(avatar)
                    .phone(phone)
                    .email(email)
                    .isCheckedIn(isCheckedIn)
                    .hasCheckInHistory(isCheckedIn) // 🔥 BỔ SUNG DÒNG NÀY ĐỂ TRÁNH LỖI NULL
                    .note(isCheckedIn ? "Đã hoàn thành" : "")
                    .build());
        }

        return result;
    }


    // =========================================================================
    // 5. ĐIỂM DANH HÀNG LOẠT (CÓ CHỐT CHẶN)
    // =========================================================================
    @Override
    @Transactional
    public void submitBulkAttendance(Long scheduleId, String type, List<AttendanceUpdateRequest> requests, Long currentUserId) {

        LocalDateTime startTime;
        LocalDateTime endTime;

        // --- BƯỚC 1: LẤY THÔNG TIN & CHECK QUYỀN ---
        if ("CLASS".equalsIgnoreCase(type) || "GROUP_COACHING".equalsIgnoreCase(type)) {
            ClassSchedule schedule = classScheduleRepository.findById(scheduleId)
                    .orElseThrow(() -> new RuntimeException("Lịch học không tồn tại ID: " + scheduleId));

            // Check Permission
            checkPermission(schedule.getOperatorId(), currentUserId, "ATTENDANCE_CLASS");

            startTime = schedule.getStartTime();
            endTime = schedule.getEndTime();

        } else if ("COACHING".equalsIgnoreCase(type)) {
            CoachingSlot slot = coachingSlotRepository.findById(scheduleId)
                    .orElseThrow(() -> new RuntimeException("Slot không tồn tại"));

            // Check Permission
            checkPermission(slot.getOperatorId(), currentUserId, "ATTENDANCE_COACHING");

            startTime = slot.getStartTime();
            endTime = slot.getEndTime();

        } else {
            throw new IllegalArgumentException("Type phải là CLASS hoặc COACHING");
        }

        // --- BƯỚC 2: VALIDATE TIME WINDOW (CỬA SỔ THỜI GIAN) ---
        LocalDateTime now = LocalDateTime.now();

        // Rule 1: Không được điểm danh quá sớm (Trước 30 phút so với giờ bắt đầu)
        if (now.isBefore(startTime.minusMinutes(30))) {
            throw new RuntimeException("Chưa đến giờ điểm danh! Chỉ được phép thực hiện trước giờ học 30 phút.");
        }

        // Rule 2: Không được sửa điểm danh quá muộn (Sau 24 giờ kể từ khi kết thúc)
        if (now.isAfter(endTime.plusHours(24))) {
            throw new RuntimeException("Đã quá hạn chỉnh sửa điểm danh (24h). Vui lòng liên hệ Admin để hỗ trợ.");
        }

        // --- BƯỚC 3: XỬ LÝ LƯU DỮ LIỆU ---

        if ("CLASS".equalsIgnoreCase(type) || "GROUP_COACHING".equalsIgnoreCase(type)) {
            // Lấy danh sách record cũ để update
            List<StudentScheduleAttendance> existingRecords = studentScheduleAttendanceRepository.findByScheduleId(scheduleId);
            Map<Long, StudentScheduleAttendance> existingMap = existingRecords.stream()
                    .collect(Collectors.toMap(StudentScheduleAttendance::getStudentId, Function.identity()));

            List<StudentScheduleAttendance> toSaveList = new ArrayList<>();

            // Tìm đến hàm submitBulkAttendance và sửa đoạn vòng lặp duyệt requests:
            for (AttendanceUpdateRequest req : requests) {
                StudentScheduleAttendance record = existingMap.get(req.getStudentId());
                if (record == null) {
                    record = StudentScheduleAttendance.builder()
                            .scheduleId(scheduleId)
                            .studentId(req.getStudentId())
                            .checkInMethod(CheckInMethod.MANUAL)
                            .createdAt(LocalDateTime.now())
                            .build();
                }

                boolean newStatus = Boolean.TRUE.equals(req.getIsCheckedIn());

                // 🔥 LOGIC 15 PHÚT: Nếu đang muốn tick CÓ MẶT và trước đó CHƯA TỪNG có mặt
                if (newStatus && record.getCheckInTime() == null) {
                    if (now.isAfter(startTime.plusMinutes(15))) {
                        throw new RuntimeException("Không thể điểm danh! Đã quá 15 phút kể từ khi lớp học bắt đầu.");
                    }
                    // Lưu lại thời điểm có mặt lần đầu tiên để làm bằng chứng
                    record.setCheckInTime(LocalDateTime.now());
                }

                // Chú ý: TUYỆT ĐỐI KHÔNG set null checkInTime khi huỷ tick (newStatus == false)
                // để hệ thống luôn nhớ học viên này đã từng đi học đúng giờ.

                record.setIsCheckedIn(newStatus);
                record.setNote(req.getNote());
                record.setUpdatedAt(LocalDateTime.now());
                record.setCheckInMethod(CheckInMethod.MANUAL);
                toSaveList.add(record);
            }
            studentScheduleAttendanceRepository.saveAll(toSaveList);

        } else { // COACHING
            CoachingSlot slot = coachingSlotRepository.findById(scheduleId).orElseThrow(); // Đã check ở trên rồi

            if (!requests.isEmpty()) {
                AttendanceUpdateRequest req = requests.get(0);
                if (Boolean.TRUE.equals(req.getIsCheckedIn())) {
                    slot.setStatus("COMPLETED");
                } else {
                    slot.setStatus("SCHEDULED"); // Hoặc trạng thái cũ nếu có logic phức tạp hơn
                }
                coachingSlotRepository.save(slot);
            }
        }
    }


    // =========================================================================
    // 6. CẬP NHẬT LINK MEET KHẨN CẤP (CÓ CHỐT CHẶN)
    // =========================================================================
    @Override
    @Transactional
    public void updateMeetingLink(Long id, String type, String newLink, Long currentUserId) {
        if (newLink == null || newLink.trim().isEmpty()) {
            throw new RuntimeException("Link không được để trống!");
        }

        if ("CLASS".equalsIgnoreCase(type) || "GROUP_COACHING".equalsIgnoreCase(type)) {
            ClassSchedule schedule = classScheduleRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Lịch học không tồn tại ID: " + id));

            // CHỐT CHẶN
            checkPermission(schedule.getOperatorId(), currentUserId, "UPDATE_LINK_CLASS");

            schedule.setMeetingUrl(newLink);
            schedule.setIsCustomMeetingLink(true);
            classScheduleRepository.save(schedule);

        } else if ("COACHING".equalsIgnoreCase(type)) {
            CoachingSlot slot = coachingSlotRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Slot coaching không tồn tại ID: " + id));

            // CHỐT CHẶN
            checkPermission(slot.getOperatorId(), currentUserId, "UPDATE_LINK_COACHING");

            slot.setMeetingLink(newLink);
            slot.setIsCustomMeetingLink(true);
            coachingSlotRepository.save(slot);

        } else {
            throw new IllegalArgumentException("Type phải là CLASS hoặc COACHING");
        }
    }

    // =========================================================================
    // 7. BÁO CÁO SỰ CỐ (CÓ CHỐT CHẶN)
    // =========================================================================
    @Override
    @Transactional
    public void reportIncident(Long scheduleId, String type, CreateIncidentRequest request, Long reporterId) {
        if ("CLASS".equalsIgnoreCase(type) || "GROUP_COACHING".equalsIgnoreCase(type)) {
            ClassSchedule schedule = classScheduleRepository.findById(scheduleId)
                    .orElseThrow(() -> new RuntimeException("Lịch học không tồn tại ID: " + scheduleId));

            // CHỐT CHẶN: Chỉ người trực lớp mới được báo sự cố cho lớp đó
            checkPermission(schedule.getOperatorId(), reporterId, "REPORT_INCIDENT_CLASS");

            ClassScheduleIncident incident = ClassScheduleIncident.builder()
                    .scheduleId(scheduleId)
                    .reporterId(reporterId)
                    .type(request.getType())
                    .severity(request.getSeverity())
                    .description(request.getDescription())
                    .build();

            classScheduleIncidentRepository.save(incident);

        } else if ("COACHING".equalsIgnoreCase(type)) {
            // Logic tương tự nếu có bảng sự cố cho Coaching...
            throw new RuntimeException("Chưa hỗ trợ báo cáo sự cố cho Coaching.");
        } else {
            throw new IllegalArgumentException("Type phải là CLASS");
        }
    }

    // =========================================================================
    // 8. CẬP NHẬT LINK RECORD (CÓ CHỐT CHẶN)
    // =========================================================================
    @Override
    @Transactional
    public void updateRecordingUrl(Long id, String type, String recordingUrl, Long currentUserId) {
        if (recordingUrl == null || recordingUrl.trim().isEmpty()) {
            throw new RuntimeException("Link record không được để trống!");
        }

        if ("CLASS".equalsIgnoreCase(type) || "GROUP_COACHING".equalsIgnoreCase(type)) {
            ClassSchedule schedule = classScheduleRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Lịch học không tồn tại ID: " + id));

            // CHỐT CHẶN
            checkPermission(schedule.getOperatorId(), currentUserId, "UPDATE_RECORD_CLASS");

            schedule.setRecordingUrl(recordingUrl);
            classScheduleRepository.save(schedule);

        } else if ("COACHING".equalsIgnoreCase(type)) {
            CoachingSlot slot = coachingSlotRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Slot coaching không tồn tại ID: " + id));

            // CHỐT CHẶN
            checkPermission(slot.getOperatorId(), currentUserId, "UPDATE_RECORD_COACHING");

            slot.setRecordingUrl(recordingUrl);
            coachingSlotRepository.save(slot);
        }
    }

    // ... (Giữ nguyên getRecapContent) ...
    @Override
    public RecapResponse getRecapContent(Long id, String type) {
        if ("CLASS".equalsIgnoreCase(type) || "GROUP_COACHING".equalsIgnoreCase(type)) {
            // --- XỬ LÝ CHO CLASS SCHEDULE ---
            ClassSchedule schedule = classScheduleRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Lịch học không tồn tại ID: " + id));

            // 1. Lấy Attachments (Entity đã tự map sang List<String>)
            List<RecapAttachmentDto> attachments = schedule.getRecapAttachments();
            if (attachments == null) {
                attachments = new ArrayList<>();
            }

            // 2. Xử lý Template mặc định (Nếu chưa có nội dung)
            String title = schedule.getRecapTitle();
            String content = schedule.getRecapContent();

            if (content == null || content.isEmpty()) {
                // Lấy tên lớp để điền vào template
                String className = "Lớp học";
                var clazz = classRepository.findById(schedule.getClassId()).orElse(null);
                if (clazz != null) className = clazz.getTitle();

                title = "Tổng kết buổi học: " + className;
                content = "<p>Chào phụ huynh/học viên,</p><p>Hôm nay lớp chúng ta đã học về nội dung...</p>";
            }

            return RecapResponse.builder()
                    .scheduleId(schedule.getId())
                    .title(title)
                    .contentHtml(content)
                    .attachments(attachments)
                    .lastUpdatedAt(schedule.getUpdatedAt()) // Đã có cột này trong DB
                    .status(schedule.getRecapStatus() != null ? schedule.getRecapStatus() : "DRAFT") // Đã có cột này
                    .build();

        } else if ("COACHING".equalsIgnoreCase(type)) {
            // --- XỬ LÝ CHO COACHING SLOT ---
            CoachingSlot slot = coachingSlotRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Slot coaching không tồn tại ID: " + id));

            // 1. Lấy Attachments (Entity đã tự map sang List<String>)
            List<RecapAttachmentDto> attachments = slot.getRecapAttachments();
            if (attachments == null) {
                attachments = new ArrayList<>();
            }

            // 2. Xử lý Template mặc định
            String title = slot.getRecapTitle();
            String content = slot.getRecapContent();

            if (content == null || content.isEmpty()) {
                String topic = slot.getTopic() != null ? slot.getTopic() : "Coaching 1:1";
                title = "Tổng kết phiên Coaching: " + topic;
                content = "<p>Chào bạn,</p><p>Trong phiên coaching hôm nay, chúng ta đã thảo luận về...</p>";
            }

            return RecapResponse.builder()
                    .scheduleId(slot.getId())
                    .title(title)
                    .contentHtml(content)
                    .attachments(attachments)
                    .lastUpdatedAt(slot.getUpdatedAt()) // Đã có cột này
                    .status(slot.getRecapStatus() != null ? slot.getRecapStatus() : "DRAFT") // Đã có cột này
                    .build();

        } else {
            throw new IllegalArgumentException("Type phải là CLASS hoặc COACHING");
        }
    }

    @Override
    @Transactional
    public void saveRecapDraft(Long id, String type, SaveRecapRequest request, Long currentUserId) {
        if ("CLASS".equalsIgnoreCase(type) || "GROUP_COACHING".equalsIgnoreCase(type)) {
            ClassSchedule schedule = classScheduleRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Lịch học không tồn tại ID: " + id));

            checkPermission(schedule.getOperatorId(), currentUserId, "SAVE_RECAP_CLASS");

            schedule.setRecapTitle(request.getTitle());
            schedule.setRecapContent(request.getContentHtml());

            // [FIX] Lưu nguyên list object RecapAttachmentDto vào jsonb
            schedule.setRecapAttachments(request.getAttachments());

            schedule.setRecapStatus("DRAFT");
            schedule.setUpdatedAt(LocalDateTime.now());
            classScheduleRepository.save(schedule);

        } else if ("COACHING".equalsIgnoreCase(type)) {
            CoachingSlot slot = coachingSlotRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Slot coaching không tồn tại ID: " + id));

            checkPermission(slot.getOperatorId(), currentUserId, "SAVE_RECAP_COACHING");

            slot.setRecapTitle(request.getTitle());
            slot.setRecapContent(request.getContentHtml());

            // [FIX] Lưu nguyên list object
            slot.setRecapAttachments(request.getAttachments());

            slot.setRecapStatus("DRAFT");
            slot.setUpdatedAt(LocalDateTime.now());
            coachingSlotRepository.save(slot);
        }
    }

    @Override
    @Transactional
    public PublishRecapResponse publishRecap(Long id, String type, PublishRecapRequest request, Long currentUserId) {
        LocalDateTime now = LocalDateTime.now();
        Set<String> recipientEmails = new HashSet<>();

        String emailSubject = "";
        String emailBody = "";

        // [FIX] Đổi List<String> thành List<RecapAttachmentDto> để khớp logic render
        List<RecapAttachmentDto> attachments = new ArrayList<>();

        // ==========================================
        // 1. XỬ LÝ CHO LỚP HỌC (CLASS)
        // ==========================================
        if ("CLASS".equalsIgnoreCase(type) || "GROUP_COACHING".equalsIgnoreCase(type)) {
            ClassSchedule schedule = classScheduleRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Lịch học không tồn tại ID: " + id));

            checkPermission(schedule.getOperatorId(), currentUserId, "PUBLISH_RECAP_CLASS");

            if (schedule.getRecapTitle() == null || schedule.getRecapContent() == null) {
                throw new RuntimeException("Vui lòng soạn thảo và lưu nội dung Recap trước khi gửi!");
            }

            emailSubject = schedule.getRecapTitle();
            emailBody = schedule.getRecapContent();

            // [LOGIC MỚI] Ưu tiên lấy từ Request nếu có (gửi nóng), nếu không thì lấy từ DB
            if (request.getAttachments() != null && !request.getAttachments().isEmpty()) {
                attachments.addAll(request.getAttachments());
            } else if (schedule.getRecapAttachments() != null) {
                attachments.addAll(schedule.getRecapAttachments());
            }

            // Lấy danh sách Email học viên
            List<ParticipationStatus> activeStatuses = Arrays.asList(ParticipationStatus.REGISTERED, ParticipationStatus.STUDYING, ParticipationStatus.COMPLETED);
            List<ClassParticipation> participations = classParticipationRepository.findByClassIdAndStatusIn(schedule.getClassId(), activeStatuses);

            // ... (Logic lấy email từ StudentProfiles giữ nguyên - đã chuẩn) ...
            List<Long> studentProfileIds = participations.stream().map(ClassParticipation::getStudentId).collect(Collectors.toList());
            if (!studentProfileIds.isEmpty()) {
                List<StudentProfiles> profiles = studentProfileRepository.findAllById(studentProfileIds);
                for (StudentProfiles profile : profiles) {
                    if (profile.getUser() != null && profile.getUser().getEmail() != null) {
                        recipientEmails.add(profile.getUser().getEmail());
                    }
                }
            }

            // Update trạng thái
            schedule.setRecapStatus("SENT");
            schedule.setRecapSentAt(now);
            // Có thể update lại attachments vào DB nếu gửi nóng
            if (request.getAttachments() != null && !request.getAttachments().isEmpty()) {
                schedule.setRecapAttachments(request.getAttachments());
            }
            classScheduleRepository.save(schedule);

            // ==========================================
            // 2. XỬ LÝ CHO COACHING (1-1)
            // ==========================================
        } else if ("COACHING".equalsIgnoreCase(type)) {
            CoachingSlot slot = coachingSlotRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Slot coaching không tồn tại ID: " + id));

            checkPermission(slot.getOperatorId(), currentUserId, "PUBLISH_RECAP_COACHING");

            if (slot.getRecapTitle() == null || slot.getRecapContent() == null) {
                throw new RuntimeException("Vui lòng soạn thảo và lưu nội dung trước khi gửi!");
            }

            emailSubject = slot.getRecapTitle();
            emailBody = slot.getRecapContent();

            // [LOGIC MỚI] Ưu tiên Request -> DB
            if (request.getAttachments() != null && !request.getAttachments().isEmpty()) {
                attachments.addAll(request.getAttachments());
            } else if (slot.getRecapAttachments() != null) {
                attachments.addAll(slot.getRecapAttachments());
            }

            // Lấy Email học viên
            CoachingSession session = coachingSessionRepository.findById(slot.getSessionId()).orElseThrow();
            StudentProfiles studentProfile = studentProfileRepository.findById(session.getStudentId()).orElse(null);
            if (studentProfile != null && studentProfile.getUser() != null && studentProfile.getUser().getEmail() != null) {
                recipientEmails.add(studentProfile.getUser().getEmail());
            }

            slot.setRecapStatus("SENT");
            slot.setRecapSentAt(now);
            // Update lại DB nếu có thay đổi
            if (request.getAttachments() != null && !request.getAttachments().isEmpty()) {
                slot.setRecapAttachments(request.getAttachments());
            }
            coachingSlotRepository.save(slot);

        } else {
            throw new IllegalArgumentException("Type phải là CLASS hoặc COACHING");
        }

        // ==========================================
        // 3. XỬ LÝ ATTACHMENT & GỬI EMAIL
        // ==========================================

        // 3.1. Render HTML
        if (attachments != null && !attachments.isEmpty()) {
            StringBuilder attachmentHtml = new StringBuilder();

            // CSS Inline
            attachmentHtml.append("<div style='margin-top: 20px; padding: 15px; background-color: #f8f9fa; border-left: 4px solid #409EFF; border-radius: 4px;'>");
            attachmentHtml.append("<h3 style='margin-top: 0; color: #303133;'>📂 Tài liệu đính kèm:</h3>");
            attachmentHtml.append("<ul style='padding-left: 20px;'>");

            for (RecapAttachmentDto item : attachments) {
                String name = (item.getName() != null && !item.getName().isEmpty()) ? item.getName() : "Tài liệu không tên";
                String url = item.getUrl();

                if (url != null && !url.isEmpty()) {
                    attachmentHtml.append(String.format(
                            "<li style='margin-bottom: 8px;'>" +
                                    "<a href='%s' target='_blank' style='text-decoration: none; color: #409EFF; font-weight: 500;'>" +
                                    "⬇️ %s" +
                                    "</a>" +
                                    "</li>",
                            url, name
                    ));
                }
            }
            attachmentHtml.append("</ul>");
            attachmentHtml.append("</div>");

            emailBody += attachmentHtml.toString();
        }

        // 3.2. Thêm CC Emails
        if (request.getCcEmails() != null) {
            for (String cc : request.getCcEmails()) {
                if (cc != null && !cc.trim().isEmpty()) {
                    recipientEmails.add(cc.trim());
                }
            }
        }

        // 3.3. Gửi Email
        int successCount = 0;
        for (String toEmail : recipientEmails) {
            try {
                emailService.sendEmail(toEmail, emailSubject, emailBody);
                successCount++;
                log.info("RECAP_SENT | To: {}", toEmail);
            } catch (Exception e) {
                log.error("RECAP_FAIL | To: {} | Err: {}", toEmail, e.getMessage());
            }
        }

        return PublishRecapResponse.builder()
                .message("Đã gửi email thành công tới " + successCount + " người nhận.")
                .sentAt(now)
                .build();
    }
    // Helper function để lấy tên file từ URL (làm đẹp email)
    private String getFileNameFromUrl(String url) {
        if (url == null || url.isEmpty()) return "Tài liệu";
        try {
            return url.substring(url.lastIndexOf('/') + 1);
        } catch (Exception e) {
            return "Tài liệu đính kèm";
        }
    }

    @Override
    @Transactional
    public AcceptSessionResponse acceptCoachingSession(Long sessionId, Long operatorId) {
        // 1. Lấy Session và Validate
        CoachingSession session = coachingSessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session không tồn tại"));

        if (!session.getOperatorId().equals(operatorId)) {
            throw new RuntimeException("Bạn không phải người phụ trách session này");
        }

        // 2. Lấy tất cả Slot của Session này (Các buổi cần trực)
        List<CoachingSlot> newSlots = coachingSlotRepository.findBySessionId(sessionId);

        // 3. Lấy lịch ĐÃ ACCEPT của Operator này trong tương lai để check trùng
        // (Lấy rộng ra từ ngày bắt đầu slot đầu tiên đến ngày kết thúc slot cuối cùng)
        LocalDateTime minStart = newSlots.stream().map(CoachingSlot::getStartTime).min(LocalDateTime::compareTo).orElse(LocalDateTime.now());
        LocalDateTime maxEnd = newSlots.stream().map(CoachingSlot::getEndTime).max(LocalDateTime::compareTo).orElse(LocalDateTime.now().plusMonths(3));

        LocalDate checkFrom = minStart.toLocalDate();
        LocalDate checkTo = maxEnd.toLocalDate();

        List<MyScheduleResponse> existingSchedules = this.getMySchedules(operatorId, checkFrom, checkTo, "ACCEPTED", null);        // Lưu ý: Hàm getMySchedules cần được tối ưu để query theo range minStart-maxEnd cho nhẹ

        List<ConflictWarning> warnings = new ArrayList<>();

        // 4. Thuật toán Check trùng lịch
        for (CoachingSlot newSlot : newSlots) {
            for (MyScheduleResponse existing : existingSchedules) {
                // Logic trùng: (StartA < EndB) && (EndA > StartB)
                boolean isOverlap = newSlot.getStartTime().isBefore(existing.getEndTime())
                        && newSlot.getEndTime().isAfter(existing.getStartTime());

                if (isOverlap) {
                    warnings.add(ConflictWarning.builder()
                            .startTime(newSlot.getStartTime())
                            .endTime(newSlot.getEndTime())
                            .conflictWith("Trùng với: " + existing.getClassName())
                            .build());
                }
            }
        }

        // 5. Cập nhật trạng thái (Dù trùng hay không vẫn Accept theo rule của bạn)
        // A. Cập nhật Session cha
        session.setOperatorStatus(EOperatorStatus.ACCEPTED);
        coachingSessionRepository.save(session);

        // B. Cập nhật đồng loạt các Slot con VÀ Add vào Calendar
        String operatorEmail = userService.findById(operatorId).getEmail(); // Lấy email Trợ giảng

        for (CoachingSlot slot : newSlots) {
            slot.setOperatorStatus("ACCEPTED");
            slot.setOperatorId(operatorId);

            // 🔥 LOGIC MỚI: ADD VÀO TỪNG LỊCH CALENDAR
            if (slot.getGoogleEventId() != null) {
                try {
                    // Dùng null cho adminId vì Bot của chúng ta tự động hết rồi
                    googleMeetService.addAttendeeToEvent(null, slot.getGoogleEventId(), operatorEmail);
                } catch (Exception e) {
                    log.error("Lỗi add Trợ giảng vào Slot ID {}: {}", slot.getId(), e.getMessage());
                }
            }
        }
        coachingSlotRepository.saveAll(newSlots);

        // 6. Trả về kết quả kèm cảnh báo (nếu có)
        return AcceptSessionResponse.builder()
                .success(true)
                .warnings(warnings) // Frontend sẽ dựa vào list này để hiển thị Toast hoặc Popup cảnh báo
                .build();
    }

    @Override
    public List<IncidentResponse> getIncidents(Long scheduleId, String type) {
        List<IncidentResponse> responses = new ArrayList<>();

        if ("CLASS".equalsIgnoreCase(type) || "GROUP_COACHING".equalsIgnoreCase(type)) {
            // Gọi Repo của Class
            // LƯU Ý: Hàm này không cần truyền tham số 'type' nữa
            List<ClassScheduleIncident> incidents = classScheduleIncidentRepository.findByScheduleIdOrderByCreatedAtDesc(scheduleId);

            // Map sang DTO
            return incidents.stream().map(this::mapToIncidentResponse).collect(Collectors.toList());

        } else if ("COACHING".equalsIgnoreCase(type)) {
            // Gọi Repo của Coaching (Giả sử bạn có bảng CoachingIncident riêng)
            List<CoachingScheduleIncident> incidents = coachingIncidentRepository.findBySlotIdOrderByCreatedAtDesc(scheduleId);

            // Map sang DTO
            // Map sang DTO
            return incidents.stream().map(this::mapToIncidentResponse).collect(Collectors.toList());
        }

        return responses;
    }

    // Helper function để map cho gọn code
    private IncidentResponse mapToIncidentResponse(ClassScheduleIncident entity) {
        if (entity == null) return null;

        return IncidentResponse.builder()
                .id(entity.getId())
                // [SỬA LẠI]: Không cần .name() nữa, truyền trực tiếp Enum
                // Nếu null thì trả về default hoặc null tuỳ logic của bạn
                .type(entity.getType() != null ? entity.getType() : IncidentType.OTHER)
                .severity(entity.getSeverity() != null ? entity.getSeverity() : IncidentSeverity.LOW)
                .description(entity.getDescription())
                .createdAt(entity.getCreatedAt())
                .build();
    }

    /**
     * Map từ Entity CoachingScheduleIncident sang DTO IncidentResponse
     */
    private IncidentResponse mapToIncidentResponse(CoachingScheduleIncident entity) {
        if (entity == null) return null;

        return IncidentResponse.builder()
                .id(entity.getId())
                // [SỬA LẠI]: Truyền trực tiếp Enum
                .type(entity.getType() != null ? entity.getType() : IncidentType.OTHER)
                .severity(entity.getSeverity() != null ? entity.getSeverity() : IncidentSeverity.LOW)
                .description(entity.getDescription())
                .createdAt(entity.getCreatedAt())
                .build();
    }

    @Override
    @Transactional
    public void rejectCoachingSession(Long sessionId, Long operatorId, String reason) {
        // 1. Lấy Session
        CoachingSession session = coachingSessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session không tồn tại"));

        // 2. Validate quyền
        if (!session.getOperatorId().equals(operatorId)) {
            throw new RuntimeException("Bạn không phải người phụ trách session này");
        }

        // 3. Cập nhật trạng thái Session cha
        session.setOperatorStatus(EOperatorStatus.REJECTED);
        // session.setRejectReason(reason); // Nếu entity có trường này thì set vào
        coachingSessionRepository.save(session);

        // 4. Cập nhật đồng loạt các Slot con thành REJECTED (hoặc CANCELLED tuỳ logic)
        List<CoachingSlot> slots = coachingSlotRepository.findBySessionId(sessionId);
        for (CoachingSlot slot : slots) {
            slot.setOperatorStatus("REJECTED");
            // slot.setStatus("CANCELLED"); // Tuỳ nghiệp vụ, có thể huỷ luôn slot
        }
        coachingSlotRepository.saveAll(slots);

        log.info("Operator {} rejected coaching session {}. Reason: {}", operatorId, sessionId, reason);
    }

    @Override
    @Transactional
    public String generateMeetingLink(Long id, String type, Long currentUserId) {
        try {
            String newLink = null;
            String title = "Lớp học Goalin";

            if ("CLASS".equalsIgnoreCase(type) || "GROUP_COACHING".equalsIgnoreCase(type)) {
                ClassSchedule schedule = classScheduleRepository.findById(id)
                        .orElseThrow(() -> new RuntimeException("Lịch học không tồn tại"));

                // 🛠️ Gọi đúng hàm createMeetingForAdmin bạn đã có sẵn
                var meetingInfo = googleMeetService.createMeetingForAdmin(null, "Lớp: " + schedule.getId());
                newLink = meetingInfo.getLink();

                schedule.setMeetingUrl(newLink);
                schedule.setGoogleEventId(meetingInfo.getGoogleEventId());
                schedule.setIsCustomMeetingLink(false); // Link hệ thống tạo để Bot vào được
                classScheduleRepository.save(schedule);

            } else if ("COACHING".equalsIgnoreCase(type)) {
                CoachingSlot slot = coachingSlotRepository.findById(id)
                        .orElseThrow(() -> new RuntimeException("Slot không tồn tại"));

                var meetingInfo = googleMeetService.createMeetingForAdmin(null, "Coaching: " + slot.getId());
                newLink = meetingInfo.getLink();

                slot.setMeetingLink(newLink);
                slot.setGoogleEventId(meetingInfo.getGoogleEventId());
                slot.setIsCustomMeetingLink(false);
                coachingSlotRepository.save(slot);
            }
            return newLink;
        } catch (Exception e) {
            log.error("Lỗi tạo link Meet: ", e);
            throw new RuntimeException("Không thể tạo link Meet tự động: " + e.getMessage());
        }
    }
}