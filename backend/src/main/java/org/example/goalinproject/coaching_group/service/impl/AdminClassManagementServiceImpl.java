package org.example.goalinproject.coaching_group.service.impl;

import com.google.api.client.util.Value;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.class_service_management.enums.EOperatorStatus;
import org.example.goalinproject.coaching_group.dto.request.OpenClassRequest;
import org.example.goalinproject.coaching_group.dto.response.*;
import org.example.goalinproject.coaching_group.enums.BookingStatus;
import org.example.goalinproject.coaching_group.enums.CoachingGroupActivityAction;
import org.example.goalinproject.coaching_group.service.AdminClassManagementService;
import org.example.goalinproject.common.gg_meet.GoogleMeetService;
import org.example.goalinproject.common.notification.enums.NotificationChannel;
import org.example.goalinproject.common.notification.enums.NotificationType;
import org.example.goalinproject.common.notification.payload.NotificationPayloads;
import org.example.goalinproject.common.notification.service.NotificationFacadeService;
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
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdminClassManagementServiceImpl implements AdminClassManagementService {
    private final GoogleMeetService googleMeetService;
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
    private final CoachingPathwayRepository coachingPathwayRepository;
    // 🌟 1. THAY THẾ EmailService BẰNG NotificationFacadeService
    private final NotificationFacadeService notificationFacadeService;

    // 🌟 2. Lấy URL để cấu hình link nút bấm trong Email
    @Value("${app.frontend.url:http://localhost:5173}")
    private String frontendUrl;

    @Override
    @Transactional
    public OpenClassResponse openClass(OpenClassRequest request, Long adminId) {
        log.info("Admin is manually creating an EMPTY DRAFT class for blueprint ID: {}", request.getBlueprintId());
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
        newClass.setOperatorStatus(EOperatorStatus.PENDING);
        newClass.setRequiresPaymentBeforeConfirm(Boolean.TRUE);
        newClass.setInstructorId(request.getCoachId());
        newClass.setTargetStudentCount(request.getMaxSize());
        newClass.setPrice(BigDecimal.ZERO);
        newClass.setStatus(ClassStatus.DRAFT);
        newClass.setSchedulePattern("Dự kiến khai giảng: " + request.getTimeSlot().format(DateTimeFormatter.ofPattern("HH:mm")));

        // Lưu lớp để lấy ID
        newClass = classRepository.save(newClass);

        // Lấy thời lượng từ Blueprint
        int durationMinutes = blueprint.getDurationMinutes() != null ? blueprint.getDurationMinutes() : 120;

        ClassSchedule firstSchedule = new ClassSchedule();
        firstSchedule.setClassId(newClass.getId());
        firstSchedule.setInstructorId(request.getCoachId());
        firstSchedule.setOperatorId(request.getOperatorId());
        firstSchedule.setStartTime(request.getTimeSlot());
        firstSchedule.setEndTime(request.getTimeSlot().plusMinutes(durationMinutes));
        firstSchedule.setTitle(blueprint.getName() != null ? blueprint.getName() : "Buổi 1");
        firstSchedule.setIsCancelled(false);
        firstSchedule.setMeetingUrl(request.getMeetingUrl());
        firstSchedule.setGoogleEventId(request.getGoogleEventId());
        classScheduleRepository.save(firstSchedule);
        if (request.getGoogleEventId() != null && request.getOperatorId() != null) {
            userRepository.findById(request.getOperatorId()).ifPresent(op -> {
                try {
                    googleMeetService.addAttendeeToEvent(null, request.getGoogleEventId(), op.getEmail());
                    log.info("Đã tự động add Trợ giảng {} vào Calendar Coaching Group!", op.getEmail());
                } catch (Exception e) {
                    log.error("Lỗi khi add Trợ giảng vào Coaching Group Calendar: {}", e.getMessage());
                }
            });
        }
        // 🔥 ĐÃ CẮT BỎ ĐOẠN TỰ ĐỘNG BỐC HỌC SINH Ở ĐÂY 🔥
        // Lớp tạo ra thủ công sẽ hoàn toàn TRỐNG (0 học sinh). Admin sẽ tự gắp sau.

        log.info("Lớp DRAFT {} đã tạo thành công. Sĩ số hiện tại: 0 (Đợi Admin thêm thủ công).", newClass.getId());
        logActivity(newClass.getId(), adminId, userRepository.findById(adminId).get().getEmail(), CoachingGroupActivityAction.CREATE_CLASS, "Khởi tạo LỚP NHÁP (Trống) từ Blueprint " + request.getBlueprintId());

        return OpenClassResponse.builder()
                .classId(newClass.getId())
                .build();
    }

    // =======================================================================
    // 2. DUYỆT LỚP ĐỀ XUẤT (ADMIN CHỐT GIẢNG VIÊN & MỞ LỚP)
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

        // 3. Lấy thời lượng từ Blueprint
        org.example.goalinproject.entity.SessionBlueprint blueprint = blueprintRepository.findById(draftClass.getBlueprintId())
                .orElseThrow(() -> new RuntimeException("Blueprint không tồn tại"));
        int durationMinutes = blueprint.getDurationMinutes() != null ? blueprint.getDurationMinutes() : 120;

        // 4. 🔥 FIX TẠI ĐÂY: TÌM LỊCH HỌC CŨ RA ĐỂ CẬP NHẬT (Tránh đẻ thêm dòng mới)
        ClassSchedule firstSchedule = classScheduleRepository.findFirstByClassIdOrderByStartTimeAsc(draftClass.getId())
                .orElseGet(ClassSchedule::new); // Nếu vì lý do siêu nhiên nào đó mà chưa có thì mới tạo mới

        firstSchedule.setClassId(draftClass.getId());
        firstSchedule.setInstructorId(coachId);

        // Nếu Operator thay đổi so với lúc nháp, ta mới set lại PENDING.
        // Còn nếu giữ nguyên người cũ, thì kệ status hiện tại của họ (để bảo toàn chữ ACCEPTED)
        if (firstSchedule.getOperatorId() == null || !firstSchedule.getOperatorId().equals(draftClass.getOperatorId())) {
            firstSchedule.setOperatorId(draftClass.getOperatorId());
            firstSchedule.setOperatorStatus("PENDING");
        }

        firstSchedule.setStartTime(timeSlot);
        firstSchedule.setEndTime(timeSlot.plusMinutes(durationMinutes));
        if (firstSchedule.getTitle() == null) {
            firstSchedule.setTitle(blueprint.getName() != null ? blueprint.getName() : "Buổi 1");
        }
        firstSchedule.setIsCancelled(false);

        // Lưu đè lên dòng cũ
        firstSchedule = classScheduleRepository.save(firstSchedule);

        // 🔥 5. GỬI MAIL CHO GIẢNG VIÊN VÀ OPERATOR BẰNG FACADE 🔥

        // Gửi cho Giảng viên
        userRepository.findById(coachId).ifPresent(coach -> {
            String targetUrl = frontendUrl + "/instructor/dashboard";

            // 🌟 CHUẨN PAYLOAD: Dùng ClassAssignmentPayload
            NotificationPayloads.ClassAssignmentPayload payload = new NotificationPayloads.ClassAssignmentPayload(
                    coach.getFullName(),
                    "Giảng viên",
                    "Coaching Group: " + draftClass.getTitle(), // 🔥 THÊM TIỀN TỐ
                    "Bạn đã được phân công làm Giảng viên cho lớp học này.",
                    targetUrl
            );

            notificationFacadeService.sendNotification(
                    coach.getId(),
                    "Phân công Giảng dạy",
                    "Bạn đã được phân công làm Giảng viên cho lớp: " + draftClass.getTitle(),
                    targetUrl,
                    NotificationType.COACHING_GROUP_INSTRUCTOR_ASSIGNED, // ✅ ĐÃ ĐỔI ENUM MỚI
                    NotificationChannel.WEB_AND_EMAIL,
                    payload
            );
        });

        // Gửi cho Trợ giảng (Operator)
        if (draftClass.getOperatorId() != null) {
            ClassSchedule finalFirstSchedule = firstSchedule;
            userRepository.findById(draftClass.getOperatorId()).ifPresent(op -> {
                String targetUrl = frontendUrl + "/operator/coaching-confirm?sessionId=" + finalFirstSchedule.getId();

                // 🌟 CHUẨN PAYLOAD: Dùng ClassAssignmentPayload
                NotificationPayloads.ClassAssignmentPayload payload = new NotificationPayloads.ClassAssignmentPayload(
                        op.getFullName(),
                        "Trợ giảng",
                        "Coaching Group: " + draftClass.getTitle(), // 🔥 THÊM TIỀN TỐ
                        "Bạn được phân công làm Trợ giảng cho lớp. Vui lòng xác nhận.",
                        targetUrl
                );

                notificationFacadeService.sendNotification(
                        op.getId(),
                        "Yêu cầu hỗ trợ lớp học",
                        "Bạn được phân công làm Trợ giảng cho lớp: " + draftClass.getTitle() + ". Vui lòng xác nhận.",
                        targetUrl,
                        NotificationType.COACHING_GROUP_OPERATOR_INVITE, // ✅ ĐÃ ĐỔI ENUM MỚI
                        NotificationChannel.WEB_AND_EMAIL,
                        payload
                );
            });
        }

        // 6. MỞ KHÓA CHO HỌC SINH & GỬI MAIL
        List<ClassBooking> proposedBookings = classBookingRepository.findByMatchedClassIdAndStatus(classId, BookingStatus.PROPOSED_MATCH);

        for (ClassBooking booking : proposedBookings) {
            int currentSession = booking.getTargetSessionIndex() != null ? booking.getTargetSessionIndex() : 1;

            User studentUser = userRepository.findById(booking.getStudentId()).orElse(null);
            String studentName = studentUser != null ? studentUser.getFullName() : "Học viên";

            if (currentSession == 1 && !Boolean.TRUE.equals(booking.getIsFullyPaid())) {
                // Đợi buổi 1 -> Cọc 30% -> Chuyển thành MATCHED
                booking.setStatus(BookingStatus.MATCHED);

                // Gửi mail báo học viên đóng tiền nốt trong 24h
                if (studentUser != null) {
                    String deadlineStr = LocalDateTime.now().plusHours(24).format(DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy"));
                    String targetUrl = frontendUrl + "/classes/" + draftClass.getId();

                    // 🌟 CHUẨN PAYLOAD: Dùng ClassTimeSensitivePayload
                    NotificationPayloads.ClassTimeSensitivePayload payload = new NotificationPayloads.ClassTimeSensitivePayload(
                            studentName,
                            "Coaching Group: " + draftClass.getTitle(), // 🔥 THÊM TIỀN TỐ
                            deadlineStr,
                            targetUrl
                    );

                    notificationFacadeService.sendNotification(
                            studentUser.getId(),
                            "Thanh toán giữ chỗ lớp học",
                            "Lớp học '" + draftClass.getTitle() + "' đã có chỗ. Vui lòng thanh toán phần còn lại trong 24h tới.",
                            targetUrl,
                            NotificationType.COACHING_GROUP_WAITLIST_INVITATION, // ✅ ĐÃ ĐỔI ENUM MỚI
                            NotificationChannel.WEB_AND_EMAIL,
                            payload
                    );
                }
            } else {
                // Từ buổi 2 trở đi -> Chuyển thành CONFIRMED và cho vào lớp luôn
                booking.setStatus(BookingStatus.CONFIRMED);

                ClassParticipation participation = new ClassParticipation();
                participation.setClassId(draftClass.getId());
                Long profileId = studentProfileRepository.findByUserId(booking.getStudentId()).get().getId();
                participation.setStudentId(profileId);
                participation.setLeadStatus(org.example.goalinproject.class_preparation.enums.LeadStatus.CONVERTED);
                participation.setStatus(org.example.goalinproject.enrollment.enums.ParticipationStatus.STUDYING);
                System.out.println("chay day r");
                classParticipationRepository.save(participation);

                // Gửi mail báo học viên VIP đã có suất vào thẳng lớp học
                if (studentUser != null) {
                    String targetUrl = frontendUrl + "/enrollment/my-learning";

                    // 🌟 CHUẨN PAYLOAD: Dùng ClassStatusPayload
                    NotificationPayloads.ClassStatusPayload payload = new NotificationPayloads.ClassStatusPayload(
                            studentName,
                            "Coaching Group: " + draftClass.getTitle(), // 🔥 THÊM TIỀN TỐ
                            "Bạn đã được đặc cách xếp thẳng vào lớp, hãy chuẩn bị cho chặng học sắp tới nhé!",
                            targetUrl
                    );

                    notificationFacadeService.sendNotification(
                            studentUser.getId(),
                            "Xác nhận xếp lớp thành công",
                            "Bạn đã được xếp thẳng vào lớp " + draftClass.getTitle() + "!",
                            targetUrl,
                            NotificationType.COACHING_GROUP_STATUS_UPDATE, // ✅ ĐÃ ĐỔI ENUM MỚI
                            NotificationChannel.WEB_AND_EMAIL,
                            payload
                    );
                }
            }
            classBookingRepository.save(booking);
        }

        log.info("Successfully approved DRAFT class ID {}. Unlocked {} students & Emails Sent to Queue.", classId, proposedBookings.size());

        return OpenClassResponse.builder()
                .classId(draftClass.getId())
                .build();
    }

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
            ClassSchedule firstSchedule = classScheduleRepository.findFirstByClassIdOrderByStartTimeAsc(clazz.getId()).orElse(null);
            LocalDateTime startDate = firstSchedule != null ? firstSchedule.getStartTime() : null;
            String meetingUrl = firstSchedule != null ? firstSchedule.getMeetingUrl() : null;

            // Lấy sĩ số thực tế (Dùng lại hàm count có sẵn của bác)
            // 🔥 FIX: Đếm sĩ số từ bảng ClassBooking (Bao gồm cả người chờ nộp tiền và người đã chốt)
            List<BookingStatus> activeClassStatuses = java.util.Arrays.asList(
                    BookingStatus.PROPOSED_MATCH, // Đang ở lớp Nháp
                    BookingStatus.MATCHED,        // Đang chờ đóng 70%
                    BookingStatus.CONFIRMED       // Đã đóng full tiền
            );
            long enrolledCount = classBookingRepository.countByMatchedClassIdAndStatusIn(clazz.getId(), activeClassStatuses);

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
                    .meetingUrl(meetingUrl)
                    .build();
        }).collect(java.util.stream.Collectors.toList());
    }

    @Override
    public List<StudentInClassResponse> getStudentsByClassId(Long classId) {
        log.info("Fetching students for class ID: {}", classId);

        List<ClassBooking> bookings = classBookingRepository.findByMatchedClassId(classId);

        return bookings.stream().map(booking -> {
            StudentProfiles profile = studentProfileRepository.findByUserId(booking.getStudentId()).orElse(null);

            // 🔥 Lấy thông tin giá tiền từ Pathway
            BigDecimal totalPrice = BigDecimal.ZERO;
            if (booking.getPathwayId() != null) {
                totalPrice = coachingPathwayRepository.findById(booking.getPathwayId())
                        .map(org.example.goalinproject.entity.CoachingPathway::getPrice)
                        .orElse(BigDecimal.ZERO);
            }

            return StudentInClassResponse.builder()
                    .studentId(booking.getStudentId())
                    .studentName(profile != null && profile.getFullName() != null ? profile.getFullName() : "Học viên ẩn danh")
                    .targetType(profile != null ? profile.getTargetType() : "Chưa rõ")
                    .discType(profile != null ? profile.getLatestDiscType() : null)
                    .classId(classId)
                    .bookingStatus(booking.getStatus().name())
                    // 🔥 BƠM TIỀN VÀO DTO
                    .depositAmount(booking.getDepositAmount() != null ? booking.getDepositAmount() : BigDecimal.ZERO)
                    .totalPackagePrice(totalPrice)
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

        // 1. Cập nhật thông tin cơ bản
        if (request.getTitle() != null) {
            clazz.setTitle(request.getTitle());
        }
        if (request.getCoachId() != null) {
            clazz.setInstructorId(request.getCoachId());
        }
        if (request.getMaxSize() != null) {
            clazz.setTargetStudentCount(request.getMaxSize());
        }
        if (request.getStatus() != null) {
            clazz.setStatus(ClassStatus.valueOf(request.getStatus().toUpperCase()));
        }

        // 2. Xử lý đổi Operator
        if (request.getOperatorId() != null && !request.getOperatorId().equals(clazz.getOperatorId())) {
            clazz.setOperatorId(request.getOperatorId());
            clazz.setOperatorStatus(EOperatorStatus.PENDING); // Đổi người thì reset status về PENDING
        }

        // 3. Xử lý Lịch học (Đồng bộ Mentor, Operator, Thời gian, Link Meet)
        classScheduleRepository.findFirstByClassIdOrderByStartTimeAsc(classId)
                .ifPresent(schedule -> {
                    boolean isScheduleChanged = false;

                    // Đồng bộ Mentor & Operator
                    if (request.getCoachId() != null) {
                        schedule.setInstructorId(request.getCoachId());
                        isScheduleChanged = true;
                    }
                    if (request.getOperatorId() != null) {
                        schedule.setOperatorId(request.getOperatorId());
                        isScheduleChanged = true;
                    }

                    // Đồng bộ Thời gian
                    if (request.getTimeSlot() != null) {
                        clazz.setSchedulePattern("Khai giảng lúc: " + request.getTimeSlot().format(DateTimeFormatter.ofPattern("HH:mm")));
                        schedule.setStartTime(request.getTimeSlot());
                        schedule.setEndTime(request.getTimeSlot().plusHours(2));
                        isScheduleChanged = true;
                    }

                    // 🔥 Đồng bộ Link Meet & Google Event ID
                    if (request.getGoogleEventId() != null && !request.getGoogleEventId().isEmpty()) {
                        schedule.setGoogleEventId(request.getGoogleEventId());
                        schedule.setMeetingUrl(request.getMeetingUrl());
                        clazz.setGoogleEventId(request.getGoogleEventId()); // Lưu cả vào ClassEntity
                        isScheduleChanged = true;
                    } else if (request.getMeetingUrl() != null && !request.getMeetingUrl().isEmpty()) {
                        // Trường hợp nhập tay Link Meet (không có Event ID)
                        schedule.setMeetingUrl(request.getMeetingUrl());
                        isScheduleChanged = true;
                    }

                    if (isScheduleChanged) {
                        classScheduleRepository.save(schedule);
                    }
                });

        // 4. 🔥 GOOGLE MEET LOGIC: Mời Trợ giảng vào Calendar
        // Lấy ID sự kiện mới nhất (hoặc cũ nếu không update link)
        String currentEventId = (request.getGoogleEventId() != null && !request.getGoogleEventId().isEmpty())
                ? request.getGoogleEventId()
                : clazz.getGoogleEventId();

        if (currentEventId != null && !currentEventId.isEmpty() && clazz.getOperatorId() != null) {
            userRepository.findById(clazz.getOperatorId()).ifPresent(op -> {
                try {
                    // Dùng null cho adminId vì Bot tự động
                    googleMeetService.addAttendeeToEvent(null, currentEventId, op.getEmail());
                    log.info("Đã tự động add Trợ giảng {} vào Calendar Coaching Group (Lúc Cập nhật)!", op.getEmail());
                } catch (Exception e) {
                    log.error("Lỗi khi add Trợ giảng vào Coaching Group Calendar: {}", e.getMessage());
                }
            });
        }

        // 5. Lưu và ghi Log
        logActivity(classId, adminId, userRepository.findById(adminId).get().getEmail(), CoachingGroupActivityAction.UPDATE_CLASS, "Đã cập nhật thông tin lớp (Kèm cấu hình Link Meet)");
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
        List<ClassBooking> bookings = classBookingRepository.findByMatchedClassId(classId);

        for (ClassBooking booking : bookings) {
            // Xóa mã lớp đã ghép
            booking.setMatchedClassId(null);

            // 🔥 LOGIC MỚI: BẢO LƯU TRẠNG THÁI ĐÓNG TIỀN
//            if (booking.getStatus() == BookingStatus.CONFIRMED) {
//                // Đã đóng full 100%: Giữ nguyên chữ CONFIRMED để làm "bùa hộ mệnh" không bị đòi tiền nữa.
//                // AI sẽ tự biết vớt những ông mang bùa này.
//            } else {
//                // Mới cọc 30% (MATCHED) hoặc đang kẹt (PROPOSED_MATCH): Trả về WAITING như bình thường
//                booking.setStatus(BookingStatus.WAITING);
//            }
            booking.setStatus(BookingStatus.WAITING);

            classBookingRepository.save(booking);

            // Tìm và xóa Participation (Danh sách học sinh chính thức)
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
        List<ClassBooking> waitingBookings = classBookingRepository.findAvailableBookingsByBlueprintId(clazz.getBlueprintId(), Pageable.unpaged()).getContent();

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

        // 🔥 FIX LOGIC: Dựa vào trạng thái Lớp học để gán trạng thái Vé (Booking)
        if (clazz.getStatus() == ClassStatus.DRAFT) {
            // LỚP ĐANG LÀ NHÁP (DRAFT)
            // Không cần biết Buổi 1 hay Buổi n, cứ nhét vào lớp nháp thì trạng thái là Đề Xuất (PROPOSED_MATCH)
            booking.setStatus(BookingStatus.PROPOSED_MATCH);
            log.info("Admin đã thêm thủ công User {} vào LỚP NHÁP {}. Đang ở trạng thái PROPOSED_MATCH.", userId, classId);

        } else {
            // LỚP ĐÃ MỞ (OPEN / IN_PROGRESS...)
            if (currentSession == 1 && Boolean.FALSE.equals(booking.getIsFullyPaid())) {
                // Buổi 1: Đòi nốt 70% tiền
                booking.setStatus(BookingStatus.MATCHED);
                log.info("Admin đã thêm thủ công User {} vào LỚP MỞ {}. Đòi nốt 70% (MATCHED).", userId, classId);

                // (Tùy chọn) Bác có thể cắm hàm gửi email nhắc đóng tiền ở đây
            } else {
                // Từ Buổi 2: Có bùa VIP, vứt thẳng vào lớp
                booking.setStatus(BookingStatus.CONFIRMED);

                ClassParticipation participation = new ClassParticipation();
                participation.setClassId(classId);
                Long profileId = studentProfileRepository.findByUserId(userId).get().getId();
                participation.setStudentId(profileId);
                participation.setLeadStatus(org.example.goalinproject.class_preparation.enums.LeadStatus.CONVERTED);
                participation.setStatus(org.example.goalinproject.enrollment.enums.ParticipationStatus.STUDYING);
                classParticipationRepository.save(participation);

                log.info("Admin đã thêm thủ công User {} (VIP Buổi {}) vào LỚP MỞ {}. Đã duyệt thẳng (CONFIRMED).", userId, currentSession, classId);
            }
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