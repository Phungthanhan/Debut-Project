package org.example.goalinproject.class_service_management.controller;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.class_service_management.dto.request.*;
import org.example.goalinproject.class_service_management.dto.response.ClassResponseDTO;
import org.example.goalinproject.class_service_management.dto.response.InstructorProfileDTO;
import org.example.goalinproject.class_service_management.enums.EOperatorStatus;
import org.example.goalinproject.class_service_management.service.*;
import org.example.goalinproject.class_service_management.service.impl.ClassLifecycleServiceImpl;
import org.example.goalinproject.common.annotation.CurrentUser;
import org.example.goalinproject.common.constant.ClassPermissions;
import org.example.goalinproject.common.gg_meet.GoogleMeetService;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.enrollment.enums.ClassStatus;
import org.example.goalinproject.enrollment.enums.EClassType;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.repository.*;
import org.example.goalinproject.terms.enums.TermType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/admin/classes")
@RequiredArgsConstructor
public class AdminClassController {

    // Services
    private final SubstituteService substituteService;
    private final SubstituteRequestRepository substituteRequestRepository;
    private final ClassLifecycleService classService;
    private final ScheduleService scheduleService;
    private final ClassRegistrationService registrationService;
    private final SmartBookingService smartBookingService;
    private final ClassTypeRepository classTypeRepository;
    private final CoachingSessionRepository coachingSessionRepository;
    private final FeedbackFormRepository feedbackFormRepository;
    private final ServiceEntityRepository serviceRepository;
    private final InstructorProfileRepository instructorProfileRepository;
    private final InstructorAvailabilityRepository availabilityRepository;
    private final ClassChangeLogRepository classChangeLogRepository;
    private final UserRepository userRepository;
    private final ClassScheduleRepository classScheduleRepository;
    private final ClassRepository classRepository; // 🔥 Cần thêm cái này để lookup ID
    private final GoogleMeetService googleMeetService;
    private final ClassDeadlineScheduler classDeadlineScheduler;
    // ==========================================
    // 1. QUẢN LÝ LỚP HỌC (CRUD CƠ BẢN)
    // ==========================================

    @GetMapping
    @PreAuthorize("hasAuthority('" + ClassPermissions.CLASS_VIEW + "')")
    public ApiResponse<Object> getClasses(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) ClassStatus status,
            @RequestParam(required = false, name = "class_type_id") Long classTypeId,
            @RequestParam(required = false) Long instructorId,
            @RequestParam(required = false) Long ownerId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,

            // 🌟 1. THÊM 2 THAM SỐ SĨ SỐ VÀO ĐÂY
            @RequestParam(required = false) Integer minStudent,
            @RequestParam(required = false) Integer maxStudent,

            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(defaultValue = "createdAt,desc", name = "sort") String sort
    ) {
        // 🌟 2. TRUYỀN BIẾN XUỐNG SERVICE
        Page<ClassEntity> entityPage = classService.getClasses(
                keyword, classTypeId, status, instructorId, ownerId,
                startDate, endDate, minStudent, maxStudent, page, limit, sort
        );

        List<ClassEntity> entities = entityPage.getContent();

        // 2. Gom ID: Instructor + Owner (Batch Fetching)
        Set<Long> instructorIds = entities.stream()
                .map(ClassEntity::getInstructorId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        Set<Long> ownerIds = entities.stream()
                .map(ClassEntity::getOwnerId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        Set<Long> operatorIds = entities.stream()
                .map(ClassEntity::getOperatorId) // 🌟 THÊM ĐOẠN NÀY LẤY ID OPERATOR
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        Set<Long> allUserIds = new HashSet<>();
        allUserIds.addAll(ownerIds);
        allUserIds.addAll(operatorIds);
        List<Long> classIds = entities.stream().map(ClassEntity::getId).collect(Collectors.toList());
        List<SubstituteRequest> pendingSOSRequests = substituteRequestRepository.findByClassIdInAndStatus(
                classIds,
                org.example.goalinproject.class_service_management.enums.ESubstituteStatus.PENDING
        );
        Set<Long> sosClassIdSet = pendingSOSRequests.stream()
                .map(SubstituteRequest::getClassId)
                .collect(Collectors.toSet());
        List<ClassSchedule> allSchedules = classScheduleRepository.findByClassIdIn(classIds);
        Map<Long, List<ClassSchedule>> scheduleMap = allSchedules.stream()
                .collect(Collectors.groupingBy(ClassSchedule::getClassId));
        Map<Long, User> userMap = userRepository.findAllById(allUserIds)
                .stream()
                .collect(Collectors.toMap(User::getId, u -> u));
        // 3. Query DB lấy Map
        // Map Giảng viên
        Map<Long, String> instructorMap = instructorProfileRepository.findAllById(instructorIds)
                .stream()
                .collect(Collectors.toMap(InstructorProfile::getId, InstructorProfile::getFullName));

        // 🔥 Map Owner (User)
        Map<Long, User> ownerMap = userRepository.findAllById(ownerIds)
                .stream()
                .collect(Collectors.toMap(User::getId, u -> u));

        // 4. Ráp dữ liệu vào DTO
        List<ClassResponseDTO> dtos = entities.stream().map(entity -> {
            // Lấy tên GV
            String gvName = instructorMap.getOrDefault(entity.getInstructorId(), "ID: " + entity.getInstructorId() + " (Chưa có tên)");

            // 🔥 Lấy thông tin Owner
            User owner = ownerMap.get(entity.getOwnerId());
            ClassResponseDTO.OwnerInfo ownerInfo = null;
            if (owner != null) {
                ownerInfo = new ClassResponseDTO.OwnerInfo(owner.getId(), owner.getEmail(), owner.getFullName());
            }

            List<ClassSchedule> mySchedules = scheduleMap.getOrDefault(entity.getId(), new ArrayList<>());
            List<ClassScheduleDTO> scheduleDTOs = mySchedules.stream().map(s ->
                    new ClassScheduleDTO(s.getId(), s.getStartTime(), s.getEndTime())
            ).collect(Collectors.toList());

            User operator = userMap.get(entity.getOperatorId());
            ClassResponseDTO.OperatorInfo operatorInfo = null;
            if (operator != null) {
                operatorInfo = new ClassResponseDTO.OperatorInfo(operator.getId(), operator.getEmail(), operator.getFullName());
            }

            return ClassResponseDTO.builder()
                    .id(entity.getId())
                    .title(entity.getTitle())
                    .status(entity.getStatus() != null ? entity.getStatus().name() : "")
                    .price(entity.getPrice())
                    .currentStudents(entity.getCurrentStudents())
                    .targetStudentCount(entity.getTargetStudentCount())
                    .registrationDeadline(entity.getRegistrationDeadline())
                    .instructor(new ClassResponseDTO.InstructorInfo(entity.getInstructorId(), gvName))
                    .owner(ownerInfo)
                    .operator(operatorInfo)
                    .schedules(scheduleDTOs)
                    .hasPendingSOS(sosClassIdSet.contains(entity.getId()))
                    .operatorStatus(entity.getOperatorStatus() != null ? entity.getOperatorStatus().name() : null)
                    .build();
        }).collect(Collectors.toList());

        return ApiResponse.builder()
                .code(1000)
                .result(new PageImpl<>(dtos, entityPage.getPageable(), entityPage.getTotalElements()))
                .build();
    }

    @PostMapping
    @PreAuthorize("hasAuthority('" + ClassPermissions.CLASS_CREATE + "')")
    public ResponseEntity<ApiResponse> createClass(@RequestBody CreateClassRequest request) {
        var result = classService.createDraftClass(request);
        return ResponseEntity.status(201).body(ApiResponse.builder()
                .message("Tạo lớp nháp thành công")
                .result(result)
                .build());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('" + ClassPermissions.CLASS_VIEW + "')")
    public ResponseEntity<ApiResponse> getClassDetail(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.builder().result(classService.getClassDetail(id)).build());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('" + ClassPermissions.CLASS_UPDATE + "')")
    public ResponseEntity<ApiResponse> updateClass(@PathVariable Long id, @RequestBody CreateClassRequest request) {
        return ResponseEntity.ok(ApiResponse.builder()
                .message("Cập nhật thành công")
                .result(classService.updateClass(id, request))
                .build());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('" + ClassPermissions.CLASS_DELETE + "')")
    public ResponseEntity<ApiResponse> deleteClass(@PathVariable Long id) {
        classService.deleteDraftClass(id);
        return ResponseEntity.ok(ApiResponse.builder().message("Đã xóa lớp nháp").build());
    }

    // ==========================================
    // 2. LIFECYCLE (VÒNG ĐỜI LỚP HỌC)
    // ==========================================

    @PostMapping("/{id}/publish")
    @PreAuthorize("hasAuthority('" + ClassPermissions.CLASS_PUBLISH + "')")
    public ResponseEntity<ApiResponse> publishClass(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.builder()
                .message("Đã mở lớp tuyển sinh")
                .result(classService.publishClass(id))
                .build());
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasAuthority('" + ClassPermissions.CLASS_CANCEL + "')")
    public ResponseEntity<ApiResponse> cancelClass(
            @PathVariable Long id,
            @RequestBody Map<String, Object> payload) {

        String reason = payload.containsKey("reason") && payload.get("reason") != null
                ? payload.get("reason").toString()
                : null;

        Boolean isInstructorFault = payload.containsKey("isInstructorFault") && payload.get("isInstructorFault") != null
                ? Boolean.parseBoolean(payload.get("isInstructorFault").toString())
                : false;

        // Truyền cả 3 tham số vào classService
        return ResponseEntity.ok(ApiResponse.builder()
                .message("Đã hủy lớp học")
                .result(classService.cancelClass(id, reason, isInstructorFault))
                .build());
    }

    @PostMapping("/{id}/close")
    @PreAuthorize("hasAuthority('" + ClassPermissions.CLASS_UPDATE + "')")
    public ResponseEntity<ApiResponse> closeClass(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.builder()
                .message("Đã kết thúc lớp học")
                .result(classService.closeClass(id))
                .build());
    }

    @PostMapping("/{id}/confirm")
    @PreAuthorize("hasAuthority('" + ClassPermissions.CLASS_CONFIRM + "')")
    public ResponseEntity<ApiResponse> confirmClass(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.builder()
                .message("Đã chốt lớp (Confirmed)")
                .result(classService.confirmClass(id))
                .build());
    }

    @PutMapping("/{id}/handle-pending")
    @PreAuthorize("hasAuthority('" + ClassPermissions.CLASS_CONFIRM + "')")
    public ResponseEntity<?> handlePendingClass(
            @PathVariable Long id,
            @RequestBody HandlePendingClassRequest request) {
        ClassEntity updatedClass = classService.handlePendingDecision(id, request);
        return ResponseEntity.ok(updatedClass);
    }

    @PutMapping("/{id}/transfer-owner")
    @PreAuthorize("hasAuthority('" + ClassPermissions.CLASS_UPDATE + "')")
    public ResponseEntity<ApiResponse<ClassEntity>> transferOwnership(
            @PathVariable Long id,
            @RequestBody TransferClassRequest request
    ) {
        ClassEntity updatedClass = classService.transferClassOwnership(id, request.getNewOwnerId());
        return ResponseEntity.ok(ApiResponse.<ClassEntity>builder()
                .code(1000)
                .message("Chuyển quyền sở hữu thành công!")
                .result(updatedClass)
                .build());
    }

    // ==========================================
    // 3. OPERATOR MANAGEMENT
    // ==========================================

    @GetMapping("/search-operators")
    @PreAuthorize("hasAuthority('" + ClassPermissions.CLASS_OPERATOR_ASSIGN + "')")
    public ResponseEntity<ApiResponse> searchOperators(
            @RequestParam(required = false, defaultValue = "") String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int limit
    ) {
        Pageable pageable = PageRequest.of(page - 1, limit);
        Page<User> pageResult = userRepository.searchOperators(keyword, pageable);

        List<OperatorDTO> dtos = pageResult.getContent().stream().map(u -> {
            OperatorDTO dto = new OperatorDTO();
            dto.setId(u.getId());
            dto.setEmail(u.getEmail());
            dto.setFullName(u.getFullName());
            return dto;
        }).collect(Collectors.toList());

        return ResponseEntity.ok(ApiResponse.builder().code(1000).result(dtos).build());
    }

    @PostMapping("/{id}/operator-respond")
    @PreAuthorize("hasAuthority('" + ClassPermissions.CLASS_OPERATOR_ACCEPT + "')")
    public ResponseEntity<ApiResponse> respondToAssignment(
            @PathVariable Long id,
            @RequestParam EOperatorStatus status
    ) {
        var result = ((ClassLifecycleServiceImpl) classService).respondToAssignment(id, status);
        return ResponseEntity.ok(ApiResponse.builder()
                .message("Đã cập nhật trạng thái: " + status)
                .result(result)
                .build());
    }

    @PatchMapping("/{id}/operator")
    @PreAuthorize("hasAuthority('" + ClassPermissions.CLASS_OPERATOR_ASSIGN + "')")
    public ResponseEntity<ApiResponse> changeOperator(
            @PathVariable Long id,
            @RequestBody Map<String, Object> payload
    ) {
        Long operatorId = payload.get("operatorId") != null ? Long.valueOf(payload.get("operatorId").toString()) : null;

        String statusStr = payload.get("operatorStatus") != null ? payload.get("operatorStatus").toString() : "PENDING";
        EOperatorStatus operatorStatus = EOperatorStatus.valueOf(statusStr);

         classService.changeClassOperator(id, operatorId);

        return ResponseEntity.ok(ApiResponse.builder()
                .code(1000)
                .message("Thay đổi trợ giảng thành công!")
                .build());
    }

    @Data
    public static class OperatorDTO {
        private Long id;
        private String fullName;
        private String email;
    }

    // ==========================================
    // 4. API TÁC ĐỘNG LỊCH (SCHEDULE ACTIONS)
    // ==========================================

    @PostMapping("/{id}/schedules")
    @PreAuthorize("hasAuthority('" + ClassPermissions.SCHEDULE_CREATE + "')")
    public ResponseEntity<ApiResponse> createSchedule(
            @PathVariable Long id,
            @Valid @RequestBody CreateScheduleRequest request // <--- Thêm @Valid ở đây
    ) {

        List<ClassSchedule> existingSchedules = classScheduleRepository.findByClassId(id);
        if (existingSchedules != null && !existingSchedules.isEmpty()) {
            throw new RuntimeException("Lớp học này đã có lịch. Chỉ được phép tạo ĐÚNG 1 BUỔI HỌC DUY NHẤT!");
        }

        var result = scheduleService.createSchedule(id, request);
        return ResponseEntity.ok(ApiResponse.builder()
                .message("Đã thêm buổi học thành công")
                .result(result)
                .build());
    }

    @PutMapping("/schedules/{scheduleId}")
    @PreAuthorize("hasAuthority('" + ClassPermissions.SCHEDULE_UPDATE + "')")
    public ResponseEntity<ApiResponse> updateSchedule(
            @PathVariable Long scheduleId,
            @Valid @RequestBody CreateScheduleRequest request
    ) {
        var result = scheduleService.updateSchedule(scheduleId, request);
        return ResponseEntity.ok(ApiResponse.builder()
                .message("Cập nhật buổi học thành công")
                .result(result)
                .build());
    }

    @DeleteMapping("/schedules/{scheduleId}")
    @PreAuthorize("hasAuthority('" + ClassPermissions.SCHEDULE_DELETE + "')")
    public ResponseEntity<ApiResponse> deleteSchedule(@PathVariable Long scheduleId) {
        scheduleService.deleteSchedule(scheduleId);
        return ResponseEntity.ok(ApiResponse.builder().message("Đã xóa buổi học").build());
    }

    @PostMapping("/{id}/schedules/generate")
    @PreAuthorize("hasAuthority('" + ClassPermissions.SCHEDULE_CREATE + "')")
    public ResponseEntity<ApiResponse> generateSchedules(@PathVariable Long id, @RequestBody GenerateScheduleRequest request) {
        scheduleService.generateSchedules(id, request);
        return ResponseEntity.ok(ApiResponse.builder().message("Đã tạo lịch tự động").build());
    }

    // ==========================================
    // 5. API PHỤC VỤ VẼ LỊCH & THÔNG TIN KHÁC
    // ==========================================

    @GetMapping("/instructors/{instructorId}/schedules")
    @PreAuthorize("hasAuthority('" + ClassPermissions.CLASS_VIEW + "')")
    public ResponseEntity<ApiResponse> getInstructorSchedules(@PathVariable Long instructorId) {
        var result = scheduleService.getInstructorSchedules(instructorId);
        return ResponseEntity.ok(ApiResponse.builder().result(result).build());
    }

    @GetMapping("/instructors/{id}/availability")
    @PreAuthorize("hasAuthority('" + ClassPermissions.CLASS_VIEW + "')")
    public ResponseEntity<ApiResponse> getInstructorAvailability(@PathVariable Long id) {
        InstructorProfile profile = instructorProfileRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy hồ sơ giảng viên với ID: " + id));

        List<InstructorAvailability> list = availabilityRepository.findByInstructorId(profile.getId());
        return ResponseEntity.ok(ApiResponse.builder().result(list).build());
    }

    @GetMapping("/{id}/schedules")
    @PreAuthorize("hasAuthority('" + ClassPermissions.CLASS_VIEW + "')")
    public ResponseEntity<ApiResponse> getSchedules(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.builder().result(scheduleService.getSchedulesByClass(id)).build());
    }

    // ==========================================
    // 6. API KHÓA LỊCH (AVAILABILITY LOCK)
    // ==========================================

    @PostMapping("/instructors/{id}/availability/lock")
    @PreAuthorize("hasAuthority('" + ClassPermissions.SCHEDULE_UPDATE + "')")
    public ResponseEntity<ApiResponse> lockSchedule(
            @PathVariable Long id,
            @RequestBody GenerateScheduleRequest req
    ) {
        InstructorProfile profile = instructorProfileRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Giảng viên không tồn tại (ID Profile: " + id + ")"));

        InstructorAvailability availability = InstructorAvailability.builder()
                .instructorId(profile.getId())
                .startTime(LocalDateTime.of(req.getStartDate(), req.getStartTime()))
                .endTime(LocalDateTime.of(req.getStartDate(), req.getEndTime()))
                .isLocked(true)
                .reason(req.getReason() != null ? req.getReason() : "Admin khóa lịch")
                .build();

        availabilityRepository.save(availability);
        return ResponseEntity.ok(ApiResponse.builder().message("Đã khóa lịch thành công").build());
    }

    @DeleteMapping("/instructors/availability/{availabilityId}")
    @PreAuthorize("hasAuthority('" + ClassPermissions.SCHEDULE_UPDATE + "')")
    public ResponseEntity<ApiResponse> unlockSchedule(@PathVariable Long availabilityId) {
        availabilityRepository.deleteById(availabilityId);
        return ResponseEntity.ok(ApiResponse.builder().message("Đã mở khóa lịch").build());
    }

    // ==========================================
    // 7. API QUẢN LÝ HỌC VIÊN & DỊCH VỤ
    // ==========================================

    @GetMapping("/{id}/registrations")
    @PreAuthorize("hasAuthority('" + ClassPermissions.CLASS_VIEW + "')")
    public ResponseEntity<ApiResponse> getClassRegistrations(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.builder().result(registrationService.getClassRegistrations(id)).build());
    }

    @PostMapping("/{id}/registrations")
    @PreAuthorize("hasAuthority('" + ClassPermissions.CLASS_UPDATE + "')")
    public ResponseEntity<ApiResponse> addStudentToClass(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Long studentId = Long.valueOf(body.get("studentId").toString());
        return ResponseEntity.ok(ApiResponse.builder()
                .message("Thêm học viên thành công")
                .result(registrationService.addStudentToClass(id, studentId))
                .build());

    }

    @DeleteMapping("/{classId}/registrations/{studentId}")
    @PreAuthorize("hasAuthority('" + ClassPermissions.CLASS_UPDATE + "')")
    public ResponseEntity<ApiResponse> removeStudent(@PathVariable Long classId, @PathVariable Long studentId) {
        classService.removeStudentFromClass(classId, studentId);
        return ResponseEntity.ok(ApiResponse.builder().message("Đã xóa học viên").build());
    }

    @PatchMapping("/{id}/registration-deadline")
    @PreAuthorize("hasAuthority('" + ClassPermissions.CLASS_UPDATE + "')")
    public ResponseEntity<ApiResponse> updateDeadline(@PathVariable Long id, @RequestBody Map<String, LocalDateTime> body) {
        return ResponseEntity.ok(ApiResponse.builder()
                .message("Gia hạn thành công")
                .result(classService.updateRegistrationDeadline(id, body.get("deadline")))
                .build());
    }

    @GetMapping("/services")
    @PreAuthorize("hasAuthority('" + ClassPermissions.CLASS_VIEW + "')")
    public ResponseEntity<ApiResponse> getServicePackages() {
        // 1. Lấy dữ liệu bằng code cũ chạy chuẩn của bạn
        List<ServiceEntity> services = serviceRepository.findByIsActiveTrue();

        // 2. Chạy vòng lặp để "lén" nhét thêm tên Form vào trường ảo @Transient
        for (ServiceEntity s : services) {
            if (s.getFeedbackFormId() != null) {
                String formName = feedbackFormRepository.findById(s.getFeedbackFormId())
                        .map(FeedbackForm::getName)
                        .orElse("Form Mặc định");
                s.setFeedbackFormName(formName);
            }
        }

        // 3. Trả về đúng code cũ của bạn
        return ResponseEntity.ok(ApiResponse.builder().result(services).build());
    }

    // ==========================================
    // 8. API SMART BOOKING & INSTRUCTORS (🔥 ĐÃ FIX LOGIC)
    // ==========================================

    @GetMapping("/aggregated-free-slots")
    @PreAuthorize("hasAuthority('" + ClassPermissions.CLASS_CREATE + "') or hasAuthority('" + ClassPermissions.CLASS_VIEW + "')")
    public ResponseEntity<ApiResponse> getAggregatedFreeSlots(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to
    ) {
        // 1. Lấy tất cả lịch rảnh
        List<InstructorAvailability> allAvailabilities = availabilityRepository.findAllFreeSlotsInRange(from, to);

        // 2. Lấy tất cả lịch bận (Schedule)
        List<ClassSchedule> allSchedules = classScheduleRepository.findAllBusySchedulesInRange(from.minusDays(1), to.plusDays(1));

        // 🔥 FIX: Gom ID Lớp để lấy thông tin Instructor (Thay vì s.getClassEntity().getInstructor())
        Set<Long> classIds = allSchedules.stream().map(ClassSchedule::getClassId).collect(Collectors.toSet());
        List<ClassEntity> classes = classRepository.findAllById(classIds);

        // Map: ClassID -> InstructorID
        Map<Long, Long> classInstructorMap = classes.stream()
                .filter(c -> c.getInstructorId() != null)
                .collect(Collectors.toMap(ClassEntity::getId, ClassEntity::getInstructorId));

        // 3. Xây dựng Map lịch bận cho từng GV
        Map<Long, List<TimeRange>> busyMap = new HashMap<>();
        for (ClassSchedule s : allSchedules) {
            Long instructorId = s.getInstructorId(); // Ưu tiên GV dạy thay (trong Schedule)

            if (instructorId == null) {
                // Nếu không có GV dạy thay, lấy GV chính của lớp
                instructorId = classInstructorMap.get(s.getClassId());
            }

            if (instructorId == null) continue; // Lớp chưa có GV -> Bỏ qua

            LocalDateTime startVN = convertFromUTC(s.getStartTime()); // Hàm helper convert UTC -> VN
            LocalDateTime endVN = convertFromUTC(s.getEndTime());

            if(startVN != null && endVN != null) {
                busyMap.computeIfAbsent(instructorId, k -> new ArrayList<>()).add(new TimeRange(startVN, endVN));
            }
        }

        // 4. Trừ lịch bận ra khỏi lịch rảnh
        List<Map<String, Object>> finalFreeSlots = new ArrayList<>();
        for (InstructorAvailability av : allAvailabilities) {
            Long instructorId = av.getInstructorId();
            List<TimeRange> myBusyRanges = busyMap.getOrDefault(instructorId, new ArrayList<>());
            List<TimeRange> realFreeRanges = subtractSchedule(av.getStartTime(), av.getEndTime(), myBusyRanges);

            for (TimeRange range : realFreeRanges) {
                Map<String, Object> slot = new HashMap<>();
                slot.put("startTime", range.start);
                slot.put("endTime", range.end);
                slot.put("instructorId", instructorId);
                finalFreeSlots.add(slot);
            }
        }
        return ResponseEntity.ok(ApiResponse.builder().code(1000).result(finalFreeSlots).build());
    }

    @PostMapping("/suggest-instructor")
    @PreAuthorize("hasAuthority('" + ClassPermissions.CLASS_CREATE + "')")
    public ResponseEntity<ApiResponse> suggestInstructor(@RequestBody Map<String, String> payload) {
        LocalDateTime start = LocalDateTime.parse(payload.get("startTime"));
        LocalDateTime end = LocalDateTime.parse(payload.get("endTime"));
        InstructorProfileDTO suggestion = smartBookingService.suggestBestInstructor(start, end);

        if (suggestion == null) {
            return ResponseEntity.ok(ApiResponse.builder().result(null).message("Không tìm thấy GV phù hợp").build());
        }
        return ResponseEntity.ok(ApiResponse.builder().code(1000).result(suggestion).build());
    }

    @GetMapping("/instructors-list")
    @PreAuthorize("hasAuthority('" + ClassPermissions.CLASS_VIEW + "')")
    public ResponseEntity<ApiResponse> getInstructorProfiles() {
        List<InstructorProfile> profiles = instructorProfileRepository.findAll();
        List<InstructorProfileDTO> dtos = profiles.stream().map(p -> {
            User u = p.getUser();
            return InstructorProfileDTO.builder()
                    .id(p.getId())
                    .userId(u != null ? u.getId() : null)
                    .fullName(p.getFullName())
                    .email(u != null ? u.getEmail() : "")
                    .avatar(p.getAvatar())
                    .rankingScore(p.getInternalRatingScore() != null ? p.getInternalRatingScore().intValue() : 0)
                    .build();
        }).collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.builder().code(1000).result(dtos).build());
    }

    // ==========================================
    // 9. API LỊCH SỬ THAY ĐỔI
    // ==========================================
    @GetMapping("/{id}/logs")
    @PreAuthorize("hasAuthority('" + ClassPermissions.CLASS_VIEW + "')")
    public ResponseEntity<ApiResponse> getClassHistory(@PathVariable Long id) {
        List<ClassChangeLog> logs = classChangeLogRepository.findByClassIdOrderByTimestampDesc(id);
        return ResponseEntity.ok(ApiResponse.builder().code(1000).message("Lấy lịch sử thành công").result(logs).build());
    }

    // ==========================================
    // 10. HELPER METHODS
    // ==========================================
    @Data
    @AllArgsConstructor
    private static class TimeRange { LocalDateTime start; LocalDateTime end; }

    // 🔥 Helper xử lý Timezone (Copy từ Service sang cho tiện)
    private LocalDateTime convertFromUTC(LocalDateTime utcTime) {
        if (utcTime == null) return null;
        // Nếu DB lưu UTC, ta +7 để ra giờ VN hiển thị
        // Hoặc dùng ZoneId convert chuẩn:
        // return utcTime.atZone(ZoneId.of("UTC")).withZoneSameInstant(ZoneId.of("Asia/Ho_Chi_Minh")).toLocalDateTime();
        return utcTime.plusHours(7);
    }

    private List<TimeRange> subtractSchedule(LocalDateTime start, LocalDateTime end, List<TimeRange> busies) {
        List<TimeRange> result = new ArrayList<>();
        result.add(new TimeRange(start, end));
        if (busies == null || busies.isEmpty()) return result;
        busies.sort(Comparator.comparing(TimeRange::getStart));

        for (TimeRange busy : busies) {
            List<TimeRange> nextResult = new ArrayList<>();
            for (TimeRange current : result) {
                if (busy.getEnd().isBefore(current.start) || busy.getStart().isAfter(current.end)) {
                    nextResult.add(current);
                } else {
                    if (busy.getStart().isAfter(current.start)) nextResult.add(new TimeRange(current.start, busy.getStart()));
                    if (busy.getEnd().isBefore(current.end)) nextResult.add(new TimeRange(busy.getEnd(), current.end));
                }
            }
            result = nextResult;
        }
        return result;
    }

    // Ném vào trong AdminClassController
    @PostMapping("/reschedule")
    @PreAuthorize("hasAuthority('" + ClassPermissions.CLASS_UPDATE + "')")
    public ResponseEntity<?> adminRescheduleClass(@RequestBody RescheduleRequestDTO request) {
        // ĐẶC QUYỀN ADMIN: Luôn luôn là true để lách mọi luật lệ (quota, 24h)
        request.setSystemAction(true);

        registrationService.rescheduleClass(request);
        return ResponseEntity.ok("Admin chuyển lớp cho học viên thành công!");
    }

    @PatchMapping("/{classId}/feedback-form")
    @PreAuthorize("hasAuthority('" + ClassPermissions.CLASS_UPDATE + "')")
    public ResponseEntity<?> updateClassFeedbackForm(
            @PathVariable Long classId,
            @RequestBody @Valid UpdateFeedbackFormRequest request) {

        classService.updateFeedbackForm(classId, request.getFeedbackFormId());

        return ResponseEntity.ok("Cập nhật Form Feedback cho lớp thành công!");
    }


    @PostMapping("/generate-meet-link")
    @PreAuthorize("hasAuthority('" + ClassPermissions.SCHEDULE_CREATE + "')")
    public ResponseEntity<ApiResponse> generateMeetLink(
            @RequestBody CreateScheduleRequest payload, // 🔥 Dùng luôn DTO xịn xò của sếp
            @CurrentUser User currentUser
    ) throws Exception {

        // 1. Lấy Title từ DTO (Nếu sếp thích, sau này có thể dùng thêm getStartTime(), getEndTime() để set vào mô tả của sự kiện trên Google Calendar)
        String title = payload.getTitle();
        // 2. Lấy ID của Admin/Operator đang thao tác
        Long adminId = currentUser.getId();
        // 3. Gọi Service tạo Meet
        MeetingInfoRequest meetInfo = googleMeetService.createMeetingForAdmin(adminId, title);

        // 4. Trả về đúng trường 'link'
        return ResponseEntity.ok(ApiResponse.builder()
                .code(1000)
                .result(meetInfo.getLink())
                .build());
    }

    @GetMapping("/applies-to-options")
    @PreAuthorize("hasAuthority('" + ClassPermissions.CLASS_VIEW + "')") // Điều chỉnh quyền cho phù hợp với hệ thống của bạn
    public ResponseEntity<ApiResponse> getAppliesToOptions() {

        // Lấy tất cả dữ liệu từ bảng class_types
        List<ClassType> classTypes = classTypeRepository.findAll();

        List<Map<String, String>> options = new ArrayList<>();

        for (ClassType type : classTypes) {
            Map<String, String> map = new HashMap<>();
            map.put("value", type.getCode() != null ? type.getCode().name() : "");
            map.put("label", type.getName());

            options.add(map);
        }

        return ResponseEntity.ok(ApiResponse.builder().code(1000).result(options).build());
    }
    @PostMapping("/{id}/scan")
    @PreAuthorize("hasAuthority('" + ClassPermissions.CLASS_UPDATE + "')")
    public ResponseEntity<ApiResponse> scanClassManually(@PathVariable Long id) {
        // Có thể tái sử dụng logic của Cronjob (nếu classDeadlineScheduler hỗ trợ quét theo ID)
        // Hoặc tạm thời gọi quét toàn bộ để test
        classDeadlineScheduler.scanExpiredClasses();

        return ResponseEntity.ok(ApiResponse.builder()
                .message("Đã quét lớp thành công!")
                .build());
    }
    @GetMapping("/search-suggestion")
    public ResponseEntity<ApiResponse> getSuggestions(
            @RequestParam TermType type,
            @RequestParam(required = false, defaultValue = "") String keyword) {

        List<Map<String, Object>> suggestions = new ArrayList<>();
        String searchKey = "%" + keyword.toLowerCase() + "%";

        switch (type) {
            case COACHING_1_1 -> {
                Page<CoachingSession> sessions = coachingSessionRepository.findWithFilters(
                        searchKey, null, null, null, null, null, null, null, null, PageRequest.of(0, 10)
                );
                suggestions = sessions.getContent().stream().map(s -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("id", s.getId());
                    map.put("name", s.getTitle());
                    return map;
                }).collect(Collectors.toList());
            }
            case CLASS, GROUP_COACHING, WORKSHOP -> {
                // 🌟 Đã sửa: Trả về EClassType thay vì String
                EClassType classTypeEnum = mapTermTypeToClassTypeCode(type);
                suggestions = classRepository.searchSimpleByTypeCode(classTypeEnum, searchKey);
            }
        }

        return ResponseEntity.ok(ApiResponse.builder().result(suggestions).build());
    }

    // 🌟 Đã sửa: Hàm Helper trả về đúng Enum EClassType
    private EClassType mapTermTypeToClassTypeCode(TermType type) {
        return switch (type) {
            case CLASS -> EClassType.CLASS;
            case GROUP_COACHING -> EClassType.GROUP_COACHING;
            case WORKSHOP -> EClassType.WORKSHOP;
            default -> null;
        };
    }

    @PostMapping("/{id}/stop-sos")
    @PreAuthorize("hasAuthority('" + ClassPermissions.CLASS_UPDATE + "')")
    public ResponseEntity<ApiResponse> stopSOS(@PathVariable Long id) {
        substituteService.stopSubstituteSearch(id);
        return ResponseEntity.ok(ApiResponse.builder()
                .message("Đã dừng tìm kiếm giảng viên thay thế")
                .build());
    }

    @PostMapping("/{id}/complete")
    @PreAuthorize("hasAuthority('" + ClassPermissions.CLASS_UPDATE + "')") // Thay quyền nếu cần
    public ResponseEntity<ApiResponse> completeClass(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.builder()
                .message("Đã hoàn thành lớp học")
                .result(classService.completeClass(id))
                .build());
    }
}