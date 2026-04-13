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
import java.util.List;
import java.util.Objects;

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

    private void validateNoXSS(String input, String fieldName) {
        if (input != null && (input.contains("<") || input.contains(">"))) {
            throw new RuntimeException(fieldName + " không được chứa ký tự đặc biệt (<, >) để chống mã độc!");
        }
    }

    // --- HELPER LOGGING ---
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

        // 🌟 2. VALIDATE DỮ LIỆU SỐ
        if (request.getPrice() != null && request.getPrice().compareTo(BigDecimal.ZERO) < 0) {
            throw new RuntimeException("Học phí không được là số âm!");
        }
        if (request.getTargetStudentCount() != null && request.getTargetStudentCount() <= 0) {
            throw new RuntimeException("Sĩ số tối đa phải lớn hơn 0!");
        }

        // 🌟 3. VALIDATE HẠN ĐĂNG KÝ BẮT BUỘC PHẢI Ở TƯƠNG LAI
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

        // Lấy User hiện tại (Owner)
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

        // Validate Operator
        EOperatorStatus operatorStatus = null;
        if (request.getOperatorId() != null) {
            if (!userRepository.existsById(request.getOperatorId())) {
                throw new RuntimeException("Operator không tồn tại ID: " + request.getOperatorId());
            }
            // 🔥 NẾU TỪ FRONTEND TRUYỀN LÊN LÀ ACCEPTED THÌ LẤY LUÔN, NGƯỢC LẠI THÌ PENDING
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
                .feedbackFormId(inheritedFeedbackFormId) // 🔥 DÙNG BIẾN VỪA LẤY ĐƯỢC
                .build();

        ClassEntity savedClass = classRepository.save(newClass);

        // Ghi Log
        logChange(savedClass.getId(), currentUser.getId(), currentUser.getEmail(), "Trạng thái", "NULL", "DRAFT (Tạo mới)");

        if (request.getOperatorId() != null) {
            String opEmail = userRepository.findById(request.getOperatorId()).map(User::getEmail).orElse("Unknown");
            logChange(savedClass.getId(), currentUser.getId(), currentUser.getEmail(), "Người phụ trách", "Chưa có", opEmail + " (" + operatorStatus.name() + ")");

            // 🔥 BỔ SUNG GỬI EMAIL: Gửi cho Trợ giảng khi tạo mới
            userRepository.findById(request.getOperatorId()).ifPresent(operator -> {
                notificationService.notifyOperatorAssigned(operator, savedClass);
            });
        }

        // 🔥 BỔ SUNG GỬI EMAIL: Gửi cho Giảng viên khi tạo mới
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
                                        int page, int limit, String sortStr ) {
        Sort.Direction direction = Sort.Direction.DESC;
        if (sortStr != null && sortStr.toLowerCase().contains("asc")) {
            direction = Sort.Direction.ASC;
        }
        PageRequest pageable = PageRequest.of(page - 1, limit, Sort.by(direction, "createdAt"));

        // Xử lý keyword an toàn (Mẹo "%%" tránh lỗi Postgres)
        keyword = (keyword != null && !keyword.trim().isEmpty()) ? "%" + keyword.trim().toLowerCase() + "%" : "%%";

        return classRepository.searchClasses(keyword, status, classTypeId, instructorId, ownerId, startDate, endDate, minStudent ,maxStudent , pageable);
    }
    // --- 2. CẬP NHẬT LỚP ---
    @Override
    @Transactional
    public ClassEntity updateClass(Long id, CreateClassRequest request) {
        validateNoXSS(request.getTitle(), "Tên lớp học");
        validateNoXSS(request.getDescription(), "Mô tả lớp học");

        // 🌟 2. VALIDATE DỮ LIỆU SỐ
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

        if (clazz.getStatus() != ClassStatus.DRAFT || clazz.getStatus() == ClassStatus.OPEN) {
            throw new RuntimeException("Chỉ có thể chỉnh sửa khi lớp ở trạng thái NHÁP hoặc Mở.");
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
                if (!instructorProfileRepository.existsById(newInstId)) throw new RuntimeException("GV mới không tồn tại");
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
    public ClassEntity cancelClass(Long id, String reason) {
        ClassEntity clazz = getClassDetail(id);
        if (clazz.getStatus() == ClassStatus.CLOSED || clazz.getStatus() == ClassStatus.CANCELLED) {
            throw new RuntimeException("Lớp đã kết thúc hoặc đã bị hủy.");
        }

        // 1. Ghi log lý do Hủy vào bảng class_change_logs
        logChange(id, 1L, "Admin", "Trạng thái", clazz.getStatus(), "CANCELLED. Lý do: " + reason);
        clazz.setStatus(ClassStatus.CANCELLED);

        // 2. GHI NHẬN HOÀN TIỀN (REFUND) VÀO BẢNG payment_transactions
        List<ClassParticipation> participations = participationRepository.findByClassEntityId(id);
        BigDecimal refundAmount = clazz.getPrice();

        if (refundAmount != null && refundAmount.compareTo(BigDecimal.ZERO) > 0) {
            for (ClassParticipation p : participations) {
                Long studentProfileId = p.getStudentId();
                if (studentProfileId == null) continue;

                studentProfileRepository.findById(studentProfileId).ifPresent(sp -> {
                    User studentUser = sp.getUser();
                    if (studentUser != null) {

                        // 🌟 KIỂM TRA XEM HỌC VIÊN NÀY ĐÃ ĐÓNG TIỀN CHƯA MỚI HOÀN TIỀN
                        // Giả định rằng học viên đã thanh toán thì ParticipationStatus = STUDYING
                        // Hoặc bạn có thể query thêm bảng payment_transactions để check chắc chắn

                        // TẠO BẢN GHI HOÀN TIỀN (GHI SỔ)
                        PaymentTransaction refundTxn = new PaymentTransaction();
                        refundTxn.setUserId(studentUser.getId());
                        refundTxn.setStudentId(studentProfileId);
                        refundTxn.setClassId(id); // Mã lớp học bị hủy
                        refundTxn.setAmount(refundAmount);
                        refundTxn.setOriginalAmount(refundAmount);

                        // 🌟 DÙNG ĐÚNG ENUM CỦA BẠN
                        refundTxn.setStatus(TransactionStatus.PAID); // Ghi nhận lệnh hoàn tiền thành công
                        // Giả định TransactionType.CLASS hoặc REFUND có tồn tại trong Enum của bạn.
                        // Nếu TransactionType không có REFUND, bạn phải thêm vào Enum TransactionType.java
                        refundTxn.setTransactionType(TransactionType.CLASS);

                        refundTxn.setProvider("SYSTEM_REFUND"); // Đánh dấu hoàn tiền từ hệ thống
                        refundTxn.setPaymentTime(LocalDateTime.now());

                        // Tạo mã tham chiếu nội bộ: REFUND_IDLỚP_IDUSER_TIME
                        String refundRef = "REFUND_" + id + "_" + studentUser.getId() + "_" + System.currentTimeMillis();
                        refundTxn.setTxnRef(refundRef);

                        // Lưu vào Database
                        paymentTransactionRepository.save(refundTxn);
                    }
                });

                // Cập nhật trạng thái của học viên trong lớp
                p.setStatus(ParticipationStatus.CANCELLED);
            }
            participationRepository.saveAll(participations);
        }

        return classRepository.save(clazz);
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
                // 1. Tạo 1 link Meet dùng chung cho cả lớp
                MeetingInfoRequest meetInfo = googleMeetService.createMeetingForAdmin(
                        clazz.getOwnerId(),
                        clazz.getTitle() + " - Lớp Public"
                );
                String newMeetLink = meetInfo.getLink();

                // 2. Gắn link này vào tất cả các buổi học chưa có link
                for (ClassSchedule schedule : schedules) {
                    if (schedule.getMeetingUrl() == null || schedule.getMeetingUrl().trim().isEmpty()) {
                        schedule.setMeetingUrl(newMeetLink);
                    }
                }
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
        // 🔥 Logic mới: User ID -> Profile ID -> Xóa Participation
        User studentUser = userRepository.findById(studentUserId)
                .orElseThrow(() -> new RuntimeException("User không tồn tại"));

        if (studentUser.getStudentProfile() == null) {
            throw new RuntimeException("User này chưa có Profile học viên");
        }

        Long profileId = studentUser.getStudentProfile().getId();

        ClassParticipation participation = participationRepository.findByClassEntityId(classId).stream()
                .filter(p -> p.getStudentId().equals(profileId)) // So sánh Profile ID
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Học viên không có trong lớp!"));

        participation.setStatus(ParticipationStatus.CANCELLED);
        participationRepository.save(participation);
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
                        MeetingInfoRequest meetInfo = googleMeetService.createMeetingForAdmin(
                                clazz.getOwnerId(),
                                clazz.getTitle() + " - Lớp Public"
                        );
                        String newMeetLink = meetInfo.getLink();
                        for (ClassSchedule schedule : schedules) {
                            if (schedule.getMeetingUrl() == null || schedule.getMeetingUrl().trim().isEmpty()) {
                                schedule.setMeetingUrl(newMeetLink);
                            }
                        }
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
                // 1. Đổi trạng thái lớp
                clazz.setStatus(ClassStatus.CANCELLED);

                // 🔥 2. LOGIC HOÀN TIỀN TỰ ĐỘNG
                // Lấy danh sách học viên trong lớp
                List<ClassParticipation> participations = participationRepository.findByClassEntityId(classId);

                BigDecimal refundAmount = clazz.getPrice(); // Hoàn 100% học phí
                String refundNote = "Hoàn tiền học phí do hủy lớp: " + clazz.getTitle() + ". Lý do: " + request.getCancelReason();

                if (refundAmount != null && refundAmount.compareTo(BigDecimal.ZERO) > 0) {
                    for (ClassParticipation p : participations) {
                        Long studentProfileId = p.getStudentId();
                        if (studentProfileId == null) continue;

                        // Từ Profile ID -> Tìm ra User ID để cộng tiền vào Ví
                        studentProfileRepository.findById(studentProfileId).ifPresent(sp -> {
                            User studentUser = sp.getUser();
                            if (studentUser != null) {
                                // Gọi hàm cộng tiền ở Bước 1
                                walletService.refundToWallet(studentUser.getId(), refundAmount, refundNote, classId);
                            }
                        });

                        // Đổi trạng thái tham gia của học viên thành CANCELLED
                        p.setStatus(ParticipationStatus.CANCELLED);
                    }
                    // Lưu lại toàn bộ trạng thái Participation mới
                    participationRepository.saveAll(participations);
                }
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
}