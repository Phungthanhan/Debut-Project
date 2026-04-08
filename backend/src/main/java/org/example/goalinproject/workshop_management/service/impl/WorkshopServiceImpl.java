package org.example.goalinproject.workshop_management.service.impl;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.auth.security.SecurityUtils;
import org.example.goalinproject.class_service_management.enums.EOperatorStatus;
import org.example.goalinproject.common.gg_meet.GoogleMeetService;
import org.example.goalinproject.common.notification.enums.NotificationChannel;
import org.example.goalinproject.common.notification.enums.NotificationType;
import org.example.goalinproject.common.notification.service.NotificationFacadeService;
import org.example.goalinproject.enrollment.enums.ClassStatus;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.repository.*;
import org.example.goalinproject.workshop_management.dto.request.WorkshopClassUpdateRequest;
import org.example.goalinproject.workshop_management.dto.request.WorkshopContentRequest;
import org.example.goalinproject.workshop_management.dto.request.WorkshopProposalRequest;
import org.example.goalinproject.workshop_management.dto.request.WorkshopRuleRequest;
import org.example.goalinproject.workshop_management.dto.response.WorkshopProposalResponse;
import org.example.goalinproject.workshop_management.dto.response.WorkshopResponse;
import org.example.goalinproject.workshop_management.enums.WorkshopProposalStatus;
import org.example.goalinproject.workshop_management.service.WorkshopService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.HashMap;

@Service
@Slf4j
@RequiredArgsConstructor
public class WorkshopServiceImpl implements WorkshopService {
    private final WorkshopProposalRepository proposalRepo;
    private final ClassRepository classRepo;
    private final UserRepository userRepo;
    private final ClassParticipationRepository registrationRepo;
    private final InstructorProfileRepository instructorProfileRepo;
    private final FeedbackFormRepository feedbackFormRepository;
    private final StudentProfileRepository studentProfileRepo;
    private final ClassScheduleRepository classScheduleRepo;
    private final GoogleMeetService googleMeetService;
    private final NotificationFacadeService notificationFacadeService; // Thêm dòng này

    private User getCurrentUser() {
        String email = SecurityUtils.getCurrentUserLogin();
        return userRepo.findByEmail(email).orElseThrow(() -> new RuntimeException("User not found"));
    }

    // --- PHẦN 1: USER / INSTRUCTOR ---

    // 1. Gửi yêu cầu
    @Override
    public WorkshopProposal createProposal(WorkshopProposalRequest req) {
        User user = getCurrentUser();
        InstructorProfile profile = instructorProfileRepo.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Bạn chưa đăng ký hồ sơ giảng viên!"));

        WorkshopProposal proposal = new WorkshopProposal();
        proposal.setInstructorId(profile);
        proposal.setTopic(req.getTopic());
        proposal.setDescription(req.getDescription());
        proposal.setThumbnailUrl(req.getThumbnailUrl());
        proposal.setMaterialsUrl(req.getMaterialsUrl());
        proposal.setOutline(req.getContentDetail());
        proposal.setStatus(WorkshopProposalStatus.DRAFT);
        proposal.setCreatedAt(LocalDateTime.now());

        if (req.getFeedbackFormId() != null) {
            FeedbackForm form = feedbackFormRepository.findById(req.getFeedbackFormId())
                    .orElseThrow(() -> new RuntimeException("Mẫu Feedback không tồn tại"));
            proposal.setFeedbackForm(form);
        }
        return proposalRepo.save(proposal);
    }

    // 2. Cập nhật nội dung
    @Override
    public WorkshopProposal updateContent(Long id, WorkshopContentRequest req) {
        WorkshopProposal proposal = proposalRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Not found"));

        if (req.getContentDetail() != null) proposal.setOutline(req.getContentDetail());
        if (req.getThumbnailUrl() != null) proposal.setThumbnailUrl(req.getThumbnailUrl());
        if (req.getMaterialsUrl() != null) proposal.setMaterialsUrl(req.getMaterialsUrl());
        if (req.getFeedbackFormId() != null) {
            FeedbackForm form = feedbackFormRepository.findById(req.getFeedbackFormId())
                    .orElseThrow(() -> new RuntimeException("Mẫu Feedback không tồn tại"));
            proposal.setFeedbackForm(form);
        }

        proposal.setUpdatedAt(LocalDateTime.now());
        return proposalRepo.save(proposal);
    }

    @Override
    public WorkshopProposal updateProposal(Long id, WorkshopProposalRequest req) {
        WorkshopProposal proposal = proposalRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Not found"));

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
            FeedbackForm form = feedbackFormRepository.findById(req.getFeedbackFormId())
                    .orElseThrow(() -> new RuntimeException("Form đánh giá không tồn tại"));
            proposal.setFeedbackForm(form);
        }

        proposal.setUpdatedAt(LocalDateTime.now());
        return proposalRepo.save(proposal);
    }

    // 3. Xem danh sách đề xuất của tôi
    @Override
    public List<WorkshopProposalResponse> getMyProposals() {
        User user = getCurrentUser();
        List<WorkshopProposal> entities = proposalRepo.findByInstructorId_UserId(user.getId());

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
        if (e.getInstructorId() != null && e.getInstructorId().getUser() != null) {
            instructorName = e.getInstructorId().getUser().getFullName();
        }

        LocalDateTime startDateObj = null;
        LocalDateTime endDateObj = null;
        String meetingUrlStr = null;
        Double duration = 0.0;
        Boolean isConfirmed = false;

        if (e.getApprovedClassId() != null) {
            ClassEntity clazz = classRepo.findById(e.getApprovedClassId()).orElse(null);
            if (clazz != null) {
                if (clazz.getConfirmedBy() != null) {
                    isConfirmed = true;
                }

                ClassSchedule schedule = classScheduleRepo.findFirstByClassIdOrderByStartTimeAsc(clazz.getId()).orElse(null);
                if (schedule != null && schedule.getStartTime() != null && schedule.getEndTime() != null) {
                    startDateObj = schedule.getStartTime();
                    endDateObj = schedule.getEndTime();
                    meetingUrlStr = schedule.getMeetingUrl();

                    long minutes = java.time.Duration.between(schedule.getStartTime(), schedule.getEndTime()).toMinutes();
                    duration = Math.round((minutes / 60.0) * 10.0) / 10.0;
                }
            }
        }

        return WorkshopProposalResponse.builder()
                .id(e.getId())
                .topic(e.getTopic())
                .description(e.getDescription())
                .status(e.getStatus() != null ? e.getStatus().name() : null)
                .createdAt(e.getCreatedAt())
                .thumbnailUrl(e.getThumbnailUrl())
                .materialsUrl(e.getMaterialsUrl())
                .outline(e.getOutline())
                .approvedClassId(e.getApprovedClassId())
                .instructorId(e.getInstructorId() != null ? e.getInstructorId().getId() : null)
                .instructorName(instructorName)
                .rejectionReason(e.getRejectionReason())
                .feedbackFormId(e.getFeedbackForm() != null ? e.getFeedbackForm().getId() : null)
                .feedbackFormName(e.getFeedbackForm() != null ? e.getFeedbackForm().getName() : null)
                .startDate(startDateObj)
                .endDate(endDateObj)
                .meetingUrl(meetingUrlStr)
                .duration(duration)
                .isInstructorConfirmed(isConfirmed)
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

        ClassEntity clazz = new ClassEntity();
        clazz.setTitle(proposal.getTopic());
        clazz.setDescription(proposal.getDescription());
        clazz.setThumbnail(proposal.getThumbnailUrl());
        clazz.setStatus(ClassStatus.DRAFT);
        clazz.setCreatedAt(LocalDateTime.now());
        clazz.setWorkshopProposalId(proposal.getId());
        ClassEntity savedClass = classRepo.save(clazz);

        ClassSchedule schedule = new ClassSchedule();
        schedule.setClassId(savedClass.getId());
        schedule.setIsCustomMeetingLink(false);
        classScheduleRepo.save(schedule);

        proposal.setApprovedClassId(savedClass.getId());
        WorkshopProposal savedProposal = proposalRepo.save(proposal);

        // --- GỬI THÔNG BÁO CHO GIẢNG VIÊN (ĐÃ DUYỆT) ---
        try {
            User instructor = proposal.getInstructorId().getUser();
            Map<String, Object> params = new HashMap<>();
            params.put("recipientName", instructor.getFullName());
            params.put("classTitle", proposal.getTopic());
            params.put("status", "FORCE_OPEN"); // Mượn màu Xanh Lá của HTML báo thành công
            params.put("message", "Đề xuất Workshop của bạn đã được Admin phê duyệt thành công! Vui lòng chờ Admin cấu hình thời gian và xác nhận lịch dạy.");

            notificationFacadeService.sendNotification(
                    instructor.getId(),
                    "✅ Đề xuất Workshop đã được duyệt",
                    "Workshop '" + proposal.getTopic() + "' đã được Admin phê duyệt.",
                    "/instructor/dashboard", // Link về trang của giảng viên
                    NotificationType.CLASS_STATUS_UPDATE,
                    NotificationChannel.WEB_AND_EMAIL,
                    params
            );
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
            User instructor = proposal.getInstructorId().getUser();
            Map<String, Object> params = new HashMap<>();
            params.put("recipientName", instructor.getFullName());
            params.put("classTitle", proposal.getTopic());
            params.put("status", "CANCEL"); // Mượn màu Đỏ của HTML báo lỗi/hủy
            params.put("message", "Đề xuất Workshop của bạn chưa đạt yêu cầu. <br><b>Lý do từ Admin:</b> " + reason + "<br>Vui lòng vào hệ thống chỉnh sửa và gửi lại.");

            notificationFacadeService.sendNotification(
                    instructor.getId(),
                    "❌ Đề xuất Workshop cần chỉnh sửa",
                    "Workshop '" + proposal.getTopic() + "' bị từ chối. Lý do: " + reason,
                    "/instructor/dashboard", // Link về trang của giảng viên
                    NotificationType.CLASS_STATUS_UPDATE,
                    NotificationChannel.WEB_AND_EMAIL,
                    params
            );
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
        ClassEntity clazz = getWorkshopDetail(id);

        if (req.getPrice() != null) clazz.setPrice(req.getPrice());

        if (req.getFeedbackFormId() != null) {
            clazz.setFeedbackFormId(req.getFeedbackFormId());
        }

        // 🛠️ LẤY SCHEDULE RA TRƯỚC ĐỂ ĐỒNG BỘ
        ClassSchedule schedule = classScheduleRepo.findFirstByClassIdOrderByStartTimeAsc(id)
                .orElseGet(() -> {
                    ClassSchedule newSch = new ClassSchedule();
                    newSch.setClassId(clazz.getId());
                    return newSch;
                });

        Long oldOperatorId = clazz.getOperatorId();
        Long newOperatorId = req.getOperatorId();

        // 🛠️ LOGIC ĐỒNG BỘ OPERATOR XUỐNG SCHEDULE
        if (newOperatorId != null && !newOperatorId.equals(oldOperatorId)) {
            clazz.setOperatorId(newOperatorId);
            clazz.setOperatorStatus(EOperatorStatus.PENDING);
            schedule.setOperatorId(newOperatorId);
            schedule.setOperatorStatus("PENDING");

            // --- GỬI MAIL (Giữ nguyên code của bạn) ---
            userRepo.findById(newOperatorId).ifPresent(operator -> {
                Map<String, Object> params = new HashMap<>();
                params.put("operatorName", operator.getFullName());
                params.put("classTitle", clazz.getTitle());
                params.put("classId", clazz.getId());

                notificationFacadeService.sendNotification(
                        operator.getId(),
                        "🎧 Yêu cầu hỗ trợ Workshop: " + clazz.getTitle(),
                        "Bạn vừa được chỉ định làm Trợ giảng Workshop. Vui lòng xác nhận.",
                        "/workshop-operator-confirm?classId=" + clazz.getId(),
                        NotificationType.WORKSHOP_OPERATOR_INVITE,
                        NotificationChannel.WEB_AND_EMAIL,
                        params
                );
            });
            // ------------------------------------
        } else if (newOperatorId == null && oldOperatorId != null) {
            clazz.setOperatorId(null);
            clazz.setOperatorStatus(null);
            schedule.setOperatorId(null);
            schedule.setOperatorStatus(null);
        }

        // --- GOOGLE MEET LOGIC (Giữ nguyên của bạn) ---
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

        // --- CẬP NHẬT THỜI GIAN SCHEDULE (Giữ nguyên của bạn) ---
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
        return classRepo.save(clazz);
    }

    @Override
    @Transactional
    public ClassEntity cancelWorkshop(Long id, String reason) {
        ClassEntity clazz = classRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Lớp học không tồn tại"));

        clazz.setStatus(ClassStatus.CANCELLED);
        ClassEntity savedClass = classRepo.save(clazz);

        Long proposalId = clazz.getWorkshopProposalId(); // 🛠️ Sửa getServiceId thành getWorkshopProposalId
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
        ClassEntity clazz = getWorkshopDetail(id);
        List<ClassParticipation> list = registrationRepo.findByClassId(id);
        List<Long> studentIds = list.stream()
                .map(ClassParticipation::getStudentId)
                .collect(Collectors.toList());

        List<StudentProfiles> students = studentProfileRepo.findAllById(studentIds);
        Map<Long, StudentProfiles> studentMap = students.stream()
                .collect(Collectors.toMap(StudentProfiles::getId, s -> s));

        List<Long> userIds = students.stream()
                .map(s -> s.getUser().getId())
                .collect(Collectors.toList());

        Map<Long, User> userMap = userRepo.findAllById(userIds).stream()
                .collect(Collectors.toMap(User::getId, u -> u));

        response.setContentType("text/csv; charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=registrations_workshop_" + id + ".csv");

        try (PrintWriter writer = response.getWriter()) {
            writer.write('\uFEFF');
            writer.println("ID,Họ Tên,Email,SĐT,Ngày Đăng Ký,Trạng Thái");
            for (ClassParticipation p : list) {
                String name = "N/A";
                String email = "N/A";
                String phone = "N/A";

                Long sId = p.getStudentId();
                StudentProfiles profile = studentMap.get(sId);
                if (profile != null) {
                    name = profile.getFullName();

                    if (profile.getPhone() != null) {
                        phone = profile.getPhone();
                    }
                    if (profile.getUser() != null) {
                        Long uId = profile.getUser().getId();
                        User user = userMap.get(uId);
                        if (user != null) {
                            email = user.getEmail();
                        }
                    }
                }
                writer.printf("%d,\"%s\",\"%s\",\"%s\",%s,%s%n", p.getId(), name, email, phone, p.getCreatedAt(), p.getStatus());
            }
        }
    }

    // 2. API Gửi đề xuất
    @Override
    public WorkshopProposal submitProposal(Long id) {
        WorkshopProposal proposal = proposalRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đề xuất"));

        if (proposal.getStatus() != WorkshopProposalStatus.DRAFT &&
                proposal.getStatus() != WorkshopProposalStatus.REJECTED) {
            throw new RuntimeException("Chỉ có thể gửi đề xuất đang ở trạng thái Nháp hoặc Bị từ chối.");
        }
        proposal.setStatus(WorkshopProposalStatus.PENDING);
        WorkshopProposal savedProposal = proposalRepo.save(proposal);

        // --- GỬI THÔNG BÁO CHO ADMIN ---
        try {
            // Lấy thông tin Giảng viên gửi đề xuất
            String instructorName = proposal.getInstructorId().getUser().getFullName();

            // TÌM CÁC ADMIN TRONG HỆ THỐNG ĐỂ GỬI (Bạn có thể điều chỉnh hàm find này theo Repo thực tế của bạn)
            List<User> admins = userRepo.findAll().stream()
                    .filter(u -> u.getRoles().stream().anyMatch(r -> r.getName().equals("SUPER_ADMIN") || r.getName().equals("OFFICE_ADMIN")))
                    .collect(Collectors.toList());

            for (User admin : admins) {
                Map<String, Object> params = new HashMap<>();
                params.put("recipientName", admin.getFullName());
                params.put("classTitle", proposal.getTopic());
                params.put("status", "WARNING"); // Mượn màu Vàng Cam của HTML để báo hiệu cần xử lý
                params.put("message", "Giảng viên <b>" + instructorName + "</b> vừa gửi một đề xuất Workshop mới. Vui lòng vào hệ thống kiểm tra và phê duyệt.");

                notificationFacadeService.sendNotification(
                        admin.getId(),
                        "🔔 Đề xuất Workshop mới: " + proposal.getTopic(),
                        "Có đề xuất Workshop mới từ giảng viên " + instructorName + " đang chờ duyệt.",
                        "/admin/workshop-proposals", // Đường dẫn chuẩn bên file MainLayout của bạn
                        NotificationType.CLASS_STATUS_UPDATE, // Dùng form HTML cập nhật trạng thái
                        NotificationChannel.WEB_AND_EMAIL,
                        params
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

        ClassSchedule schedule = classScheduleRepo.findFirstByClassIdOrderByStartTimeAsc(clazz.getId())
                .orElse(null);

        // 🌟 TÍNH TOÁN TRẠNG THÁI REAL-TIME DỰA VÀO THỜI GIAN 🌟
        String finalStatus = clazz.getStatus() != null ? clazz.getStatus().name() : "DRAFT";

        // Nếu lớp đang ở trạng thái OPEN, hệ thống sẽ tự kiểm tra xem đã đến giờ học chưa
        if ("OPEN".equals(finalStatus) && schedule != null && schedule.getStartTime() != null) {
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime start = schedule.getStartTime();
            LocalDateTime end = schedule.getEndTime(); // Giả định có EndTime

            if (now.isAfter(start) && (end == null || now.isBefore(end))) {
                finalStatus = "IN_PROGRESS"; // Đang diễn ra
            } else if (end != null && now.isAfter(end)) {
                finalStatus = "COMPLETED"; // Đã kết thúc
            }
        }

        // TÙY CHỌN: Nếu bạn muốn hiển thị RATED khi có ít nhất 1 học viên đã RATE
        // Bạn có thể check trong bảng Feedback, nếu có bài nộp của lớp này thì gán:
        // finalStatus = "RATED";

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
            // Đồng bộ trạng thái REJECTED xuống Schedule
            schedule.setOperatorStatus("REJECTED");

            if (admin != null) {
                notificationFacadeService.sendNotification(
                        admin.getId(),
                        "❌ Trợ giảng từ chối Workshop: " + clazz.getTitle(),
                        "Trợ giảng đã từ chối nhận lớp Workshop này. Vui lòng vào hệ thống để phân công người khác.",
                        "/admin/classes",
                        null,
                        NotificationChannel.WEB_AND_EMAIL
                );
            }
        }

        classScheduleRepo.save(schedule);
        classRepo.save(clazz);
    }
}
