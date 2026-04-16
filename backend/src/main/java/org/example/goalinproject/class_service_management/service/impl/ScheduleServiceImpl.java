package org.example.goalinproject.class_service_management.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.auth.security.SecurityUtils;
import org.example.goalinproject.class_service_management.dto.request.CreateScheduleRequest;
import org.example.goalinproject.class_service_management.dto.request.GenerateScheduleRequest;
import org.example.goalinproject.class_service_management.dto.request.SearchAvailableInstructorRequest;
import org.example.goalinproject.class_service_management.dto.response.AvailabilityCheckResponse;
import org.example.goalinproject.class_service_management.dto.response.InstructorProfileDTO;
import org.example.goalinproject.class_service_management.dto.response.ScheduleDTO;
import org.example.goalinproject.class_service_management.service.ScheduleService;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ScheduleServiceImpl implements ScheduleService {

    private final ClassScheduleRepository scheduleRepository;
    private final ClassRepository classRepository;
    private final InstructorAvailabilityRepository availabilityRepository;
    private final InstructorProfileRepository instructorProfileRepository;
    private final InstructorInternalRatingRepository ratingRepository;
    private final ClassChangeLogRepository logRepository;
    private final UserRepository userRepository;

    private static final Logger logger = LoggerFactory.getLogger(ScheduleServiceImpl.class);

    // --- HELPER METHODS ---
    private LocalDateTime convertToUTC(LocalDateTime localTime) {
        return localTime; // 🔥 Trả thẳng, không trừ 7 tiếng nữa
    }

    private LocalDateTime convertFromUTC(LocalDateTime utcTime) {
        return utcTime;   // 🔥 Trả thẳng, không cộng 7 tiếng nữa
    }

    private String formatTime(LocalDateTime dt) {
        if (dt == null) return "";
        return dt.format(DateTimeFormatter.ofPattern("HH:mm dd/MM"));
    }

    private void logScheduleAction(Long classId, String action, String detail) {
        String email = SecurityUtils.getCurrentUserEmail();
        User user = (email != null) ? userRepository.findByEmail(email).orElse(null) : null;
        Long userId = (user != null) ? user.getId() : 0L;
        String userName = (user != null) ? user.getEmail() : "Unknown";

        logRepository.save(ClassChangeLog.builder()
                .classId(classId)
                .editorId(userId)
                .editorName(userName)
                .actionType("SCHEDULE")
                .fieldChanged("Lịch học")
                .newValue(action + ": " + detail)
                .timestamp(LocalDateTime.now())
                .build());
    }

    // 🔥 FIX: Logic Validate Conflict dùng ID
    private void validateConflict(Long instructorId, LocalDateTime start, LocalDateTime end, Long excludeScheduleId) {
        if (instructorId == null) return; // Không có GV thì không cần check trùng

        LocalDateTime utcStart = convertToUTC(start);
        LocalDateTime utcEnd = convertToUTC(end);

        // 1. Check lịch bận cá nhân
        List<InstructorAvailability> lockedSlots = availabilityRepository.findLockedSlots(instructorId, utcStart, utcEnd);
        if (!lockedSlots.isEmpty()) {
            throw new RuntimeException("Giảng viên bận việc riêng: " + lockedSlots.get(0).getReason());
        }

        // 2. Check trùng lịch dạy (Dùng hàm Native Query mới sửa)
        List<ClassSchedule> conflicts = scheduleRepository.findConflictingSchedules(instructorId, utcStart, utcEnd);

        if (excludeScheduleId != null) {
            conflicts.removeIf(s -> s.getId().equals(excludeScheduleId));
        }

        if (!conflicts.isEmpty()) {
            // Phải fetch ClassTitle thủ công vì không còn s.getClassEntity()
            Long classId = conflicts.get(0).getClassId();
            String classTitle = classRepository.findById(classId).map(ClassEntity::getTitle).orElse("Lớp ID " + classId);
            throw new RuntimeException("Trùng lịch dạy với lớp: " + classTitle);
        }
    }

    @Override
    public AvailabilityCheckResponse checkInstructorAvailability(Long instructorId, LocalDateTime startTime, LocalDateTime endTime) {
        LocalDateTime utcStart = convertToUTC(startTime);
        LocalDateTime utcEnd = convertToUTC(endTime);

        List<ClassSchedule> conflicts = scheduleRepository.findConflictingSchedules(instructorId, utcStart, utcEnd);
        List<InstructorAvailability> lockedSlots = availabilityRepository.findLockedSlots(instructorId, utcStart, utcEnd);

        if (conflicts.isEmpty() && lockedSlots.isEmpty()) {
            return AvailabilityCheckResponse.builder().isAvailable(true).message("Giảng viên rảnh.").build();
        }

        List<String> details = new ArrayList<>();
        for (ClassSchedule s : conflicts) {
            String title = classRepository.findById(s.getClassId()).map(ClassEntity::getTitle).orElse("Lớp " + s.getClassId());
            details.add("Dạy lớp: " + title);
        }
        lockedSlots.forEach(s -> details.add("Bận việc riêng: " + s.getReason()));

        return AvailabilityCheckResponse.builder().isAvailable(false).message("Phát hiện trùng lịch!").conflictingDetails(details).build();
    }

    @Override
    @Transactional
    public ClassSchedule createSchedule(Long classId, CreateScheduleRequest request) {
        ClassEntity clazz = classRepository.findById(classId)
                .orElseThrow(() -> new RuntimeException("Lớp học không tồn tại"));

        if (request.getEndTime().isBefore(request.getStartTime())) {
            throw new RuntimeException("Thời gian kết thúc phải sau bắt đầu");
        }

        // 🔥 FIX: Lấy ID GV từ trường instructorId
        validateConflict(clazz.getInstructorId(), request.getStartTime(), request.getEndTime(), null);

        ClassSchedule schedule = ClassSchedule.builder()
                .classId(classId) // 🔥 FIX: Set classId (Long)
                .title(request.getTitle())
                .meetingUrl(request.getMeetingUrl())
                .startTime(convertToUTC(request.getStartTime()))
                .endTime(convertToUTC(request.getEndTime()))
                .operatorId(clazz.getOperatorId())
                .instructorId(clazz.getInstructorId())
                .isCompleted(false)
                .isCancelled(false)
                .build();

        ClassSchedule saved = scheduleRepository.save(schedule);
        logScheduleAction(classId, "THÊM MỚI", request.getTitle() + " (" + formatTime(request.getStartTime()) + ")");
        return saved;
    }

    @Override
    @Transactional
    public ClassSchedule updateSchedule(Long scheduleId, CreateScheduleRequest request) {
        ClassSchedule schedule = scheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new RuntimeException("Buổi học không tồn tại"));

        // 🔥 FIX: Lấy Class Info để validate
        ClassEntity clazz = classRepository.findById(schedule.getClassId())
                .orElseThrow(() -> new RuntimeException("Lớp học gốc không tồn tại"));

        validateConflict(clazz.getInstructorId(), request.getStartTime(), request.getEndTime(), scheduleId);

        String oldInfo = schedule.getTitle() + " (" + formatTime(convertFromUTC(schedule.getStartTime())) + ")";
        String newInfo = request.getTitle() + " (" + formatTime(request.getStartTime()) + ")";

        if (!oldInfo.equals(newInfo)) {
            logScheduleAction(schedule.getClassId(), "CẬP NHẬT", "Từ [" + oldInfo + "] sang [" + newInfo + "]");
        }

        schedule.setTitle(request.getTitle());
        schedule.setStartTime(convertToUTC(request.getStartTime()));
        schedule.setEndTime(convertToUTC(request.getEndTime()));
        schedule.setMeetingUrl(request.getMeetingUrl());
        schedule.setOperatorId(clazz.getOperatorId());
        schedule.setInstructorId(clazz.getInstructorId());

        return scheduleRepository.save(schedule);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void generateSchedules(Long classId, GenerateScheduleRequest request) {
        ClassEntity clazz = classRepository.findById(classId)
                .orElseThrow(() -> new RuntimeException("Lớp học không tồn tại"));

        LocalDate currentDate = request.getStartDate();
        int createdCount = 0;

        while (createdCount < request.getSessionCount()) {
            int currentDayOfWeek = currentDate.getDayOfWeek().getValue();
            if (request.getDaysOfWeek().contains(currentDayOfWeek)) {
                LocalDateTime start = LocalDateTime.of(currentDate, request.getStartTime());
                LocalDateTime end = LocalDateTime.of(currentDate, request.getEndTime());

                // 🔥 FIX: Dùng clazz.getInstructorId()
                validateConflict(clazz.getInstructorId(), start, end, null);

                ClassSchedule schedule = ClassSchedule.builder()
                        .classId(classId) // 🔥 FIX: Set classId
                        .title("Buổi " + (createdCount + 1))
                        .startTime(convertToUTC(start))
                        .endTime(convertToUTC(end))
                        .meetingUrl(request.getMeetingUrl())
                        .operatorId(clazz.getOperatorId())
                        .instructorId(clazz.getInstructorId())
                        .isCompleted(false)
                        .isCancelled(false)
                        .build();

                scheduleRepository.save(schedule);
                createdCount++;
            }
            currentDate = currentDate.plusDays(1);
        }
        logScheduleAction(classId, "TẠO TỰ ĐỘNG", "Đã tạo " + createdCount + " buổi học");
    }

    @Override
    public List<ScheduleDTO> getSchedulesByClass(Long classId) {
        // Lấy thông tin lớp 1 lần để map vào DTO
        ClassEntity clazz = classRepository.findById(classId).orElse(null);
        String classTitle = (clazz != null) ? clazz.getTitle() : "Unknown";
        String classStatus = (clazz != null) ? clazz.getStatus().name() : "";

        List<ClassSchedule> schedules = scheduleRepository.findByClassIdOrderByStartTimeAsc(classId);

        return schedules.stream().map(s -> ScheduleDTO.builder()
                .id(s.getId())
                .title(s.getTitle())
                .startTime(convertFromUTC(s.getStartTime()))
                .endTime(convertFromUTC(s.getEndTime()))
                .meetingUrl(s.getMeetingUrl())
                .classId(s.getClassId()) // 🔥 Dùng classId trực tiếp
                .classTitle(classTitle)  // Map thủ công
                .classStatus(classStatus)
                .build()
        ).collect(Collectors.toList());
    }

    @Override
    public void deleteSchedule(Long scheduleId) {
        ClassSchedule schedule = scheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new RuntimeException("Buổi học không tồn tại"));

        String info = schedule.getTitle() + " (" + formatTime(convertFromUTC(schedule.getStartTime())) + ")";
        logScheduleAction(schedule.getClassId(), "XÓA", info);

        scheduleRepository.deleteById(scheduleId);
    }

    @Override
    public List<ScheduleDTO> getInstructorSchedules(Long instructorId) {
        // 🔥 FIX: Hàm này dùng Native Query trong Repo mới sửa
        List<ClassSchedule> schedules = scheduleRepository.findSchedulesByInstructorId(instructorId);

        return schedules.stream().map(s -> {
            // Vì Native Query trả về ClassSchedule entity (nhưng classId là Long)
            // Ta cần lấy title lớp. Chấp nhận query N+1 nhẹ hoặc Cache nếu cần tối ưu.
            String classTitle = classRepository.findById(s.getClassId()).map(ClassEntity::getTitle).orElse("Unknown");
            String classStatus = classRepository.findById(s.getClassId()).map(c -> c.getStatus().name()).orElse("");

            return ScheduleDTO.builder()
                    .id(s.getId())
                    .title(s.getTitle())
                    .startTime(convertFromUTC(s.getStartTime()))
                    .endTime(convertFromUTC(s.getEndTime()))
                    .meetingUrl(s.getMeetingUrl())
                    .classId(s.getClassId())
                    .classTitle(classTitle)
                    .classStatus(classStatus)
                    .build();
        }).collect(Collectors.toList());
    }

    // ... (Phần findAvailableInstructors và getAggregatedFreeSlots giữ nguyên logic cũ, chỉ cần thay thế các đoạn gọi entity cũ nếu có) ...
    // Bạn chỉ cần copy nốt đoạn cuối từ file cũ vào đây nếu nó không báo lỗi Entity
    @Override
    public List<InstructorProfileDTO> findAvailableInstructors(SearchAvailableInstructorRequest request) {
        List<InstructorProfile> allInstructors = instructorProfileRepository.findAll();
        List<InstructorProfileDTO> candidates = new ArrayList<>();

        for (InstructorProfile instructor : allInstructors) {
            Long instructorId = instructor.getId();
            boolean isBusy = false;
            LocalDate currentDate = request.getStartDate();

            while (!currentDate.isAfter(request.getEndDate()) && !isBusy) {
                int dayOfWeek = currentDate.getDayOfWeek().getValue();
                if (request.getDaysOfWeek().contains(dayOfWeek)) {
                    LocalDateTime start = LocalDateTime.of(currentDate, request.getStartTime());
                    LocalDateTime end = LocalDateTime.of(currentDate, request.getEndTime());
                    LocalDateTime utcStart = convertToUTC(start);
                    LocalDateTime utcEnd = convertToUTC(end);

                    if (!scheduleRepository.findConflictingSchedules(instructorId, utcStart, utcEnd).isEmpty() ||
                            !availabilityRepository.findLockedSlots(instructorId, utcStart, utcEnd).isEmpty()) {
                        isBusy = true;
                        break;
                    }
                }
                currentDate = currentDate.plusDays(1);
            }

            if (!isBusy) {
                Integer score = ratingRepository.getTotalScore(instructorId);
                InstructorProfileDTO dto = convertToDTO(instructor);
                dto.setRankingScore(score != null ? score : 0);
                candidates.add(dto);
            }
        }
        return candidates.stream()
                .sorted(Comparator.comparing(InstructorProfileDTO::getRankingScore, Comparator.reverseOrder()))
                .collect(Collectors.toList());
    }

    private InstructorProfileDTO convertToDTO(InstructorProfile entity) {
        return InstructorProfileDTO.builder()
                .id(entity.getId())
                .userId(entity.getUser() != null ? entity.getUser().getId() : null)
                .fullName(entity.getFullName())
                .email(entity.getUser() != null ? entity.getUser().getEmail() : "")
                .avatar(entity.getAvatar())
                .phone(entity.getPhone())
                .bio(entity.getBio())
                .expertise(entity.getExpertise())
                .rankingScore(0)
                .build();
    }

    @Override
    public List<InstructorAvailability> getAggregatedFreeSlots(LocalDateTime from, LocalDateTime to) {
        return availabilityRepository.findAllFreeSlotsInRange(convertToUTC(from), convertToUTC(to));
    }
}