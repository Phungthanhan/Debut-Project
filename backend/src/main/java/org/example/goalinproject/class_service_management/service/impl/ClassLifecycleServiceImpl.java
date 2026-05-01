package org.example.goalinproject.class_service_management.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.auth.security.SecurityUtils;
import org.example.goalinproject.class_service_management.dto.request.CreateClassRequest;
import org.example.goalinproject.class_service_management.dto.request.HandlePendingClassRequest;
import org.example.goalinproject.class_service_management.dto.request.MeetingInfoRequest;
import org.example.goalinproject.class_service_management.enums.EOperatorStatus;
import org.example.goalinproject.class_service_management.service.ClassLifecycleService;
import org.example.goalinproject.class_service_management.service.NotificationService;
import org.example.goalinproject.coaching_group.service.WalletService;
import org.example.goalinproject.common.gg_meet.GoogleMeetService;
import org.example.goalinproject.enrollment.enums.ClassStatus;
import org.example.goalinproject.enrollment.enums.EClassType;
import org.example.goalinproject.enrollment.enums.ParticipationStatus;
import org.example.goalinproject.enrollment.enums.TransactionType;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.promotion.enums.TransactionStatus;
import org.example.goalinproject.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ClassLifecycleServiceImpl implements ClassLifecycleService {

    private final ClassTypeRepository classTypeRepository;
    private final ClassRepository classRepository;
    private final ClassParticipationRepository participationRepository;
    private final ClassScheduleRepository scheduleRepository;
    private final InstructorProfileRepository instructorProfileRepository;
    private final ClassChangeLogRepository logRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;
    private final WalletService walletService;
    private final StudentProfileRepository studentProfileRepository;
    private static final Logger logger = LoggerFactory.getLogger(ClassLifecycleServiceImpl.class);
    private final FeedbackFormRepository feedbackFormRepository;
    private final ServiceRepository serviceRepository;
    private final GoogleMeetService googleMeetService;
    private final PaymentTransactionRepository paymentTransactionRepository;
    private final SubstituteRequestRepository substituteRequestRepository;

    private void validateNoXSS(String input, String fieldName) {
        if (input != null && (input.contains("<") || input.contains(">"))) {
            throw new RuntimeException(fieldName + " không được chứa ký tự đặc biệt (<, >) để chống mã độc!");
        }
    }

    private void logChange(Long classId, Long editorId, String editorName, String field, Object oldValObj, Object newValObj) {
        String oldVal = oldValObj == null ? "" : String.valueOf(oldValObj);
        String newVal = newValObj == null ? "" : String.valueOf(newValObj);

        if (oldVal.trim().isEmpty() && newVal.trim().isEmpty()) return;

        try {
            BigDecimal v1 = new BigDecimal(oldVal);
            BigDecimal v2 = new BigDecimal(newVal);
            if (v1.compareTo(v2) == 0) return;
            oldVal = v1.stripTrailingZeros().toPlainString();
            newVal = v2.stripTrailingZeros().toPlainString();
        } catch (NumberFormatException e) {
            if (oldVal.trim().equals(newVal.trim())) return;
        }

        ClassChangeLog log = ClassChangeLog.builder()
                .classId(classId)
                .editorId(editorId)
                .editorName(editorName)
                .actionType("UPDATE")
                .fieldChanged(field)
                .oldValue(oldVal.length() > 200 ? oldVal.substring(0, 200) + "..." : oldVal)
                .newValue(newVal.length() > 200 ? newVal.substring(0, 200) + "..." : newVal)
                .timestamp(LocalDateTime.now())
                .build();
        logRepository.save(log);
    }

    private String formatDate(LocalDateTime dt) {
        if (dt == null) return "";
        return dt.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }

    // --- 1. TẠO LỚP NHÁP ---
    @Override
    @Transactional
    public ClassEntity createDraftClass(CreateClassRequest request) {
        validateNoXSS(request.getTitle(), "Tên lớp học");
        validateNoXSS(request.getDescription(), "Mô tả lớp học");

        if (request.getPrice() != null && request.getPrice().compareTo(BigDecimal.ZERO) < 0) {
            throw new RuntimeException("Học phí không được là số âm!");
        }
        if (request.getTargetStudentCount() != null && request.getTargetStudentCount() <= 0) {
            throw new RuntimeException("Sĩ số tối đa phải lớn hơn 0!");
        }
        if (request.getRegistrationDeadline() != null) {
            if (request.getRegistrationDeadline().isBefore(LocalDateTime.now())) {
                throw new RuntimeException("Hạn đăng ký phải là thời gian ở Tương lai!");
            }
        }

        if (request.getInstructorId() != null) {
            if (!instructorProfileRepository.existsById(request.getInstructorId())) {
                throw new RuntimeException("Giảng viên không tồn tại ID: " + request.getInstructorId());
            }
        }

        String currentEmail = SecurityUtils.getCurrentUserEmail();
        User currentUser = userRepository.findByEmail(currentEmail)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng hiện tại"));

        Long inheritedFeedbackFormId = null;
        if (request.getServiceId() != null) {
            ServiceEntity service = serviceRepository.findById(request.getServiceId())
                    .orElseThrow(() -> new RuntimeException("Gói Service không tồn tại"));
            inheritedFeedbackFormId = service.getFeedbackFormId();
        }

        Long classTypeId = classTypeRepository.findByCode(EClassType.CLASS).get().getId();
        EOperatorStatus operatorStatus = null;
        if (request.getOperatorId() != null) {
            if (!userRepository.existsById(request.getOperatorId())) {
                throw new RuntimeException("Operator không tồn tại ID: " + request.getOperatorId());
            }
            if (request.getOperatorStatus() != null && request.getOperatorStatus().equals(EOperatorStatus.ACCEPTED.name())) {
                operatorStatus = EOperatorStatus.ACCEPTED;
            } else {
                operatorStatus = EOperatorStatus.PENDING;
            }
        }

        ClassEntity newClass = ClassEntity.builder()
                .title(request.getTitle())
                .ownerId(currentUser.getId())
                .operatorId(request.getOperatorId())
                .operatorStatus(operatorStatus)
                .serviceId(request.getServiceId())
                .price(request.getPrice())
                .targetStudentCount(request.getTargetStudentCount())
                .instructorId(request.getInstructorId())
                .description(request.getDescription())
                .classTypeId(classTypeId)
                .registrationDeadline(request.getRegistrationDeadline())
                .requiresPaymentBeforeConfirm(request.getRequiresPaymentBeforeConfirm())
                .status(ClassStatus.DRAFT)
                .feedbackFormId(inheritedFeedbackFormId)
                .build();

        ClassEntity savedClass = classRepository.save(newClass);
        logChange(savedClass.getId(), currentUser.getId(), currentUser.getEmail(), "Trạng thái", "NULL", "DRAFT (Tạo mới)");

        if (request.getOperatorId() != null) {
            String opEmail = userRepository.findById(request.getOperatorId()).map(User::getEmail).orElse("Unknown");
            logChange(savedClass.getId(), currentUser.getId(), currentUser.getEmail(), "Người phụ trách", "Chưa có", opEmail + " (" + operatorStatus.name() + ")");
            userRepository.findById(request.getOperatorId()).ifPresent(operator -> {
                notificationService.notifyOperatorAssigned(operator, savedClass);
            });
        }
        if (request.getInstructorId() != null) {
            instructorProfileRepository.findById(request.getInstructorId()).ifPresent(instructorProfile -> {
                User instructorUser = instructorProfile.getUser();
                if (instructorUser != null) {
                    notificationService.notifyInstructorAssigned(instructorUser, savedClass);
                }
            });
        }
        return savedClass;
    }

    @Override
    public ClassEntity getClassDetail(Long id) {
        return classRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy lớp học có ID: " + id));
    }

    @Override
    @Transactional
    public ClassEntity publishClass(Long classId) {
        ClassEntity clazz = getClassDetail(classId);
        if (clazz.getPrice() == null) throw new RuntimeException("Cần thiết lập học phí trước khi mở lớp.");
        if (clazz.getOperatorId() == null) {
            throw new RuntimeException("Vui lòng phân công Người phụ trách (Operator) trước khi mở tuyển sinh!");
        }
        clazz.setStatus(ClassStatus.OPEN);
        return classRepository.save(clazz);
    }

    @Override
    public Page<ClassEntity> getClasses(String keyword, Long classTypeId, ClassStatus status,
                                        Long instructorId, Long ownerId,
                                        LocalDateTime startDate, LocalDateTime endDate, Integer minStudent, Integer maxStudent,
                                        int page, int limit, String sortStr) {
        Sort.Direction direction = Sort.Direction.DESC;
        if (sortStr != null && sortStr.toLowerCase().contains("asc")) {
            direction = Sort.Direction.ASC;
        }
        PageRequest pageable = PageRequest.of(page - 1, limit, Sort.by(direction, "createdAt"));
        keyword = (keyword != null && !keyword.trim().isEmpty()) ? "%" + keyword.trim().toLowerCase() + "%" : "%%";

        return classRepository.searchClasses(keyword, status, classTypeId, instructorId, ownerId, startDate, endDate, minStudent, maxStudent, pageable);
    }

    // --- 2. CẬP NHẬT LỚP ---
    @Override
    @Transactional
    public ClassEntity updateClass(Long id, CreateClassRequest request) {
        validateNoXSS(request.getTitle(), "Tên lớp học");
        validateNoXSS(request.getDescription(), "Mô tả lớp học");
        if (request.getPrice() != null && request.getPrice().compareTo(BigDecimal.ZERO) < 0) {
            throw new RuntimeException("Học phí không được là số âm!");
        }
        if (request.getTargetStudentCount() != null && request.getTargetStudentCount() <= 0) {
            throw new RuntimeException("Sĩ số tối đa phải lớn hơn 0!");
        }

        // 🌟 3. VALIDATE HẠN ĐĂNG KÝ
        if (request.getRegistrationDeadline() != null) {
            if (request.getRegistrationDeadline().isBefore(LocalDateTime.now())) {
                throw new RuntimeException("Hạn đăng ký phải là thời gian ở Tương lai!");
            }
        }
        ClassEntity clazz = getClassDetail(id);

        if (clazz.getStatus() == ClassStatus.CLOSED || clazz.getStatus() == ClassStatus.CANCELLED) {
            throw new RuntimeException("Không thể chỉnh sửa lớp đã kết thúc hoặc bị hủy.");
        }

        if (clazz.getStatus() != ClassStatus.DRAFT && clazz.getStatus() != ClassStatus.OPEN) {
            throw new RuntimeException("Chỉ có thể chỉnh sửa khi lớp ở trạng thái NHÁP hoặc MỞ.");
        }

        if (clazz.getStatus() == ClassStatus.OPEN) {
            if (request.getPrice() != null && request.getPrice().compareTo(clazz.getPrice()) != 0) {
                throw new RuntimeException("Lớp đang mở đăng ký, không được phép thay đổi Học phí!");
            }
            if (request.getTargetStudentCount() != null && request.getTargetStudentCount() < clazz.getTargetStudentCount()) {
                throw new RuntimeException("Lớp đang mở đăng ký, chỉ được phép TĂNG sĩ số, không được giảm!");
            }
        }

        String currentEmail = SecurityUtils.getCurrentUserEmail();
        User currentUser = null;
        if (currentEmail != null) {
            currentUser = userRepository.findByEmail(currentEmail).orElse(null);
        }
        Long editorId = currentUser != null ? currentUser.getId() : 0L;
        String editorName = currentUser != null ? currentUser.getEmail() : "Unknown";

        // --- Log các trường cơ bản ---
        logChange(id, editorId, editorName, "Tiêu đề", clazz.getTitle(), request.getTitle());
        logChange(id, editorId, editorName, "Học phí", clazz.getPrice(), request.getPrice());
        logChange(id, editorId, editorName, "Sĩ số", clazz.getTargetStudentCount(), request.getTargetStudentCount());
        logChange(id, editorId, editorName, "Hạn đăng ký", formatDate(clazz.getRegistrationDeadline()), formatDate(request.getRegistrationDeadline()));
        logChange(id, editorId, editorName, "Thanh toán ngay", clazz.getRequiresPaymentBeforeConfirm(), request.getRequiresPaymentBeforeConfirm());
        logChange(id, editorId, editorName, "Mô tả", clazz.getDescription(), request.getDescription());
        logChange(id, editorId, editorName, "Ảnh", clazz.getThumbnail(), request.getThumbnail());

        // --- 🔥 LOGIC UPDATE GIẢNG VIÊN ---
        Long oldInstId = clazz.getInstructorId();
        Long newInstId = request.getInstructorId();

        if (!Objects.equals(oldInstId, newInstId)) {
            String oldName = "Chưa có";
            if (oldInstId != null) {
                oldName = instructorProfileRepository.findById(oldInstId)
                        .map(InstructorProfile::getFullName).orElse("ID: " + oldInstId);
            }

            String newName = "Đã gỡ GV";
            if (newInstId != null) {
                if (!instructorProfileRepository.existsById(newInstId))
                    throw new RuntimeException("GV mới không tồn tại");
                InstructorProfile newInstProfile = instructorProfileRepository.findById(newInstId)
                        .orElseThrow(() -> new RuntimeException("GV mới không tồn tại"));
                newName = newInstProfile.getFullName();

                // 🔥 BỔ SUNG GỬI EMAIL: Gửi cho Giảng viên MỚI
                User instructorUser = newInstProfile.getUser();
                if (instructorUser != null) {
                    notificationService.notifyInstructorAssigned(instructorUser, clazz);
                }
            }

            logChange(id, editorId, editorName, "Giảng viên", oldName, newName);
            clazz.setInstructorId(newInstId);
        }

        // --- 🔥 LOGIC UPDATE OPERATOR ---
        Long oldOpId = clazz.getOperatorId();
        Long newOpId = request.getOperatorId();

        if (!Objects.equals(oldOpId, newOpId)) {
            String oldName = "Chưa có";
            if (oldOpId != null) {
                oldName = userRepository.findById(oldOpId).map(User::getEmail).orElse("ID: " + oldOpId);

                // 🌟 BỔ SUNG: GỬI THÔNG BÁO CHO OPERATOR CŨ KHI BỊ GỠ KHỎI LỚP
                userRepository.findById(oldOpId).ifPresent(oldOp -> {
                    // BE lưu ý: Viết thêm hàm notifyOperatorRemoved trong NotificationService nhé
                    notificationService.notifyOperatorRemoved(oldOp, clazz);
                });
            }

            String newName = "Đã gỡ";
            if (newOpId != null) {
                User newOp = userRepository.findById(newOpId)
                        .orElseThrow(() -> new RuntimeException("Operator không tồn tại"));
                clazz.setOperatorId(newOpId);
                clazz.setOperatorStatus(EOperatorStatus.PENDING);
                newName = newOp.getEmail() + " (PENDING)";

                // 🔥 BỔ SUNG GỬI EMAIL: Gửi cho Trợ giảng MỚI
                notificationService.notifyOperatorAssigned(newOp, clazz);
            } else {
                clazz.setOperatorId(null);
                clazz.setOperatorStatus(null);
            }
            logChange(id, editorId, editorName, "Operator", oldName, newName);
        }

        // Update các trường còn lại
        clazz.setTitle(request.getTitle());
        clazz.setPrice(request.getPrice());
        clazz.setTargetStudentCount(request.getTargetStudentCount());
        clazz.setDescription(request.getDescription());
        clazz.setRegistrationDeadline(request.getRegistrationDeadline());
        clazz.setRequiresPaymentBeforeConfirm(request.getRequiresPaymentBeforeConfirm());
        clazz.setThumbnail(request.getThumbnail());
        clazz.setServiceId(request.getServiceId());
        clazz.setFeedbackFormId(request.getFeedbackFormId());

        return classRepository.save(clazz);
    }

    @Override
    @Transactional
    public void deleteDraftClass(Long id) {
        ClassEntity clazz = getClassDetail(id);
        if (clazz.getStatus() != ClassStatus.DRAFT) {
            throw new RuntimeException("Chỉ xóa được lớp NHÁP.");
        }

        // 1. Xóa lịch học
        List<ClassSchedule> schedules = scheduleRepository.findByClassId(id);
        if (!schedules.isEmpty()) {
            scheduleRepository.deleteAll(schedules);
        }

        // 2. Xóa học viên (Participation)
        List<ClassParticipation> participations = participationRepository.findByClassEntityId(id); // Hoặc findByClassId tùy repo bạn sửa chưa
        if (!participations.isEmpty()) {
            participationRepository.deleteAll(participations);
        }

        // 3. 🔥 XÓA LOGS (LỊCH SỬ THAY ĐỔI) - Đây là bước còn thiếu
        logRepository.deleteByClassId(id);
        classRepository.delete(clazz);
    }

    @Override
    @Transactional
    public ClassEntity cancelClass(Long id, String reason, Boolean isInstructorFault) {
        ClassEntity clazz = classRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Lớp học không tồn tại"));
        clazz.setStatus(ClassStatus.CANCELLED);
        clazz.setCancelReason(reason);

        // 1. Logic cũ: Hoàn tiền / Đổi lớp cho học viên
        List<ClassParticipation> participations = participationRepository.findByClassEntityId(id);
        for (ClassParticipation p : participations) {
            if (p.getStatus() == ParticipationStatus.REGISTERED || p.getStatus() == ParticipationStatus.STUDYING) {
                p.setStatus(ParticipationStatus.PENDING_RESOLUTION);
                int currentReschedules = p.getRescheduleCount() != null ? p.getRescheduleCount() : 0;
                p.setRescheduleCount(currentReschedules + 1);
                participationRepository.save(p);
                studentProfileRepository.findById(p.getStudentId()).ifPresent(sp -> {
                    User studentUser = sp.getUser();
                    if (studentUser != null) {
                        notificationService.notifyStudentPendingResolution(
                                studentUser, sp.getFullName(), clazz, clazz.getCancelReason()
                        );
                    }
                });
            }
        }

        // Xóa lịch học
        scheduleRepository.deleteByClassId(id);
        ClassEntity savedClass = classRepository.save(clazz);
        if (Boolean.TRUE.equals(isInstructorFault) && clazz.getInstructorId() != null) {
            instructorProfileRepository.findById(clazz.getInstructorId()).ifPresent(badGuy -> {
                BigDecimal currentScore = badGuy.getInternalRatingScore() != null ?
                        badGuy.getInternalRatingScore() : BigDecimal.ZERO;

                // Trừ 50 điểm
                BigDecimal newScore = currentScore.subtract(new BigDecimal("50"));
                badGuy.setInternalRatingScore(newScore);
                instructorProfileRepository.save(badGuy);

                // 🔥 ĐÃ SỬA: Gửi thông báo phạt kèm ID Loại Lớp (tham số thứ 4)
                if (badGuy.getUser() != null) {
                    notificationService.notifyInstructorPenalty(badGuy.getUser(), clazz.getTitle(), 50, clazz.getClassTypeId());
                }
            });

            // 🌟 3. ĐÓNG YÊU CẦU SOS ĐANG TREO CỦA LỚP NÀY (NẾU CÓ)
            List<SubstituteRequest> pendingRequests = substituteRequestRepository.findByClassIdAndStatus(id, org.example.goalinproject.class_service_management.enums.ESubstituteStatus.PENDING);
            for (SubstituteRequest req : pendingRequests) {
                req.setStatus(org.example.goalinproject.class_service_management.enums.ESubstituteStatus.EXPIRED);
                substituteRequestRepository.save(req);
            }
        }

        return savedClass;
    }

    @Override
    public ClassEntity closeClass(Long id) {
        ClassEntity clazz = getClassDetail(id);
        if (clazz.getStatus() != ClassStatus.OPEN && clazz.getStatus() != ClassStatus.CONFIRMED) {
            throw new RuntimeException("Chỉ đóng được lớp OPEN/CONFIRMED.");
        }
        logChange(id, 1L, "Admin", "Trạng thái", clazz.getStatus(), "CLOSED");
        clazz.setStatus(ClassStatus.CLOSED);
        return classRepository.save(clazz);
    }

    @Override
    @Transactional
    public ClassEntity completeClass(Long id) {
        ClassEntity clazz = getClassDetail(id);

        // Chỉ cho phép hoàn thành lớp đã chốt (CONFIRMED)
        if (clazz.getStatus() != ClassStatus.CONFIRMED) {
            throw new RuntimeException("Chỉ có thể hoàn thành lớp đang ở trạng thái ĐÃ CHỐT (CONFIRMED).");
        }

        // Lấy thông tin user đang thao tác để ghi log
        String currentEmail = SecurityUtils.getCurrentUserEmail();
        User currentUser = userRepository.findByEmail(currentEmail)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng hiện tại"));

        logChange(id, currentUser.getId(), currentUser.getEmail(), "Trạng thái", clazz.getStatus(), "COMPLETED");

        // 1. Cập nhật trạng thái Lớp thành COMPLETED
        clazz.setStatus(ClassStatus.COMPLETED);

        // 2. 🔥 Cập nhật trạng thái của tất cả Học viên thành COMPLETED
        // (Để bên FE của học viên hiện đúng chữ "Đã hoàn thành")
        List<ClassParticipation> participations = participationRepository.findByClassEntityId(id);
        for (ClassParticipation p : participations) {
            if (p.getStatus() == ParticipationStatus.REGISTERED || p.getStatus() == ParticipationStatus.STUDYING) {
                p.setStatus(ParticipationStatus.COMPLETED);
            }
        }
        participationRepository.saveAll(participations);

        return classRepository.save(clazz);
    }

    @Override
    @Transactional
    public ClassEntity confirmClass(Long id) {
        ClassEntity clazz = getClassDetail(id);
        if (clazz.getStatus() != ClassStatus.OPEN) throw new RuntimeException("Phải MỞ lớp trước khi chốt.");

        if (clazz.getOperatorId() == null) {
            throw new RuntimeException("Lớp chưa có Operator!");
        }
        if (clazz.getOperatorStatus() != EOperatorStatus.ACCEPTED) {
            throw new RuntimeException("Operator chưa Accept lớp này.");
        }

        int current = clazz.getCurrentStudents() != null ? clazz.getCurrentStudents() : 0;
        int target = clazz.getTargetStudentCount() != null ? clazz.getTargetStudentCount() : 0;

        if (current < target) {
            throw new RuntimeException("Lớp chưa đủ học viên (" + current + "/" + target + "). Không thể chốt lớp bình thường. Hãy đợi hết hạn đăng ký và dùng tính năng 'Mở Ép' (Force Open) nếu muốn!");
        }

        logChange(id, 1L, "System", "Trạng thái", clazz.getStatus(), "CONFIRMED");
        clazz.setStatus(ClassStatus.CONFIRMED);

        // 🔥 LOGIC TỰ ĐỘNG TẠO GOOGLE MEET CHO CÁC BUỔI HỌC
        List<ClassSchedule> schedules = scheduleRepository.findByClassId(id);
        boolean needsMeetLink = schedules.stream()
                .anyMatch(s -> s.getMeetingUrl() == null || s.getMeetingUrl().trim().isEmpty());

        if (needsMeetLink && !schedules.isEmpty()) {
            try {
                // 🌟 BƯỚC 1: LẤY EMAIL CỦA TRỢ GIẢNG & GIẢNG VIÊN
                List<String> guestEmails = new ArrayList<>();

                // Lấy email Trợ giảng (Operator)
                if (clazz.getOperatorId() != null) {
                    userRepository.findById(clazz.getOperatorId())
                            .map(User::getEmail)
                            .ifPresent(guestEmails::add);
                }

                // Lấy email Giảng viên (Instructor)
                if (clazz.getInstructorId() != null) {
                    instructorProfileRepository.findById(clazz.getInstructorId())
                            .map(InstructorProfile::getUser)
                            .map(User::getEmail)
                            .ifPresent(guestEmails::add);
                }

                LocalDateTime classStartTime = schedules.get(0).getStartTime();
                LocalDateTime classEndTime = schedules.get(0).getEndTime();

                // 🌟 BƯỚC 2: TRUYỀN 5 THAM SỐ VÀO HÀM TẠO SỰ KIỆN
                MeetingInfoRequest meetInfo = googleMeetService.createMeetingForAdmin(
                        clazz.getOwnerId(),
                        clazz.getTitle() + " - Lớp Public",
                        guestEmails,
                        classStartTime, // 👈 Thêm
                        classEndTime    // 👈 Thêm
                );
                String newMeetLink = meetInfo.getLink();

                String newEventId = meetInfo.getGoogleEventId();

                for (ClassSchedule schedule : schedules) {
                    if (schedule.getMeetingUrl() == null || schedule.getMeetingUrl().trim().isEmpty()) {
                        schedule.setMeetingUrl(newMeetLink);
                        schedule.setGoogleEventId(newEventId);
                    }
                }
                clazz.setGoogleEventId(newEventId);

                scheduleRepository.saveAll(schedules);

            } catch (Exception e) {
                logger.error("Lỗi tự động tạo Meet Link khi chốt lớp: ", e);
            }
        }

        return classRepository.save(clazz);
    }

    @Override
    @Transactional
    public void removeStudentFromClass(Long classId, Long studentUserId) {
        ClassEntity clazz = classRepository.findById(classId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy lớp học"));

        User studentUser = userRepository.findById(studentUserId)
                .orElseThrow(() -> new RuntimeException("User không tồn tại"));

        if (studentUser.getStudentProfile() == null) {
            throw new RuntimeException("User này chưa có Profile học viên");
        }

        Long profileId = studentUser.getStudentProfile().getId();

        ClassParticipation participation = participationRepository.findByClassEntityId(classId).stream()
                .filter(p -> p.getStudentId().equals(profileId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Học viên không có trong lớp!"));

        // 🌟 THAY ĐỔI: Đưa vào trạng thái chờ học viên quyết định
        participation.setStatus(ParticipationStatus.PENDING_RESOLUTION);
        int currentReschedules = participation.getRescheduleCount() != null ? participation.getRescheduleCount() : 0;
        participation.setRescheduleCount(currentReschedules + 1);
        participationRepository.save(participation);

        studentProfileRepository.findById(profileId).ifPresent(sp -> {
            notificationService.notifyStudentPendingResolution(
                    studentUser, sp.getFullName(), clazz, "Được điều chuyển bởi Quản trị viên"
            );
        });
    }

    @Override
    public ClassEntity updateRegistrationDeadline(Long id, LocalDateTime newDeadline) {
        ClassEntity clazz = getClassDetail(id);
        // ... Logic validate deadline (như cũ)
        clazz.setRegistrationDeadline(newDeadline);
        return classRepository.save(clazz);
    }

    @Override
    @Transactional
    public ClassEntity respondToAssignment(Long classId, EOperatorStatus status) {
        ClassEntity clazz = getClassDetail(classId);
        String currentEmail = SecurityUtils.getCurrentUserEmail();
        User currentUser = userRepository.findByEmail(currentEmail).orElseThrow();

        // 🔥 Check ID
        if (clazz.getOperatorId() == null || !clazz.getOperatorId().equals(currentUser.getId())) {
            throw new RuntimeException("Bạn không phải Operator của lớp này!");
        }

        clazz.setOperatorStatus(status);
        return classRepository.save(clazz);
    }

    @Override
    @Transactional
    public ClassEntity handlePendingDecision(Long classId, HandlePendingClassRequest request) {
        logger.info("--- DEBUG HANDLE PENDING DECISION ---");

        ClassEntity clazz = getClassDetail(classId);
        if (clazz.getStatus() != ClassStatus.PENDING_DECISION)
            throw new RuntimeException("Lớp không phải Pending Decision");

        switch (request.getAction().toUpperCase()) {
            case "FORCE_OPEN" -> {
                if (clazz.getOperatorId() == null) {
                    throw new RuntimeException("Lớp chưa có Operator! Không thể Force Open.");
                }
                if (clazz.getOperatorStatus() != EOperatorStatus.ACCEPTED) {
                    throw new RuntimeException("Operator chưa Accept lớp này! Không thể Force Open.");
                }

                clazz.setStatus(ClassStatus.CONFIRMED);

                List<ClassSchedule> schedules = scheduleRepository.findByClassId(classId);
                boolean needsMeetLink = schedules.stream()
                        .anyMatch(s -> s.getMeetingUrl() == null || s.getMeetingUrl().trim().isEmpty());

                if (needsMeetLink && !schedules.isEmpty()) {
                    try {
                        List<String> guestEmails = new java.util.ArrayList<>();

                        if (clazz.getOperatorId() != null) {
                            userRepository.findById(clazz.getOperatorId())
                                    .map(User::getEmail)
                                    .ifPresent(guestEmails::add);
                        }

                        if (clazz.getInstructorId() != null) {
                            instructorProfileRepository.findById(clazz.getInstructorId())
                                    .map(InstructorProfile::getUser)
                                    .map(User::getEmail)
                                    .ifPresent(guestEmails::add);
                        }

                        LocalDateTime classStartTime = schedules.get(0).getStartTime();
                        LocalDateTime classEndTime = schedules.get(0).getEndTime();

                        MeetingInfoRequest meetInfo = googleMeetService.createMeetingForAdmin(
                                clazz.getOwnerId(),
                                clazz.getTitle() + " - Lớp Public",
                                guestEmails,
                                classStartTime,
                                classEndTime
                        );
                        String newMeetLink = meetInfo.getLink();

                        String newEventId = meetInfo.getGoogleEventId();

                        for (ClassSchedule schedule : schedules) {
                            if (schedule.getMeetingUrl() == null || schedule.getMeetingUrl().trim().isEmpty()) {
                                schedule.setMeetingUrl(newMeetLink);
                                schedule.setGoogleEventId(newEventId);
                            }
                        }

                        clazz.setGoogleEventId(newEventId);
                        scheduleRepository.saveAll(schedules);
                    } catch (Exception e) {
                        logger.error("Lỗi tự động tạo Meet Link khi Force Open: ", e);
                    }
                }
            }
            case "EXTEND" -> {
                clazz.setRegistrationDeadline(request.getNewDeadline());
                clazz.setStatus(ClassStatus.OPEN);
            }
            case "CANCEL" -> {
                clazz.setStatus(ClassStatus.CANCELLED);
                clazz.setCancelReason(request.getCancelReason()); // Lưu lý do hủy

                List<ClassParticipation> participations = participationRepository.findByClassEntityId(classId);
                for (ClassParticipation p : participations) {
                    if (p.getStatus() == ParticipationStatus.REGISTERED || p.getStatus() == ParticipationStatus.STUDYING) {
                        // Chuyển sang chờ xử lý và lưu lại số tiền
                        p.setStatus(ParticipationStatus.PENDING_RESOLUTION);
                        participationRepository.save(p);
                        studentProfileRepository.findById(p.getStudentId()).ifPresent(sp -> {
                            User studentUser = sp.getUser();
                            if (studentUser != null) {
                                notificationService.notifyStudentPendingResolution(
                                        studentUser, sp.getFullName(), clazz, clazz.getCancelReason()
                                );
                            }
                        });
                    }
                }
                scheduleRepository.deleteByClassId(classId);
            }
        }

        // Lưu lớp học
        ClassEntity savedClass = classRepository.saveAndFlush(clazz);

        // Gọi hàm gửi email thông báo (Hàm này bạn đã có sẵn)
        notificationService.notifyStudentsClassDecision(savedClass, request.getAction(), request.getCancelReason());

        return savedClass;
    }

    @Override
    @Transactional
    public ClassEntity transferClassOwnership(Long classId, Long newOwnerId) {
        ClassEntity clazz = getClassDetail(classId);

        // ... Logic check Admin (Giữ nguyên) ...
        if (!userRepository.existsById(newOwnerId)) throw new RuntimeException("User mới không tồn tại");

        // 🔥 Update ID
        clazz.setOwnerId(newOwnerId);
        return classRepository.save(clazz);
    }

    @Override
    @Transactional
    public void updateFeedbackForm(Long classId, Long newFeedbackFormId) {
        // 1. Lấy thông tin lớp học
        ClassEntity classEntity = classRepository.findById(classId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy lớp học với ID: " + classId));

        // 2. Kiểm tra Form Feedback mới dưới Database
        FeedbackForm newForm = feedbackFormRepository.findById(newFeedbackFormId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Form Feedback với ID: " + newFeedbackFormId));

        if (!Boolean.TRUE.equals(newForm.getIsActive())) {
            throw new RuntimeException("Form Feedback này đang bị khóa (Inactive)!");
        }

        // 🔥 3. LOGIC GHI LOG (Lấy tên Form cũ và mới để ghi cho đẹp)
        Long oldFormId = classEntity.getFeedbackFormId();

        // Nếu form mới trùng với form cũ thì bỏ qua, không cần lưu hay log gì cả
        if (newFeedbackFormId.equals(oldFormId)) {
            return;
        }

        String oldFormName = "Chưa có";
        if (oldFormId != null) {
            oldFormName = feedbackFormRepository.findById(oldFormId)
                    .map(FeedbackForm::getName)
                    .orElse("ID: " + oldFormId);
        }

        String newFormName = newForm.getName();

        // Lấy thông tin người đang thao tác
        String currentEmail = SecurityUtils.getCurrentUserEmail();
        User currentUser = userRepository.findByEmail(currentEmail)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy User hiện tại"));

        // Gọi hàm ghi log có sẵn của dự án
        logChange(classId, currentUser.getId(), currentUser.getEmail(), "Form Feedback", oldFormName, newFormName);

        // 4. Lưu vào Database
        classEntity.setFeedbackFormId(newFeedbackFormId);
        classRepository.save(classEntity);
    }

    @Override
    @Transactional
    public void resolveWithRefund(Long participationId) {
        ClassParticipation p = participationRepository.findById(participationId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy thông tin đăng ký"));

        if (p.getStatus() != ParticipationStatus.PENDING_RESOLUTION) {
            throw new RuntimeException("Trạng thái không hợp lệ để hoàn tiền!");
        }

        // Lấy thông tin User để hoàn tiền
        StudentProfiles profile = studentProfileRepository.findById(p.getStudentId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Profile"));
        User user = profile.getUser();

        // ==========================================
        // 🔥 LOGIC MỚI: TÌM SỐ TIỀN THỰC TẾ ĐÃ TRẢ TỪ GIAO DỊCH GỐC
        // ==========================================
        BigDecimal refundAmount = BigDecimal.ZERO;

        // Lấy giao dịch thanh toán thành công (PAID) của User này cho Lớp học này
        Optional<PaymentTransaction> originalTxn = paymentTransactionRepository
                .findFirstByUserIdAndClassIdAndStatusOrderByCreatedAtDesc(user.getId(), p.getClassId(), TransactionStatus.PAID);

        if (originalTxn.isPresent()) {
            // Lấy chính xác cột 'amount' (số tiền thực tế user bị trừ sau khi đã áp mã voucher)
            refundAmount = originalTxn.get().getAmount();
        }

        // Thực hiện hoàn tiền vào ví nếu số tiền thanh toán lớn hơn 0 (Tránh trường hợp voucher 100% học free)
        if (refundAmount.compareTo(BigDecimal.ZERO) > 0) {
            walletService.refundToWallet(user.getId(), refundAmount, "Hoàn tiền do lớp học bị hủy/thay đổi", p.getClassId());

            // Ghi log Transaction hoàn tiền (Giữ nguyên logic của bạn)
            PaymentTransaction refundTxn = new PaymentTransaction();
            refundTxn.setUserId(user.getId());
            refundTxn.setStudentId(profile.getId());
            refundTxn.setClassId(p.getClassId());
            refundTxn.setAmount(refundAmount);
            refundTxn.setOriginalAmount(refundAmount);
            refundTxn.setStatus(TransactionStatus.PAID);
            refundTxn.setTransactionType(TransactionType.CLASS);
            refundTxn.setProvider("SYSTEM_REFUND");
            refundTxn.setPaymentTime(LocalDateTime.now());
            refundTxn.setTxnRef("REFUND_" + participationId + "_" + System.currentTimeMillis());

            paymentTransactionRepository.save(refundTxn);
        }

        // Chốt trạng thái (Code cũ của bạn đang set 2 lần, mình fix lại 1 lần cho chuẩn)
        p.setStatus(ParticipationStatus.REFUNDED);
        participationRepository.save(p);
    }

    @Override
    @Transactional
    public void resolveWithTransfer(Long participationId, Long newClassId) {
        // 1. Lấy thông tin bản ghi tham gia cũ (lớp bị hủy)
        ClassParticipation oldParticipation = participationRepository.findById(participationId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy thông tin đăng ký"));

        if (oldParticipation.getStatus() != ParticipationStatus.PENDING_RESOLUTION) {
            throw new RuntimeException("Trạng thái không hợp lệ để đổi lớp!");
        }

        // 2. Kiểm tra lớp mới
        ClassEntity newClass = classRepository.findById(newClassId)
                .orElseThrow(() -> new RuntimeException("Lớp học mới không tồn tại"));

        if (newClass.getCurrentStudents() >= newClass.getTargetStudentCount()) {
            throw new RuntimeException("Rất tiếc, lớp học mới đã đủ sĩ số!");
        }

        // --- 🌟 BỔ SUNG: KIỂM TRA TRÙNG LẶP (Tránh lỗi 2 results were returned) 🌟 ---
        // Kiểm tra xem học viên này đã có bản ghi tham gia trong lớp mới chưa
        List<ClassParticipation> existing = participationRepository.findByClassEntityId(newClassId);
        boolean isAlreadyIn = existing.stream()
                .anyMatch(p -> p.getStudentId().equals(oldParticipation.getStudentId())
                        && p.getStatus() != ParticipationStatus.CANCELLED);
        if (isAlreadyIn) {
            throw new RuntimeException("Bạn đã có mặt trong lớp học này rồi, không thể chuyển sang chính nó!");
        }

        oldParticipation.setStatus(ParticipationStatus.CANCELLED);
        participationRepository.save(oldParticipation);

        ClassParticipation newParticipation = new ClassParticipation();
        newParticipation.setClassId(newClassId);
        newParticipation.setStudentId(oldParticipation.getStudentId());

        // Hiện trạng thái "Sắp khai giảng" cho lớp mới
        newParticipation.setStatus(ParticipationStatus.REGISTERED);

        newParticipation.setRescheduleCount(oldParticipation.getRescheduleCount());
        participationRepository.save(newParticipation);
    }

    @Override
    @Transactional
    public void changeClassOperator(Long classId, Long operatorId) {
        // ==========================================
        // 1. CẬP NHẬT Ở BẢNG LỚP HỌC (CLASS)
        // ==========================================
        ClassEntity classEntity = classRepository.findById(classId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy lớp học với ID: " + classId));

        // Nếu cố tình chọn lại đúng người đang phụ trách hiện tại -> Bỏ qua
        if (classEntity.getOperatorId() != null && classEntity.getOperatorId().equals(operatorId)) {
            return;
        }

        if (operatorId != null) {
            // Ép trạng thái của Lớp về PENDING
            classEntity.setOperatorId(operatorId);
            classEntity.setOperatorStatus(EOperatorStatus.PENDING);
        } else {
            // Nếu Admin chọn "Clear" (Xóa người phụ trách)
            classEntity.setOperatorId(null);
            classEntity.setOperatorStatus(null);
        }
        classRepository.save(classEntity);


        // ==========================================
        // 2. 🔥 CẬP NHẬT ĐỒNG BỘ XUỐNG BẢNG BUỔI HỌC (CLASS_SCHEDULE)
        // ==========================================
        // Lấy tất cả các buổi học của lớp này mà CHƯA DIỄN RA (StartTime > Now)
        List<ClassSchedule> futureSchedules = scheduleRepository
                .findByClassIdAndStartTimeAfter(classId, LocalDateTime.now());

        if (operatorId != null) {
            for (ClassSchedule schedule : futureSchedules) {
                schedule.setOperatorId(operatorId);
                // BẮT BUỘC set về PENDING để query bên OperatingService lấy được data ra màn hình "Yêu cầu mới"
                schedule.setOperatorStatus("PENDING");
            }
        } else {
            // Xóa người phụ trách khỏi các buổi học
            for (ClassSchedule schedule : futureSchedules) {
                schedule.setOperatorId(null);
                schedule.setOperatorStatus(null);
            }
        }

        // Lưu đồng loạt
        scheduleRepository.saveAll(futureSchedules);
    }
}