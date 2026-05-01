package org.example.goalinproject.workshop_management.service.impl;

import com.google.api.client.util.Value;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.auth.security.SecurityUtils;
import org.example.goalinproject.class_service_management.enums.EOperatorStatus;
import org.example.goalinproject.class_service_management.service.ScheduleValidationService;
import org.example.goalinproject.common.gg_meet.GoogleMeetService;
import org.example.goalinproject.common.notification.enums.NotificationChannel;
import org.example.goalinproject.common.notification.enums.NotificationType;
import org.example.goalinproject.common.notification.payload.NotificationPayloads;
import org.example.goalinproject.common.notification.service.NotificationFacadeService;
import org.example.goalinproject.enrollment.enums.ClassStatus;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.profiles_roles.dto.response.InstructorDashboardResponse;
import org.example.goalinproject.repository.*;
import org.example.goalinproject.workshop_management.dto.request.WorkshopClassUpdateRequest;
import org.example.goalinproject.workshop_management.dto.request.WorkshopContentRequest;
import org.example.goalinproject.workshop_management.dto.request.WorkshopProposalRequest;
import org.example.goalinproject.workshop_management.dto.request.WorkshopRuleRequest;
import org.example.goalinproject.workshop_management.dto.response.UserSearchResponse;
import org.example.goalinproject.workshop_management.dto.response.WorkshopProposalResponse;
import org.example.goalinproject.workshop_management.dto.response.WorkshopResponse;
import org.example.goalinproject.workshop_management.enums.WorkshopProposalStatus;
import org.example.goalinproject.workshop_management.service.WorkshopService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Collections;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class WorkshopServiceImpl implements WorkshopService {
    private final ScheduleValidationService scheduleValidator;
    private final ServiceRepository serviceRepo;
    private final WorkshopProposalRepository proposalRepo;
    private final ClassRepository classRepo;
    private final UserRepository userRepo;
    private final ClassParticipationRepository registrationRepo;
    private final InstructorProfileRepository instructorProfileRepo;
    private final FeedbackFormRepository feedbackFormRepository;
    private final StudentProfileRepository studentProfileRepo;
    private final ClassScheduleRepository classScheduleRepo;
    private final GoogleMeetService googleMeetService;
    private final NotificationFacadeService notificationFacadeService;
    private final FeedbackResponseRepository feedbackResponseRepository;
    private final CoachingSessionRepository coachingSessionRepository;

    @Value("${app.frontend.url:http://localhost:5173}")
    private String frontendUrl;

    private User getCurrentUser() {
        String email = SecurityUtils.getCurrentUserLogin();
        return userRepo.findByEmail(email).orElseThrow(() -> new RuntimeException("User not found"));
    }

    private void validateNoXSS(String input, String fieldName) {
        if (input != null && (input.contains("<") || input.contains(">"))) {
            throw new RuntimeException(fieldName + " không được chứa ký tự đặc biệt (<, >) để chống mã độc!");
        }
    }

    // --- PHẦN 1: USER / INSTRUCTOR ---

    @Override
    public List<User> getAllInstructors() {
        // Lấy tất cả user và lọc ra những người có Role là INSTRUCTOR
        return userRepo.findAll().stream()
                .filter(u -> u.getRoles().stream().anyMatch(r -> r.getName().equals("INSTRUCTOR")))
                .collect(Collectors.toList());
    }

    @Override
    public WorkshopProposal createProposal(WorkshopProposalRequest req) {
        validateNoXSS(req.getTopic(), "Chủ đề Workshop");
        validateNoXSS(req.getDescription(), "Mô tả Workshop");
        User user = getCurrentUser();
        instructorProfileRepo.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Bạn chưa đăng ký hồ sơ giảng viên!"));

        WorkshopProposal proposal = new WorkshopProposal();

        Long instructorIdToSave = req.getInstructorId() != null ? req.getInstructorId() : user.getId();
        proposal.setInstructorId(instructorIdToSave);
        proposal.setTopic(req.getTopic());
        proposal.setDescription(req.getDescription());
        proposal.setThumbnailUrl(req.getThumbnailUrl());
        proposal.setMaterialsUrl(req.getMaterialsUrl());
        proposal.setOutline(req.getContentDetail());
        proposal.setStatus(WorkshopProposalStatus.DRAFT);
        proposal.setCreatedAt(LocalDateTime.now());
        proposal.setClassTypeId(3L);
        if (req.getFeedbackFormId() != null) {
            boolean exists = feedbackFormRepository.existsById(req.getFeedbackFormId());
            if (!exists) throw new RuntimeException("Mẫu Feedback không tồn tại");
            proposal.setFeedbackFormId(req.getFeedbackFormId());
        }

        return proposalRepo.save(proposal);
    }

    @Override
    public WorkshopProposal updateContent(Long id, WorkshopContentRequest req) {
        WorkshopProposal proposal = proposalRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Not found"));

        User currentUser = getCurrentUser();
        if (!proposal.getInstructorId().equals(currentUser.getId())) {
            throw new RuntimeException("Bạn không có quyền chỉnh sửa đề xuất của người khác!");
        }
        if (req.getContentDetail() != null) proposal.setOutline(req.getContentDetail());
        if (req.getThumbnailUrl() != null) proposal.setThumbnailUrl(req.getThumbnailUrl());
        if (req.getMaterialsUrl() != null) proposal.setMaterialsUrl(req.getMaterialsUrl());
        if (req.getFeedbackFormId() != null) {
            proposal.setFeedbackFormId(req.getFeedbackFormId());
        }
        proposal.setUpdatedAt(LocalDateTime.now());
        return proposalRepo.save(proposal);
    }

    @Override
    public WorkshopProposal updateProposal(Long id, WorkshopProposalRequest req) {
        WorkshopProposal proposal = proposalRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Not found"));

        User currentUser = getCurrentUser();
        if (!proposal.getInstructorId().equals(currentUser.getId())) {
            throw new RuntimeException("Bạn không có quyền chỉnh sửa đề xuất của người khác!");
        }
        if (proposal.getStatus() != WorkshopProposalStatus.DRAFT &&
                proposal.getStatus() != WorkshopProposalStatus.REJECTED) {
            throw new RuntimeException("Không thể chỉnh sửa đề xuất đã được duyệt hoặc đang chờ duyệt.");
        }

        if (req.getContentDetail() != null) proposal.setOutline(req.getContentDetail());
        if (req.getThumbnailUrl() != null) proposal.setThumbnailUrl(req.getThumbnailUrl());
        if (req.getMaterialsUrl() != null) proposal.setMaterialsUrl(req.getMaterialsUrl());

        proposal.setTopic(req.getTopic());
        proposal.setDescription(req.getDescription());

        if (req.getFeedbackFormId() != null) {
            proposal.setFeedbackFormId(req.getFeedbackFormId());
        }

        proposal.setUpdatedAt(LocalDateTime.now());
        return proposalRepo.save(proposal);
    }

    @Override
    public List<WorkshopProposalResponse> getMyProposals() {
        User user = getCurrentUser();
        List<WorkshopProposal> entities = proposalRepo.findByInstructorId(user.getId());

        if (entities == null || entities.isEmpty()) {
            return Collections.emptyList();
        }

        return entities.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    // --- PHẦN 2: ADMIN - QUẢN LÝ ĐỀ XUẤT ---

    @Override
    public List<WorkshopProposalResponse> getAllProposals() {
        List<WorkshopProposal> entities = proposalRepo.findAll();
        return entities.stream()
                .filter(e -> e.getStatus() != WorkshopProposalStatus.DRAFT)
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private WorkshopProposalResponse mapToResponse(WorkshopProposal e) {
        String instructorName = "Chưa cập nhật";
        if (e.getInstructorId() != null) {
            User instructor = userRepo.findById(e.getInstructorId()).orElse(null);
            if (instructor != null) {
                instructorName = instructor.getFullName();
            }
        }

        LocalDateTime startDateObj = null;
        LocalDateTime endDateObj = null;
        String meetingUrlStr = null;
        Double duration = 0.0;
        Boolean isConfirmed = false;
        Boolean isAdminCreated = false;
        String displayStatus = e.getStatus() != null ? e.getStatus().name() : null;
        String zaloLink = null;
        Integer maxPart = null;
        List<Integer> grades = null;
        String ctaLink = null;

        if (e.getApprovedClassId() != null) {
            ClassEntity clazz = classRepo.findById(e.getApprovedClassId()).orElse(null);
            if (clazz != null) {
                WorkshopRules rules = clazz.getWorkshopRules();
                if (rules != null) {
                    zaloLink = rules.getZaloGroupLink();
                    maxPart = rules.getMaxParticipants();
                    grades = rules.getTargetStudentGrades();
                    ctaLink = rules.getConversionCtaLink();
                }
                if (clazz.getConfirmedBy() != null) {
                    isConfirmed = true;
                }

                if (clazz.getServiceId() != null) {
                    isAdminCreated = serviceRepo.findById(clazz.getServiceId())
                            .map(s -> s.getCode() != null && s.getCode().startsWith("WS-ADMIN"))
                            .orElse(false);
                }

                ClassSchedule schedule = classScheduleRepo.findFirstByClassIdOrderByStartTimeAsc(clazz.getId()).orElse(null);
                if (schedule != null && schedule.getStartTime() != null && schedule.getEndTime() != null) {
                    startDateObj = schedule.getStartTime();
                    endDateObj = schedule.getEndTime();
                    meetingUrlStr = schedule.getMeetingUrl();

                    long minutes = java.time.Duration.between(schedule.getStartTime(), schedule.getEndTime()).toMinutes();
                    duration = Math.round((minutes / 60.0) * 10.0) / 10.0;
                }
                if (e.getStatus() == WorkshopProposalStatus.APPROVED && clazz.getStatus() != null) {
                    String clsStatus = clazz.getStatus().name();
                    if ("OPEN".equals(clsStatus) && schedule != null && schedule.getStartTime() != null) {
                        LocalDateTime now = LocalDateTime.now();
                        LocalDateTime start = schedule.getStartTime();
                        LocalDateTime end = schedule.getEndTime();

                        if (now.isAfter(start) && (end == null || now.isBefore(end))) {
                            clsStatus = "IN_PROGRESS";
                        } else if (end != null && now.isAfter(end)) {
                            clsStatus = "COMPLETED";
                        }
                    }
                    if (!"DRAFT".equals(clsStatus)) {
                        displayStatus = clsStatus;
                    }
                }
            }
        }

        String feedbackFormName = null;
        if (e.getFeedbackFormId() != null) {
            feedbackFormName = feedbackFormRepository.findById(e.getFeedbackFormId())
                    .map(FeedbackForm::getName)
                    .orElse(null);
        }

        return WorkshopProposalResponse.builder()
                .id(e.getId())
                .topic(e.getTopic())
                .description(e.getDescription())
                .status(displayStatus)
                .createdAt(e.getCreatedAt())
                .thumbnailUrl(e.getThumbnailUrl())
                .materialsUrl(e.getMaterialsUrl())
                .zaloGroupLink(zaloLink)
                .maxParticipants(maxPart)
                .targetStudentGrades(grades)
                .conversionCtaLink(ctaLink)
                .outline(e.getOutline())
                .approvedClassId(e.getApprovedClassId())
                .instructorId(e.getInstructorId())
                .instructorName(instructorName)
                .rejectionReason(e.getRejectionReason())
                .feedbackFormId(e.getFeedbackFormId())
                .feedbackFormName(feedbackFormName)
                .startDate(startDateObj)
                .endDate(endDateObj)
                .meetingUrl(meetingUrlStr)
                .duration(duration)
                .isInstructorConfirmed(isConfirmed)
                .isAdminCreated(isAdminCreated)
                .build();
    }

    @Override
    public WorkshopProposal getProposalDetail(Long id) {
        return proposalRepo.findById(id).orElseThrow(() -> new RuntimeException("Not found"));
    }

    @Override
    @Transactional
    public WorkshopProposal approveProposal(Long id) {
        WorkshopProposal proposal = proposalRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Not found"));
        proposal.setStatus(WorkshopProposalStatus.APPROVED);

        ServiceEntity service = new ServiceEntity();
        service.setName(proposal.getTopic());
        service.setDescription(proposal.getDescription());
        service.setCode("WS-" + System.currentTimeMillis());
        service.setClassTypeId(proposal.getClassTypeId());
        service.setDefaultPrice(BigDecimal.ZERO);
        service.setTargetStudentCount(50);
        service.setMinStudentCount(1);
        service.setIsPublic(false);
        service.setIsActive(true);
        service.setCreatedAt(LocalDateTime.now());
        service.setImages(proposal.getThumbnailUrl() != null ? Collections.singletonList(proposal.getThumbnailUrl()) : Collections.emptyList());
        service.setFeedbackFormId(proposal.getFeedbackFormId());

        ServiceEntity savedService = serviceRepo.save(service);

        ClassEntity clazz = new ClassEntity();
        clazz.setTitle(proposal.getTopic());
        clazz.setDescription(proposal.getDescription());
        clazz.setThumbnail(proposal.getThumbnailUrl());
        clazz.setStatus(ClassStatus.DRAFT);
        clazz.setCreatedAt(LocalDateTime.now());
        clazz.setWorkshopProposalId(proposal.getId());
        clazz.setClassTypeId(proposal.getClassTypeId());
        clazz.setFeedbackFormId(proposal.getFeedbackFormId());
        clazz.setServiceId(savedService.getId());

        ClassEntity savedClass = classRepo.save(clazz);

        ClassSchedule schedule = new ClassSchedule();
        schedule.setClassId(savedClass.getId());
        schedule.setIsCustomMeetingLink(false);
        classScheduleRepo.save(schedule);
        proposal.setApprovedClassId(savedClass.getId());
        if (proposal.getInstructorId() != null) {
            InstructorProfile profile = instructorProfileRepo.findByUserId(proposal.getInstructorId())
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy hồ sơ Giảng viên cho User ID này!"));

            clazz.setInstructorId(profile.getId());
            schedule.setInstructorId(profile.getId());
        }
        WorkshopProposal savedProposal = proposalRepo.save(proposal);

        try {
            if (proposal.getInstructorId() != null) {
                User instructor = userRepo.findById(proposal.getInstructorId()).orElse(null);
                if (instructor != null) {
                    String targetUrl = frontendUrl + "/instructor/workshops/proposals";

                    NotificationPayloads.ClassStatusPayload payload = new NotificationPayloads.ClassStatusPayload(
                            instructor.getFullName(),
                            proposal.getTopic(),
                            "Đề xuất Workshop của bạn đã được Admin phê duyệt thành công! Vui lòng chờ Admin cấu hình thời gian và xác nhận lịch dạy.",
                            targetUrl
                    );

                    notificationFacadeService.sendNotification(
                            instructor.getId(),
                            "✅ Đề xuất Workshop đã được duyệt",
                            "Workshop '" + proposal.getTopic() + "' đã được Admin phê duyệt.",
                            targetUrl,
                            NotificationType.WORKSHOP_INSTRUCTOR_RESULT,
                            NotificationChannel.WEB_AND_EMAIL,
                            payload
                    );
                }
            }
        } catch (Exception e) {
            log.error("Lỗi khi gửi thông báo duyệt Workshop cho Giảng viên", e);
        }
        return savedProposal;
    }

    @Override
    public WorkshopProposal rejectProposal(Long id, String reason) {
        WorkshopProposal proposal = getProposalDetail(id);
        proposal.setStatus(WorkshopProposalStatus.REJECTED);
        proposal.setRejectionReason(reason);
        WorkshopProposal savedProposal = proposalRepo.save(proposal);

        // --- GỬI THÔNG BÁO CHO GIẢNG VIÊN (TỪ CHỐI) ---
        try {
            if (proposal.getInstructorId() != null) {
                User instructor = userRepo.findById(proposal.getInstructorId()).orElse(null);
                if (instructor != null) {
                    String targetUrl = frontendUrl + "/instructor/workshops/proposals";

                    // 🌟 CHUẨN PAYLOAD
                    NotificationPayloads.ClassStatusPayload payload = new NotificationPayloads.ClassStatusPayload(
                            instructor.getFullName(),
                            proposal.getTopic(),
                            "Đề xuất Workshop của bạn chưa đạt yêu cầu. Lý do từ Admin: " + reason + ". Vui lòng vào hệ thống chỉnh sửa và gửi lại.",
                            targetUrl
                    );

                    notificationFacadeService.sendNotification(
                            instructor.getId(),
                            "❌ Đề xuất Workshop cần chỉnh sửa",
                            "Workshop '" + proposal.getTopic() + "' bị từ chối. Lý do: " + reason,
                            targetUrl,
                            NotificationType.WORKSHOP_INSTRUCTOR_RESULT, // 🔥 ĐÃ ĐỔI ENUM
                            NotificationChannel.WEB_AND_EMAIL,
                            payload // 🔥 ĐÃ SỬA
                    );
                }
            }
        } catch (Exception e) {
            log.error("Lỗi khi gửi thông báo từ chối Workshop cho Giảng viên", e);
        }
        return savedProposal;
    }

    @Override
    public List<WorkshopResponse> getAllWorkshops() {
        List<ClassEntity> entities = classRepo.findAll();

        return entities.stream().map(e -> {
            ClassSchedule schedule = classScheduleRepo.findFirstByClassIdOrderByStartTimeAsc(e.getId())
                    .orElse(null);

            return WorkshopResponse.builder()
                    .id(e.getId())
                    .title(e.getTitle())
                    .status(e.getStatus() != null ? e.getStatus().name() : null)
                    .startDate(schedule != null ? schedule.getStartTime() : null)
                    .endDate(schedule != null ? schedule.getEndTime() : null)
                    .meetingUrl(schedule != null ? schedule.getMeetingUrl() : null)
                    .price(e.getPrice())
                    .operatorId(e.getOperatorId())
                    .operatorStatus(e.getOperatorStatus() != null ? e.getOperatorStatus().name() : null)
                    .googleEventId(e.getGoogleEventId())
                    .build();
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ClassEntity createWorkshopDirectly(WorkshopClassUpdateRequest req) {

        // 1. TẠO WORKSHOP PROPOSAL NGẦM (Trạng thái APPROVED)
        // Mục đích: Để giảng viên thấy được đề xuất này trong danh sách của họ
        WorkshopProposal proposal = new WorkshopProposal();
        proposal.setTopic(req.getTitle() != null ? req.getTitle() : "Workshop do Admin tạo");
        proposal.setDescription(req.getDescription() != null ? req.getDescription() : "Nội dung đang cập nhật...");
        proposal.setInstructorId(null);
        proposal.setThumbnailUrl(req.getThumbnailUrl());
        proposal.setMaterialsUrl(req.getMaterialsUrl());
        proposal.setOutline(req.getContentDetail());
        proposal.setStatus(WorkshopProposalStatus.APPROVED);
        proposal.setCreatedAt(LocalDateTime.now());
        proposal.setClassTypeId(3L);
        proposalRepo.save(proposal);

        // 2. TẠO SERVICE ENTITY (Mục đích hiển thị trang chủ)
        ServiceEntity service = new ServiceEntity();
        service.setName(proposal.getTopic());
        service.setDescription(proposal.getDescription());
        service.setCode("WS-ADMIN-" + System.currentTimeMillis());
        service.setClassTypeId(3L);
        service.setDefaultPrice(BigDecimal.ZERO); // Mặc định 0, Admin cấu hình sau
        service.setTargetStudentCount(50);
        service.setMinStudentCount(1);
        service.setIsPublic(false); // Để Nháp
        service.setIsActive(true);
        service.setCreatedAt(LocalDateTime.now());
        if (req.getThumbnailUrl() != null && !req.getThumbnailUrl().isEmpty()) {
            service.setImages(Collections.singletonList(req.getThumbnailUrl())); // Map ảnh bìa ra trang chủ
        }
        ServiceEntity savedService = serviceRepo.save(service);

        // 3. TẠO CLASS ENTITY (Lớp học thực tế)
        ClassEntity clazz = new ClassEntity();
        clazz.setTitle(service.getName());
        clazz.setDescription(service.getDescription());
        clazz.setThumbnail(req.getThumbnailUrl()); // Lưu ảnh bìa
        clazz.setStatus(ClassStatus.DRAFT); // Khởi tạo ở trạng thái DRAFT
        clazz.setCreatedAt(LocalDateTime.now());
        clazz.setClassTypeId(3L);
        clazz.setPrice(BigDecimal.ZERO);
        clazz.setServiceId(savedService.getId());
        clazz.setWorkshopProposalId(proposal.getId()); // 🌟 Liên kết với Proposal ngầm
        clazz.setConfirmedBy(null);

        ClassEntity savedClass = classRepo.save(clazz);

        // Cập nhật lại proposal để nối Class ID vào
        proposal.setApprovedClassId(savedClass.getId());
        proposalRepo.save(proposal);

        // 4. TẠO CLASS SCHEDULE (Lịch học trống - Admin cấu hình lại sau)
        ClassSchedule schedule = new ClassSchedule();
        schedule.setClassId(savedClass.getId());
        schedule.setIsCustomMeetingLink(false);
        classScheduleRepo.save(schedule);

        return savedClass;
    }

    @Override
    @Transactional
    public void deleteWorkshop(Long id) {
        // 1. Tìm lớp học
        ClassEntity clazz = classRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Lớp học (Workshop) không tồn tại!"));

        // 2. Kiểm tra an toàn: Lớp đã có học viên đăng ký thì KHÔNG ĐƯỢC XÓA
        List<ClassParticipation> registrations = registrationRepo.findByClassId(id);
        if (registrations != null && !registrations.isEmpty()) {
            throw new RuntimeException("Không thể xóa Workshop này vì đã có học viên đăng ký!");
        }

        // 3. Xóa lịch học (ClassSchedule)
        classScheduleRepo.findFirstByClassIdOrderByStartTimeAsc(id)
                .ifPresent(schedule -> classScheduleRepo.delete(schedule));

        // 4. Cập nhật lại Proposal (Nếu lớp này được sinh ra từ Đề xuất của GV)
        if (clazz.getWorkshopProposalId() != null) {
            proposalRepo.findById(clazz.getWorkshopProposalId()).ifPresent(proposal -> {
                proposal.setApprovedClassId(null);
                proposal.setStatus(WorkshopProposalStatus.CANCELLED);
                proposalRepo.save(proposal);
            });
        }

        // 🌟 SỬA Ở ĐÂY: LƯU LẠI SERVICE ID, XÓA CLASS TRƯỚC, XÓA SERVICE SAU
        Long serviceIdToDelete = clazz.getServiceId();

        // 5. Xóa lớp học (ClassEntity) TRƯỚC
        classRepo.delete(clazz);

        // 6. Xóa Service liên kết (ServiceEntity) SAU CÙNG
        if (serviceIdToDelete != null) {
            serviceRepo.deleteById(serviceIdToDelete);
        }
    }

    @Override
    public ClassEntity getWorkshopDetail(Long id) {
        return classRepo.findById(id).orElseThrow(() -> new RuntimeException("Workshop not found"));
    }

    public ClassSchedule getWorkshopSchedule(Long classId) {
        return classScheduleRepo.findFirstByClassIdOrderByStartTimeAsc(classId)
                .orElseThrow(() -> new RuntimeException("Schedule not found for class " + classId));
    }

    @Override
    @Transactional
    public ClassEntity updateWorkshopInfo(Long id, WorkshopClassUpdateRequest req) {
        if (req.getPrice() != null && req.getPrice().compareTo(BigDecimal.ZERO) < 0) {
            throw new RuntimeException("Học phí Workshop không được là số âm!");
        }

        // 🌟 VALIDATE: LINK GOOGLE MEET CHUẨN & KHÔNG XSS
        if (req.getMeetingUrl() != null && !req.getMeetingUrl().trim().isEmpty()) {
            validateNoXSS(req.getMeetingUrl(), "Link Meeting");
            if (!req.getMeetingUrl().contains("meet.google.com/")) {
                throw new RuntimeException("Link Meeting không hợp lệ (Cần chứa meet.google.com/)!");
            }
        }

        // 🌟 VALIDATE: THỜI GIAN BẮT ĐẦU VÀ KẾT THÚC
        if (req.getStartDate() != null && req.getEndDate() != null) {
            if (req.getStartDate().isAfter(req.getEndDate())) {
                throw new RuntimeException("Thời gian kết thúc phải diễn ra sau thời gian bắt đầu!");
            }
        }
        ClassEntity clazz = getWorkshopDetail(id);

        if (req.getPrice() != null) clazz.setPrice(req.getPrice());

        if (req.getFeedbackFormId() != null) {
            clazz.setFeedbackFormId(req.getFeedbackFormId());
        }
        if (clazz.getServiceId() != null) {
            serviceRepo.findById(clazz.getServiceId()).ifPresent(s -> {
                if (req.getPrice() != null) s.setDefaultPrice(req.getPrice());
                if (req.getFeedbackFormId() != null) s.setFeedbackFormId(req.getFeedbackFormId());
                serviceRepo.save(s);
            });
        }

        ClassSchedule schedule = classScheduleRepo.findFirstByClassIdOrderByStartTimeAsc(id)
                .orElseGet(() -> {
                    ClassSchedule newSch = new ClassSchedule();
                    newSch.setClassId(clazz.getId());
                    return newSch;
                });

        Long oldOperatorId = clazz.getOperatorId();
        Long newOperatorId = req.getOperatorId();

        // Xác định thời gian cần kiểm tra (Lấy từ Request gửi lên, nếu không có thì lấy lịch cũ)
        LocalDateTime startToCheck = req.getStartDate() != null ? req.getStartDate() : schedule.getStartTime();
        LocalDateTime endToCheck = req.getEndDate() != null ? req.getEndDate() : schedule.getEndTime();

        if (startToCheck != null && endToCheck != null) {

            // 1. KIỂM TRA LỊCH CỦA GIẢNG VIÊN
            Long instructorIdToCheck = req.getInstructorId() != null ? req.getInstructorId() :
                    (clazz.getWorkshopProposalId() != null ? proposalRepo.findById(clazz.getWorkshopProposalId()).map(WorkshopProposal::getInstructorId).orElse(null) : null);

            if (instructorIdToCheck != null) {
                scheduleValidator.validateUserAvailability(
                        instructorIdToCheck, startToCheck, endToCheck, "Giảng viên", null, clazz.getId()
                );
            }

            // 2. KIỂM TRA LỊCH CỦA TRỢ GIẢNG
            Long operatorToCheck = newOperatorId != null ? newOperatorId : oldOperatorId;
            if (operatorToCheck != null) {
                scheduleValidator.validateUserAvailability(
                        operatorToCheck, startToCheck, endToCheck, "Trợ giảng", null, clazz.getId()
                );
            }
        }

        // ==========================================
        // 🌟 LOGIC KIỂM TRA ĐỔI THỜI GIAN -> RESET XÁC NHẬN
        // ==========================================
        boolean timeChanged = false;
        if (req.getStartDate() != null && !req.getStartDate().equals(schedule.getStartTime())) {
            schedule.setStartTime(req.getStartDate());
            timeChanged = true;
        }
        if (req.getEndDate() != null && !req.getEndDate().equals(schedule.getEndTime())) {
            schedule.setEndTime(req.getEndDate());
            timeChanged = true;
        }

        if (timeChanged && clazz.getStatus() == ClassStatus.DRAFT) {
            // 1. Reset xác nhận của Giảng viên
            if (clazz.getConfirmedBy() != null) {
                clazz.setConfirmedBy(null);

                Long instId = req.getInstructorId() != null ? req.getInstructorId() :
                        (clazz.getWorkshopProposalId() != null ? proposalRepo.findById(clazz.getWorkshopProposalId()).map(WorkshopProposal::getInstructorId).orElse(null) : null);

                if (instId != null) {
                    userRepo.findById(instId).ifPresent(instructor -> {
                        String targetUrl = frontendUrl + "/instructor/workshops/proposals";

                        // 🔥 ĐÃ SỬA: Đổi sang WORKSHOP_STATUS_UPDATE và thêm Tiền tố "Workshop: "
                        NotificationPayloads.ClassStatusPayload payload = new NotificationPayloads.ClassStatusPayload(
                                instructor.getFullName(),
                                "Workshop: " + clazz.getTitle(),
                                "Admin vừa thay đổi thời gian của Workshop. Vui lòng vào hệ thống kiểm tra và xác nhận lại lịch dạy!",
                                targetUrl
                        );

                        notificationFacadeService.sendNotification(
                                instId,
                                "🕒 Thay đổi lịch Workshop: " + clazz.getTitle(),
                                "Thời gian Workshop đã thay đổi. Vui lòng xác nhận lại.",
                                targetUrl,
                                NotificationType.WORKSHOP_STATUS_UPDATE, // ✅ ĐÃ ĐỔI ENUM
                                NotificationChannel.WEB_AND_EMAIL,
                                payload
                        );
                    });
                }
            }

            // 2. Reset xác nhận của Trợ giảng
            if (clazz.getOperatorId() != null && !EOperatorStatus.PENDING.equals(clazz.getOperatorStatus())) {
                clazz.setOperatorStatus(EOperatorStatus.PENDING);
                schedule.setOperatorStatus("PENDING");

                userRepo.findById(clazz.getOperatorId()).ifPresent(operator -> {
                    String targetUrl = frontendUrl + "/operator/dashboard";

                    // 🔥 ĐÃ SỬA: Thêm Tiền tố "Workshop: "
                    NotificationPayloads.ClassAssignmentPayload payload = new NotificationPayloads.ClassAssignmentPayload(
                            operator.getFullName(),
                            "Trợ giảng",
                            "Workshop: " + clazz.getTitle(),
                            "Thời gian Workshop đã thay đổi. Vui lòng xác nhận lại lịch trực.",
                            targetUrl
                    );

                    notificationFacadeService.sendNotification(
                            operator.getId(),
                            "🕒 Thay đổi thời gian hỗ trợ Workshop",
                            "Thời gian Workshop " + clazz.getTitle() + " đã thay đổi. Vui lòng xác nhận lại lịch trực.",
                            targetUrl,
                            NotificationType.WORKSHOP_OPERATOR_INVITE, // ✅ CHUẨN ENUM
                            NotificationChannel.WEB_AND_EMAIL,
                            payload
                    );
                });
            }
        }
        if (req.getGoogleEventId() != null) {
            clazz.setGoogleEventId(req.getGoogleEventId());
            schedule.setGoogleEventId(req.getGoogleEventId());

            if (EOperatorStatus.ACCEPTED.equals(clazz.getOperatorStatus()) && clazz.getOperatorId() != null) {
                userRepo.findById(clazz.getOperatorId()).ifPresent(op -> {
                    try {
                        googleMeetService.addAttendeeToEvent(null, req.getGoogleEventId(), op.getEmail());
                        log.info("Đã tự động add Trợ giảng {} vào Calendar Workshop!", op.getEmail());
                    } catch (Exception e) {
                        log.error("Lỗi khi add Trợ giảng vào Workshop Calendar: {}", e.getMessage());
                    }
                });
            }
        }

        // ==========================================
        // 2. LOGIC ĐỔI OPERATOR
        // ==========================================
        if (newOperatorId != null) {
            if (!newOperatorId.equals(oldOperatorId) || EOperatorStatus.REJECTED.equals(clazz.getOperatorStatus())) {
                clazz.setOperatorId(newOperatorId);
                clazz.setOperatorStatus(EOperatorStatus.PENDING);

                schedule.setOperatorId(newOperatorId);
                schedule.setOperatorStatus("PENDING");

                userRepo.findById(newOperatorId).ifPresent(operator -> {
                    String targetUrl = frontendUrl + "/operator/dashboard";

                    // 🔥 ĐÃ SỬA: Thêm Tiền tố "Workshop: "
                    NotificationPayloads.ClassAssignmentPayload payload = new NotificationPayloads.ClassAssignmentPayload(
                            operator.getFullName(),
                            "Trợ giảng",
                            "Workshop: " + clazz.getTitle(),
                            "Bạn vừa được chỉ định làm Trợ giảng Workshop. Vui lòng xác nhận.",
                            targetUrl
                    );

                    notificationFacadeService.sendNotification(
                            operator.getId(),
                            "🎧 Yêu cầu hỗ trợ Workshop: " + clazz.getTitle(),
                            "Bạn vừa được chỉ định làm Trợ giảng Workshop. Vui lòng xác nhận.",
                            targetUrl,
                            NotificationType.WORKSHOP_OPERATOR_INVITE, // ✅ CHUẨN ENUM
                            NotificationChannel.WEB_AND_EMAIL,
                            payload
                    );
                });
            }
        } else if (oldOperatorId != null) {
            clazz.setOperatorId(null);
            clazz.setOperatorStatus(null);
            schedule.setOperatorId(null);
            schedule.setOperatorStatus(null);
        }
        if (clazz.getStatus() == ClassStatus.OPEN || clazz.getStatus() == ClassStatus.IN_PROGRESS) {
            if (schedule != null && schedule.getStartTime() != null) {
                LocalDateTime now = LocalDateTime.now();
                long hoursUntilStart = java.time.Duration.between(now, schedule.getStartTime()).toHours();

                if (hoursUntilStart < 2 && req.getOperatorId() != null && !req.getOperatorId().equals(clazz.getOperatorId())) {
                    throw new RuntimeException("Không thể thay đổi Trợ giảng khi Workshop sắp bắt đầu (dưới 2 giờ)!");
                }
            }
        }

        Long newInstructorId = req.getInstructorId();
        if (clazz.getWorkshopProposalId() != null && newInstructorId != null) {
            WorkshopProposal proposal = proposalRepo.findById(clazz.getWorkshopProposalId()).orElse(null);

            if (proposal != null) {
                // Check chặn mời lại GV đã từ chối
                if (proposal.getRejectionReason() != null
                        && proposal.getRejectionReason().contains("Từ chối lịch")
                        && newInstructorId.equals(proposal.getInstructorId())) {
                    throw new RuntimeException("Giảng viên này đã từ chối lịch dạy trước đó! Vui lòng chọn giảng viên khác.");
                }

                if (!newInstructorId.equals(proposal.getInstructorId())) {
                    proposal.setInstructorId(newInstructorId);
                    proposal.setRejectionReason(null);
                    proposalRepo.save(proposal);

                    // 🌟 ĐÃ SỬA: Dịch User ID sang Profile ID trước khi lưu xuống bảng Classes và Schedules
                    InstructorProfile profile = instructorProfileRepo.findByUserId(newInstructorId)
                            .orElseThrow(() -> new RuntimeException("Không tìm thấy hồ sơ Giảng viên!"));

                    schedule.setInstructorId(profile.getId());
                    clazz.setInstructorId(profile.getId()); // Cập nhật luôn cho bảng Classes cho đồng bộ

                    clazz.setConfirmedBy(null);

                    userRepo.findById(newInstructorId).ifPresent(instructor -> {
                        String timeStr = req.getStartDate() != null ? req.getStartDate().toString() : "Đang chờ Admin xếp lịch";
                        String targetUrl = frontendUrl + "/instructor/workshops/proposals";

                        // 🔥 ĐÃ SỬA: Đổi kiểu Payload thành ClassAssignmentPayload để khớp với Enum WORKSHOP_INSTRUCTOR_ASSIGNED
                        NotificationPayloads.ClassAssignmentPayload payload = new NotificationPayloads.ClassAssignmentPayload(
                                instructor.getFullName(),
                                "Giảng viên",
                                "Workshop: " + clazz.getTitle(),
                                "Admin vừa phân công bạn phụ trách Workshop mới. Thời gian: " + timeStr + ". Vui lòng kiểm tra và Xác nhận lịch dạy.",
                                targetUrl
                        );

                        notificationFacadeService.sendNotification(
                                instructor.getId(),
                                "📅 Phân công Workshop mới: " + clazz.getTitle(),
                                "Bạn vừa được phân công dạy Workshop. Vui lòng vào hệ thống xác nhận lịch.",
                                targetUrl,
                                NotificationType.WORKSHOP_INSTRUCTOR_ASSIGNED, // ✅ ĐÃ ĐỔI ENUM
                                NotificationChannel.WEB_AND_EMAIL,
                                payload
                        );
                    });
                }
            }
        }

        // 🌟 ĐÃ SỬA: Đoạn Fallback cũng phải dịch ID sang Profile ID
        if(newInstructorId == null && clazz.getWorkshopProposalId() != null) {
            proposalRepo.findById(clazz.getWorkshopProposalId()).ifPresent(proposal -> {
                if(proposal.getInstructorId() != null && schedule.getInstructorId() == null) {
                    instructorProfileRepo.findByUserId(proposal.getInstructorId()).ifPresent(profile -> {
                        schedule.setInstructorId(profile.getId());
                        clazz.setInstructorId(profile.getId());
                    });
                }
            });
        }

        if (req.getStartDate() != null) {
            schedule.setStartTime(req.getStartDate());
            if (req.getEndDate() != null) {
                schedule.setEndTime(req.getEndDate());
            }
        }
        if (req.getMeetingUrl() != null) {
            schedule.setMeetingUrl(req.getMeetingUrl());
        }
        if (req.getIsCustomMeetingLink() != null) {
            schedule.setIsCustomMeetingLink(req.getIsCustomMeetingLink());
        }

        classScheduleRepo.save(schedule);
        return classRepo.save(clazz);
    }

    @Override
    public ClassEntity updateRules(Long id, WorkshopRuleRequest req) {
        if (req.getMaxParticipants() != null && req.getMaxParticipants() <= 0) {
            throw new RuntimeException("Sĩ số tối đa của Workshop phải lớn hơn 0!");
        }
        ClassEntity clazz = getWorkshopDetail(id);
        WorkshopRules rules = clazz.getWorkshopRules();
        if (rules == null) {
            rules = new WorkshopRules();
        }
        if (req.getZaloGroupLink() != null) rules.setZaloGroupLink(req.getZaloGroupLink());
        if (req.getMaxParticipants() != null) rules.setMaxParticipants(req.getMaxParticipants());
        if (req.getTargetStudentGrades() != null) rules.setTargetStudentGrades(req.getTargetStudentGrades());
        if (req.getConversionCtaLink() != null) rules.setConversionCtaLink(req.getConversionCtaLink());
        clazz.setWorkshopRules(rules);
        if (clazz.getServiceId() != null && req.getMaxParticipants() != null) {
            serviceRepo.findById(clazz.getServiceId()).ifPresent(s -> {
                s.setTargetStudentCount(req.getMaxParticipants());
                serviceRepo.save(s);
            });
        }
        return classRepo.save(clazz);
    }

    @Override
    public ClassEntity publishWorkshop(Long id) {
        ClassEntity clazz = getWorkshopDetail(id);

        ClassSchedule schedule = classScheduleRepo.findFirstByClassIdOrderByStartTimeAsc(id)
                .orElseThrow(() -> new RuntimeException("Lỗi dữ liệu: Không tìm thấy lịch học"));

        if (schedule.getStartTime() == null) {
            throw new RuntimeException("Cần cập nhật thời gian bắt đầu (Schedule) trước khi Publish.");
        }

        if (Boolean.TRUE.equals(schedule.getIsCustomMeetingLink()) &&
                (schedule.getMeetingUrl() == null || schedule.getMeetingUrl().trim().isEmpty())) {
            throw new RuntimeException("Cần có Link Meeting trước khi Mở đăng ký.");
        }
        if (clazz.getOperatorId() == null) {
            throw new RuntimeException("Bạn phải phân công Trợ giảng trước khi Mở đăng ký.");
        }

        if (clazz.getConfirmedBy() == null) {
            throw new RuntimeException("Không thể mở đăng ký: Giảng viên chưa xác nhận lịch dạy này!");
        }
        clazz.setStatus(ClassStatus.OPEN);

        if (clazz.getServiceId() != null) {
            serviceRepo.findById(clazz.getServiceId()).ifPresent(s -> {
                s.setIsPublic(true);
                serviceRepo.save(s);
            });
        }
        return classRepo.save(clazz);
    }

    @Override
    @Transactional
    public ClassEntity cancelWorkshop(Long id, String reason) {
        ClassEntity clazz = classRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Lớp học không tồn tại"));

        clazz.setStatus(ClassStatus.CANCELLED);
        ClassEntity savedClass = classRepo.save(clazz);

        if (clazz.getServiceId() != null) {
            serviceRepo.findById(clazz.getServiceId()).ifPresent(s -> {
                s.setIsPublic(false);
                s.setIsActive(false);
                serviceRepo.save(s);
            });
        }
        Long proposalId = clazz.getWorkshopProposalId();
        if (proposalId != null) {
            WorkshopProposal proposal = proposalRepo.findById(proposalId)
                    .orElse(null);

            if (proposal != null) {
                proposal.setStatus(WorkshopProposalStatus.CANCELLED);
                proposalRepo.save(proposal);
            }
        }
        return savedClass;
    }

    @Override
    public void exportRegistrations(Long id, HttpServletResponse response) throws IOException {
        List<ClassParticipation> list = registrationRepo.findByClassId(id);
        if (list == null || list.isEmpty()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.setContentType("application/json; charset=UTF-8");
            response.getWriter().write("{\"message\": \"Workshop này hiện chưa có ai đăng ký!\"}");
            return;
        }
        List<Long> studentIds = list.stream().map(ClassParticipation::getStudentId).collect(Collectors.toList());
        List<StudentProfiles> students = studentProfileRepo.findAllById(studentIds);
        Map<Long, StudentProfiles> studentMap = students.stream().collect(Collectors.toMap(StudentProfiles::getId, s -> s));

        List<Long> userIds = students.stream().map(s -> s.getUser().getId()).collect(Collectors.toList());
        Map<Long, User> userMap = userRepo.findAllById(userIds).stream().collect(Collectors.toMap(User::getId, u -> u));

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=Danh_sach_workshop_" + id + ".xlsx");

        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Danh sách Đăng ký");
            CellStyle borderedStyle = workbook.createCellStyle();
            borderedStyle.setBorderTop(BorderStyle.THIN);
            borderedStyle.setBorderBottom(BorderStyle.THIN);
            borderedStyle.setBorderLeft(BorderStyle.THIN);
            borderedStyle.setBorderRight(BorderStyle.THIN);

            CellStyle headerStyle = workbook.createCellStyle();
            headerStyle.cloneStyleFrom(borderedStyle);
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            Row headerRow = sheet.createRow(0);
            String[] headers = {"ID", "Họ Tên", "Email", "SĐT", "Ngày Đăng Ký", "Trạng Thái"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            int rowNum = 1;
            for (ClassParticipation p : list) {
                String name = "N/A";
                String email = "N/A";
                String phone = "N/A";

                Long sId = p.getStudentId();
                StudentProfiles profile = studentMap.get(sId);
                if (profile != null) {
                    name = profile.getFullName();
                    if (profile.getPhone() != null) phone = profile.getPhone();
                    if (profile.getUser() != null) {
                        User user = userMap.get(profile.getUser().getId());
                        if (user != null) email = user.getEmail();
                    }
                }

                Row row = sheet.createRow(rowNum++);

                Cell cell0 = row.createCell(0);
                cell0.setCellValue(p.getId());
                cell0.setCellStyle(borderedStyle);

                Cell cell1 = row.createCell(1);
                cell1.setCellValue(name);
                cell1.setCellStyle(borderedStyle);

                Cell cell2 = row.createCell(2);
                cell2.setCellValue(email);
                cell2.setCellStyle(borderedStyle);

                Cell cell3 = row.createCell(3);
                cell3.setCellValue(phone);
                cell3.setCellStyle(borderedStyle);

                Cell cell4 = row.createCell(4);
                cell4.setCellValue(p.getCreatedAt() != null ? p.getCreatedAt().toString() : "");
                cell4.setCellStyle(borderedStyle);

                Cell cell5 = row.createCell(5);
                cell5.setCellValue(String.valueOf(p.getStatus()));
                cell5.setCellStyle(borderedStyle);
            }
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }
            workbook.write(response.getOutputStream());
        }
    }

    @Override
    public WorkshopProposal submitProposal(Long id) {
        WorkshopProposal proposal = proposalRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đề xuất"));

        User currentUser = getCurrentUser();
        if (!proposal.getInstructorId().equals(currentUser.getId())) {
            throw new RuntimeException("Bạn không có quyền chỉnh sửa đề xuất của người khác!");
        }

        if (proposal.getStatus() != WorkshopProposalStatus.DRAFT &&
                proposal.getStatus() != WorkshopProposalStatus.REJECTED) {
            throw new RuntimeException("Chỉ có thể gửi đề xuất đang ở trạng thái Nháp hoặc Bị từ chối.");
        }
        proposal.setStatus(WorkshopProposalStatus.PENDING);
        WorkshopProposal savedProposal = proposalRepo.save(proposal);

        try {
            String instructorName = "";
            if (proposal.getInstructorId() != null) {
                User instructor = userRepo.findById(proposal.getInstructorId()).orElse(null);
                if (instructor != null) {
                    instructorName = instructor.getFullName();
                }
            }

            List<User> admins = userRepo.findAll().stream()
                    .filter(u -> u.getRoles().stream().anyMatch(r -> r.getName().equals("SUPER_ADMIN") || r.getName().equals("OFFICE_ADMIN")))
                    .collect(Collectors.toList());

            for (User admin : admins) {
                String targetUrl = frontendUrl + "/admin/workshop-proposals";

                // 🌟 CHUẨN PAYLOAD
                NotificationPayloads.ClassStatusPayload payload = new NotificationPayloads.ClassStatusPayload(
                        admin.getFullName(),
                        proposal.getTopic(),
                        "Giảng viên " + instructorName + " vừa gửi một đề xuất Workshop mới. Vui lòng vào hệ thống kiểm tra và phê duyệt.",
                        targetUrl
                );

                notificationFacadeService.sendNotification(
                        admin.getId(),
                        "🔔 Đề xuất Workshop mới: " + proposal.getTopic(),
                        "Có đề xuất Workshop mới từ giảng viên " + instructorName + " đang chờ duyệt.",
                        targetUrl,
                        NotificationType.WORKSHOP_ADMIN_ALERT,
                        NotificationChannel.WEB_AND_EMAIL,
                        payload
                );
            }
        } catch (Exception e) {
            log.error("Lỗi khi gửi thông báo đề xuất Workshop cho Admin", e);
        }
        return savedProposal;
    }

    @Override
    public WorkshopResponse getWorkshopDetailDTO(Long id) {
        ClassEntity clazz = classRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Workshop không tồn tại"));

        Long instructorId = null;
        String rejectionReason = null;
        Boolean isAdminCreated = false;

        if (clazz.getWorkshopProposalId() != null) {
            WorkshopProposal proposal = proposalRepo.findById(clazz.getWorkshopProposalId()).orElse(null);
            if (proposal != null) {
                instructorId = proposal.getInstructorId();
                rejectionReason = proposal.getRejectionReason(); // <--- GÁN GIÁ TRỊ VÀO BIẾN
            }
        }

        if (clazz.getServiceId() != null) {
            isAdminCreated = serviceRepo.findById(clazz.getServiceId())
                    .map(s -> s.getCode() != null && s.getCode().startsWith("WS-ADMIN"))
                    .orElse(false);
        }
        WorkshopRules rules = clazz.getWorkshopRules();
        ClassSchedule schedule = classScheduleRepo.findFirstByClassIdOrderByStartTimeAsc(clazz.getId())
                .orElse(null);

        String finalStatus = clazz.getStatus() != null ? clazz.getStatus().name() : "DRAFT";

        if ("OPEN".equals(finalStatus) && schedule != null && schedule.getStartTime() != null) {
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime start = schedule.getStartTime();
            LocalDateTime end = schedule.getEndTime();

            if (now.isAfter(start) && (end == null || now.isBefore(end))) {
                finalStatus = "IN_PROGRESS";
            } else if (end != null && now.isAfter(end)) {
                finalStatus = "COMPLETED";
            }
        }

        // ==========================================
        // 🌟 1. LẤY THÔNG TIN GIẢNG VIÊN (Tên + Email)
        // ==========================================
        String instructorName = null;
        String instructorEmail = null;
        if (instructorId != null) {
            User instUser = userRepo.findById(instructorId).orElse(null);
            if (instUser != null) {
                instructorEmail = instUser.getEmail();
                instructorName = instructorProfileRepo.findByUserId(instructorId)
                        .map(org.example.goalinproject.entity.InstructorProfile::getFullName)
                        .orElse(instructorEmail);
            }
        }

        // ==========================================
        // 🌟 2. LẤY THÔNG TIN TRỢ GIẢNG (Tên + Email)
        // ==========================================
        String operatorName = null;
        String operatorEmail = null;
        if (clazz.getOperatorId() != null) {
            User opUser = userRepo.findById(clazz.getOperatorId()).orElse(null);
            if (opUser != null) {
                operatorEmail = opUser.getEmail();
                operatorName = opUser.getEmail();
            }
        }

        return WorkshopResponse.builder()
                .id(clazz.getId())
                .title(clazz.getTitle())
                .price(clazz.getPrice())
                .status(finalStatus)
                .startDate(schedule != null ? schedule.getStartTime() : null)
                .endDate(schedule != null ? schedule.getEndTime() : null)
                .meetingUrl(schedule != null ? schedule.getMeetingUrl() : null)
                .confirmedBy(clazz.getConfirmedBy())
                .operatorId(clazz.getOperatorId())
                .operatorStatus(clazz.getOperatorStatus() != null ? clazz.getOperatorStatus().name() : null)
                .googleEventId(clazz.getGoogleEventId())
                .feedbackFormId(clazz.getFeedbackFormId())
                .instructorId(instructorId)
                .isAdminCreated(isAdminCreated)
                .instructorName(instructorName)
                .instructorEmail(instructorEmail)
                .operatorName(operatorName)
                .rejectionReason(rejectionReason)
                .zaloGroupLink(rules != null ? rules.getZaloGroupLink() : null)
                .maxParticipants(rules != null ? rules.getMaxParticipants() : null)
                .targetStudentGrades(rules != null ? rules.getTargetStudentGrades() : null)
                .conversionCtaLink(rules != null ? rules.getConversionCtaLink() : null)
                .operatorEmail(operatorEmail)
                .build();
    }

    @Override
    @Transactional
    public void instructorConfirmSchedule(Long proposalId) {
        User currentUser = getCurrentUser();

        WorkshopProposal proposal = proposalRepo.findById(proposalId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đề xuất"));

        if (proposal.getApprovedClassId() == null) {
            throw new RuntimeException("Admin chưa duyệt và tạo lớp, bạn không thể xác nhận.");
        }
        ClassEntity clazz = classRepo.findById(proposal.getApprovedClassId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy lớp học"));
        ClassSchedule schedule = classScheduleRepo.findFirstByClassIdOrderByStartTimeAsc(clazz.getId()).orElse(null);
        if (schedule == null || schedule.getStartTime() == null) {
            throw new RuntimeException("Admin chưa cấu hình thời gian lịch học, chưa thể xác nhận.");
        }
        clazz.setConfirmedBy(currentUser.getId());
        classRepo.save(clazz);
    }

    @Override
    @Transactional
    public void handleOperatorDecision(Long classId, boolean isAccepted) {
        ClassEntity clazz = getWorkshopDetail(classId);

        ClassSchedule schedule = classScheduleRepo.findFirstByClassIdOrderByStartTimeAsc(classId)
                .orElseThrow(() -> new RuntimeException("Lỗi dữ liệu: Không tìm thấy lịch học"));

        User admin = null;
        if (clazz.getCreateBy() != null) {
            admin = userRepo.findById(clazz.getCreateBy()).orElse(null);
        }

        if (isAccepted) {
            clazz.setOperatorStatus(EOperatorStatus.ACCEPTED);
            schedule.setOperatorStatus("ACCEPTED");

            if (clazz.getGoogleEventId() != null && clazz.getOperatorId() != null) {
                User op = userRepo.findById(clazz.getOperatorId()).orElse(null);
                if (op != null) {
                    try {
                        googleMeetService.addAttendeeToEvent(null, clazz.getGoogleEventId(), op.getEmail());
                        log.info("Đã add Trợ giảng {} vào Calendar khi họ Accept Workshop", op.getEmail());
                    } catch (Exception e) {
                        log.error("Lỗi khi add Trợ giảng vào Workshop Calendar: {}", e.getMessage());
                    }
                }
            }
        } else {
            clazz.setOperatorStatus(EOperatorStatus.REJECTED);
            schedule.setOperatorStatus("REJECTED");
            String targetUrl = frontendUrl + "/admin/classes";
            if (admin != null) {
                notificationFacadeService.sendNotification(
                        admin.getId(),
                        "❌ Trợ giảng từ chối Workshop: " + clazz.getTitle(),
                        "Trợ giảng đã từ chối nhận lớp Workshop này. Vui lòng vào hệ thống để phân công người khác.",
                        targetUrl,
                        null,
                        NotificationChannel.WEB_ONLY
                );
            }
        }

        classScheduleRepo.save(schedule);
        classRepo.save(clazz);
    }

    @Override
    public InstructorDashboardResponse getInstructorDashboardStats() {
        User user = getCurrentUser();
        Long userId = user.getId(); // Dùng cho Coaching & Đề xuất Workshop
        InstructorProfile profile = instructorProfileRepo.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy hồ sơ giảng viên"));
        Long actualInstructorId = profile.getId();

        // ==========================================
        // 2. THỐNG KÊ CƠ BẢN (Gộp cả Lớp học + Coaching)
        // ==========================================
        long totalRegularClasses = classRepo.countByInstructorIdAndStatusNotIn(actualInstructorId, List.of(ClassStatus.DRAFT, ClassStatus.CANCELLED));
        long totalCoachingSessions = coachingSessionRepository.countByInstructorId(userId);
        long totalClasses = totalRegularClasses + totalCoachingSessions;
        long activeClassStudents = registrationRepo.countDistinctStudentsByInstructorId(actualInstructorId);
        long activeCoachingStudents = coachingSessionRepository.countDistinctStudentsByInstructorId(userId);
        long activeStudents = activeClassStudents + activeCoachingStudents;
        Double avgRating = feedbackResponseRepository.getAverageRatingByInstructorId(actualInstructorId);

        // ==========================================
        // 3. LỊCH DẠY SẮP TỚI (Tạm thời chỉ lấy lịch Class/Workshop)
        // ==========================================
        List<InstructorDashboardResponse.UpcomingClassDTO> upcoming = classScheduleRepo
                .findUpcomingByInstructor(actualInstructorId, LocalDateTime.now())
                .stream()
                .filter(s -> s.getIsCancelled() == null || !s.getIsCancelled())
                .map(s -> {
                    ClassEntity clazz = classRepo.findById(s.getClassId()).orElse(null);
                    if (clazz == null || "CANCELLED".equals(clazz.getStatus().name()) || "DRAFT".equals(clazz.getStatus().name())) {
                        return null;
                    }
                    String timeStr = s.getStartTime() != null ? s.getStartTime().toLocalTime().toString() : "Chưa xếp giờ";
                    String typeStr = (clazz.getClassTypeId() != null && clazz.getClassTypeId() == 3L) ? "Workshop" : "Lớp học";

                    return InstructorDashboardResponse.UpcomingClassDTO.builder()
                            .id(s.getClassId())
                            .title(clazz.getTitle() != null ? clazz.getTitle() : "Lớp không tên")
                            .time(timeStr)
                            .date("Sắp tới")
                            .type(typeStr)
                            .status("Sắp diễn ra")
                            .build();
                })
                .filter(java.util.Objects::nonNull)
                .collect(Collectors.toList());

        // ==========================================
        // 4. LẤY FEEDBACK MỚI NHẤT
        // ==========================================
        List<InstructorDashboardResponse.RecentFeedbackDTO> recentFeedbacks = feedbackResponseRepository
                .getRecentFeedbacksByInstructorId(actualInstructorId)
                .stream().map(f -> InstructorDashboardResponse.RecentFeedbackDTO.builder()
                        .studentName(f.getStudentName())
                        .courseTitle(f.getCourseTitle())
                        .rating(f.getRating() != null ? f.getRating() : 5.0)
                        .comment(f.getComment() != null ? f.getComment() : "Đã đánh giá tốt")
                        .build()
                ).collect(Collectors.toList());

        // ==========================================
        // 5. LẤY ĐỀ XUẤT WORKSHOP MỚI NHẤT
        // ==========================================
        List<InstructorDashboardResponse.WorkshopProposalDTO> recentProposals = proposalRepo
                .findTop5ByInstructorIdOrderByCreatedAtDesc(userId)
                .stream().map(p -> {
                    String labelStr = "Chờ duyệt";
                    if ("APPROVED".equals(p.getStatus().name())) labelStr = "Đã duyệt";
                    else if ("REJECTED".equals(p.getStatus().name())) labelStr = "Từ chối";

                    return InstructorDashboardResponse.WorkshopProposalDTO.builder()
                            .id(p.getId())
                            .title(p.getTopic())
                            .status(p.getStatus().name().toLowerCase())
                            .label(labelStr)
                            .build();
                }).collect(Collectors.toList());

        // ==========================================
        // 6. BUILD KẾT QUẢ TRẢ VỀ CHO FE
        // ==========================================
        return InstructorDashboardResponse.builder()
                .totalClasses(totalClasses)
                .activeStudents(activeStudents)
                .avgRating(avgRating != null ? Math.round(avgRating * 10.0) / 10.0 : 0.0)
                .kpiPoints(profile.getInternalRatingScore() != null ? profile.getInternalRatingScore().intValue() : 0)

                .upcomingClasses(upcoming)
                .recentFeedbacks(recentFeedbacks)
                .workshopProposals(recentProposals)
                .build();
    }

    @Override
    @Transactional
    public void instructorRejectSchedule(Long proposalId, String reason) {
        User currentUser = getCurrentUser();
        WorkshopProposal proposal = proposalRepo.findById(proposalId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đề xuất"));

        if (proposal.getApprovedClassId() == null) {
            throw new RuntimeException("Admin chưa duyệt và tạo lớp, bạn không thể từ chối.");
        }

        ClassEntity clazz = classRepo.findById(proposal.getApprovedClassId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy lớp học"));
        clazz.setConfirmedBy(null);
        classRepo.save(clazz);

        proposal.setRejectionReason("Từ chối lịch: " + reason);
        proposalRepo.save(proposal);

        try {
            List<User> admins = userRepo.findAll().stream()
                    .filter(u -> u.getRoles().stream().anyMatch(r -> r.getName().equals("SUPER_ADMIN") || r.getName().equals("OFFICE_ADMIN")))
                    .collect(Collectors.toList());

            for (User admin : admins) {
                String targetUrl = frontendUrl + "/admin/classes";

                NotificationPayloads.ClassStatusPayload payload = new NotificationPayloads.ClassStatusPayload(
                        admin.getFullName(),
                        clazz.getTitle(),
                        "Giảng viên " + currentUser.getFullName() + " đã TỪ CHỐI lịch dạy Workshop. Lý do: " + reason + ". Vui lòng vào hệ thống để xếp lại thời gian hoặc phân công người khác.",
                        targetUrl
                );

                notificationFacadeService.sendNotification(
                        admin.getId(),
                        "⚠️ Giảng viên từ chối lịch: " + clazz.getTitle(),
                        "Giảng viên " + currentUser.getFullName() + " đã từ chối lịch Workshop. Lý do: " + reason,
                        targetUrl,
                        NotificationType.WORKSHOP_ADMIN_ALERT,
                        NotificationChannel.WEB_ONLY,
                        payload
                );
            }
        } catch (Exception e) {
            log.error("Lỗi khi gửi thông báo từ chối lịch cho Admin", e);
        }
    }

    @Override
    public List<UserSearchResponse> searchInstructors(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) return List.of();
        return userRepo.searchInstructors(keyword);
    }

    @Override
    public List<UserSearchResponse> searchOperators(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) return List.of();
        return userRepo.searchOperators(keyword);
    }
}
