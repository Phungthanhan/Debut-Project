package org.example.goalinproject.workshop_management.service.impl;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.auth.security.SecurityUtils;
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

@Service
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

        // 🛠️ GIẢNG VIÊN KHÔNG ĐƯỢC SET THỜI GIAN NỮA NÊN KHÔNG CẦN MAP startDate/endDate Ở ĐÂY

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

        // 🛠️ ĐÃ XÓA LOGIC SET THỜI GIAN CỦA INSTRUCTOR Ở ĐÂY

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

        // 🛠️ XÓA MAP THỜI GIAN VÌ INSTRUCTOR KHÔNG NHẬP NỮA
        // if (req.getStartDate() != null) proposal.setStartDate(req.getStartDate());
        // if (req.getEndDate() != null) proposal.setEndDate(req.getEndDate());
        // if (req.getMeetingUrl() != null) proposal.setMeetingUrl(req.getMeetingUrl());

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

    // 🛠️ CẬP NHẬT HÀM MAP RESPONSE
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

                // Lấy thời gian do Admin xếp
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
        return proposalRepo.save(proposal);
    }

    @Override
    public WorkshopProposal rejectProposal(Long id, String reason) {
        WorkshopProposal proposal = getProposalDetail(id);
        proposal.setStatus(WorkshopProposalStatus.REJECTED);
        proposal.setRejectionReason(reason); // 🛠️ Bổ sung lưu lý do từ chối
        return proposalRepo.save(proposal);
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
    public ClassEntity updateWorkshopInfo(Long id, WorkshopClassUpdateRequest req) {
        ClassEntity clazz = getWorkshopDetail(id);

        // 1. Update thông tin cơ bản trên bảng Class
        if (req.getPrice() != null) clazz.setPrice(req.getPrice());
        ClassEntity savedClass = classRepo.save(clazz);

        // 2. Update thông tin thời gian & meeting trên bảng ClassSchedule
        if (req.getStartDate() != null || req.getMeetingUrl() != null) {
            ClassSchedule schedule = classScheduleRepo.findFirstByClassIdOrderByStartTimeAsc(id)
                    .orElseGet(() -> {
                        ClassSchedule newSch = new ClassSchedule();
                        newSch.setClassId(clazz.getId());
                        return newSch;
                    });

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
        }
        return savedClass;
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
            throw new RuntimeException("Cần cập nhật thời gian bắt đầu (Schedule) trước khi Publish");
        }

        if (Boolean.TRUE.equals(schedule.getIsCustomMeetingLink()) &&
                (schedule.getMeetingUrl() == null || schedule.getMeetingUrl().trim().isEmpty())) {
            throw new RuntimeException("Bạn đã chọn link meeting tùy chỉnh, vui lòng nhập Link Meeting trước khi Publish.");
        }

        // 🛠️ THÊM ĐIỀU KIỆN CHẶN PUBLISH NẾU GIẢNG VIÊN CHƯA XÁC NHẬN (chưa có confirmedBy)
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
        return proposalRepo.save(proposal);
    }

    @Override
    public WorkshopResponse getWorkshopDetailDTO(Long id) {
        ClassEntity clazz = classRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Workshop không tồn tại"));

        ClassSchedule schedule = classScheduleRepo.findFirstByClassIdOrderByStartTimeAsc(clazz.getId())
                .orElse(null);

        return WorkshopResponse.builder()
                .id(clazz.getId())
                .title(clazz.getTitle())
                .price(clazz.getPrice())
                .status(clazz.getStatus() != null ? clazz.getStatus().name() : null)
                .startDate(schedule != null ? schedule.getStartTime() : null)
                .endDate(schedule != null ? schedule.getEndTime() : null)
                .meetingUrl(schedule != null ? schedule.getMeetingUrl() : null)
                .confirmedBy(clazz.getConfirmedBy())
                .build();
    }

    // 🛠️ HÀM MỚI: DÀNH CHO GIẢNG VIÊN XÁC NHẬN LỊCH DẠY
    @Override
    @Transactional
    public void instructorConfirmSchedule(Long proposalId) {
        // Tự lấy User hiện tại để gán vào trường confirmedBy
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
}
