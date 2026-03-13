package org.example.goalinproject.class_service_management.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.auth.security.SecurityUtils;
import org.example.goalinproject.class_service_management.dto.request.CreateClassRequest;
import org.example.goalinproject.class_service_management.dto.request.HandlePendingClassRequest;
import org.example.goalinproject.class_service_management.enums.EOperatorStatus;
import org.example.goalinproject.class_service_management.service.ClassLifecycleService;
import org.example.goalinproject.class_service_management.service.NotificationService;
import org.example.goalinproject.enrollment.enums.ClassStatus;
import org.example.goalinproject.enrollment.enums.ParticipationStatus;
import org.example.goalinproject.entity.*;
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

    private final ClassRepository classRepository;
    private final ClassParticipationRepository participationRepository;
    private final ClassScheduleRepository scheduleRepository;
    private final InstructorProfileRepository instructorProfileRepository;
    private final ClassChangeLogRepository logRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    private static final Logger logger = LoggerFactory.getLogger(ClassLifecycleServiceImpl.class);
    private final FeedbackFormRepository feedbackFormRepository;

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
        // Validate Giảng viên (Chỉ check tồn tại, không get Object để set)
        if (request.getInstructorId() != null) {
            if (!instructorProfileRepository.existsById(request.getInstructorId())) {
                throw new RuntimeException("Giảng viên không tồn tại ID: " + request.getInstructorId());
            }
        }

        // Lấy User hiện tại (Owner)
        String currentEmail = SecurityUtils.getCurrentUserEmail();
        User currentUser = userRepository.findByEmail(currentEmail)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng hiện tại"));

        // Validate Operator
        EOperatorStatus operatorStatus = null;
        if (request.getOperatorId() != null) {
            if (!userRepository.existsById(request.getOperatorId())) {
                throw new RuntimeException("Operator không tồn tại ID: " + request.getOperatorId());
            }
            operatorStatus = EOperatorStatus.PENDING;
        }

        // 🔥 THAY ĐỔI: Set ID trực tiếp
        ClassEntity newClass = ClassEntity.builder()
                .title(request.getTitle())
                .ownerId(currentUser.getId())          // ✅ Set ID
                .operatorId(request.getOperatorId())   // ✅ Set ID
                .operatorStatus(operatorStatus)
                .serviceId(request.getServiceId())
                .price(request.getPrice())
                .targetStudentCount(request.getTargetStudentCount())
                .instructorId(request.getInstructorId()) // ✅ Set ID
                .description(request.getDescription())
                .registrationDeadline(request.getRegistrationDeadline())
                .requiresPaymentBeforeConfirm(request.getRequiresPaymentBeforeConfirm())
                .status(ClassStatus.DRAFT)
                .feedbackFormId(request.getFeedbackFormId())
                .build();

        ClassEntity savedClass = classRepository.save(newClass);

        // Ghi Log
        logChange(savedClass.getId(), currentUser.getId(), currentUser.getEmail(), "Trạng thái", "NULL", "DRAFT (Tạo mới)");

        if (request.getOperatorId() != null) {
            // Muốn log tên Operator thì phải query thêm 1 cái (chấp nhận tốn 1 query để log đẹp)
            String opEmail = userRepository.findById(request.getOperatorId()).map(User::getEmail).orElse("Unknown");
            logChange(savedClass.getId(), currentUser.getId(), currentUser.getEmail(), "Người phụ trách", "Chưa có", opEmail + " (PENDING)");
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
        clazz.setStatus(ClassStatus.OPEN);
        return classRepository.save(clazz);
    }

    @Override
    public Page<ClassEntity> getClasses(String keyword, ClassStatus status, int page, int limit) {
        PageRequest pageable = PageRequest.of(page - 1, limit, Sort.by("createdAt").descending());
        return classRepository.searchClasses(keyword, status, pageable);
    }
    // --- 2. CẬP NHẬT LỚP ---
    @Override
    @Transactional
    public ClassEntity updateClass(Long id, CreateClassRequest request) {
        ClassEntity clazz = getClassDetail(id);

        if (clazz.getStatus() != ClassStatus.DRAFT) {
            throw new RuntimeException("Chỉ có thể chỉnh sửa khi lớp ở trạng thái NHÁP (DRAFT).");
        }

        // Lấy thông tin người sửa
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


        // --- 🔥 LOGIC UPDATE GIẢNG VIÊN (DÙNG ID) ---
        Long oldInstId = clazz.getInstructorId();
        Long newInstId = request.getInstructorId();

        if (!Objects.equals(oldInstId, newInstId)) {
            // Query lấy tên để log cho đẹp
            String oldName = "Chưa có";
            if (oldInstId != null) {
                oldName = instructorProfileRepository.findById(oldInstId)
                        .map(InstructorProfile::getFullName).orElse("ID: " + oldInstId);
            }

            String newName = "Đã gỡ GV";
            if (newInstId != null) {
                if (!instructorProfileRepository.existsById(newInstId)) throw new RuntimeException("GV mới không tồn tại");
                newName = instructorProfileRepository.findById(newInstId)
                        .map(InstructorProfile::getFullName).orElse("ID: " + newInstId);
            }

            logChange(id, editorId, editorName, "Giảng viên", oldName, newName);
            clazz.setInstructorId(newInstId); // ✅ Update ID
        }

        // --- 🔥 LOGIC UPDATE OPERATOR (DÙNG ID) ---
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
                clazz.setOperatorId(newOpId);      // ✅ Update ID
                clazz.setOperatorStatus(EOperatorStatus.PENDING);
                newName = newOp.getEmail() + " (PENDING)";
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
    public ClassEntity cancelClass(Long id, String reason) {
        ClassEntity clazz = getClassDetail(id);
        if (clazz.getStatus() == ClassStatus.CLOSED || clazz.getStatus() == ClassStatus.CANCELLED) {
            throw new RuntimeException("Lớp đã kết thúc/hủy.");
        }
        logChange(id, 1L, "Admin", "Trạng thái", clazz.getStatus(), "CANCELLED");
        clazz.setStatus(ClassStatus.CANCELLED);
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
    public ClassEntity confirmClass(Long id) {
        ClassEntity clazz = getClassDetail(id);
        if (clazz.getStatus() != ClassStatus.OPEN) throw new RuntimeException("Phải MỞ lớp trước khi chốt.");

        // 🔥 CHECK OPERATOR BẰNG ID
        if (clazz.getOperatorId() == null) {
            throw new RuntimeException("Lớp chưa có Operator!");
        }
        if (clazz.getOperatorStatus() != EOperatorStatus.ACCEPTED) {
            throw new RuntimeException("Operator chưa Accept lớp này.");
        }

        logChange(id, 1L, "System", "Trạng thái", clazz.getStatus(), "CONFIRMED");
        clazz.setStatus(ClassStatus.CONFIRMED);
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
        logger.info("Class ID: {}", classId);
        logger.info("Action Request: {}", request.getAction());
        logger.info("New Deadline Request: {}", request.getNewDeadline());

        ClassEntity clazz = getClassDetail(classId);
        if (clazz.getStatus() != ClassStatus.PENDING_DECISION)
            throw new RuntimeException("Lớp không phải Pending Decision");

        switch (request.getAction().toUpperCase()) {
            case "FORCE_OPEN" -> clazz.setStatus(ClassStatus.CONFIRMED);
            case "EXTEND" -> {
                logger.info("Logic EXTEND: Setting deadline from {} to {}",
                        clazz.getRegistrationDeadline(), request.getNewDeadline());
                clazz.setRegistrationDeadline(request.getNewDeadline());
                clazz.setStatus(ClassStatus.OPEN);
            }
            case "CANCEL" -> clazz.setStatus(ClassStatus.CANCELLED);
        }

        // 🔥 Ép lưu xuống DB ngay lập tức
        ClassEntity savedClass = classRepository.saveAndFlush(clazz);

        logger.info("Saved Class Info - ID: {}, Status: {}, Deadline: {}",
                savedClass.getId(), savedClass.getStatus(), savedClass.getRegistrationDeadline());

        // Gọi thông báo
        logger.info("Calling notificationService.notifyStudentsClassDecision...");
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