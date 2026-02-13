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

        // 🔹 Dùng Enum
        proposal.setStatus(WorkshopProposalStatus.APPROVED);

        ClassEntity clazz = new ClassEntity();
        clazz.setTitle(proposal.getTopic());
        clazz.setDescription(proposal.getDescription());
        clazz.setThumbnail(proposal.getThumbnailUrl());

        // 🔹 Dùng Enum
        clazz.setStatus(ClassStatus.DRAFT);
        clazz.setCreatedAt(LocalDateTime.now());
        clazz.setWorkshopProposalId(proposal.getId());
        ClassEntity savedClass = classRepo.save(clazz);

        proposal.setApprovedClassId(savedClass.getId());
        return proposalRepo.save(proposal);
    }
    @Override
    public WorkshopProposal rejectProposal(Long id, String reason) {
        WorkshopProposal proposal = getProposalDetail(id);
        // 🔹 Dùng Enum
        proposal.setStatus(WorkshopProposalStatus.REJECTED);
        return proposalRepo.save(proposal);
    }

    // ... (Các hàm Class/Workshop giữ nguyên) ...
    // Copy lại các hàm từ getAllWorkshops đến exportRegistrations ở đây

    @Override
    public List<WorkshopResponse> getAllWorkshops() {
        List<ClassEntity> entities = classRepo.findAll();
        return entities.stream().map(e -> WorkshopResponse.builder()
                .id(e.getId())
                .title(e.getTitle())
                .status(e.getStatus() != null ? e.getStatus().name() : null)
                .startDate(e.getStartDate())
                .price(e.getPrice())
                .build()
        ).collect(Collectors.toList());
    }
    // ... Copy tiếp các hàm còn lại ...
    @Override
    public ClassEntity getWorkshopDetail(Long id) {
        return classRepo.findById(id).orElseThrow(() -> new RuntimeException("Workshop not found"));
    }

    @Override
    public ClassEntity updateWorkshopInfo(Long id, WorkshopClassUpdateRequest req) {
        ClassEntity clazz = getWorkshopDetail(id);
        if (req.getStartDate() != null) clazz.setStartDate(req.getStartDate());
        if (req.getPrice() != null) clazz.setPrice(req.getPrice());
        return classRepo.save(clazz);
    }

    @Override
    public ClassEntity updateRules(Long id, WorkshopRuleRequest req) {
        ClassEntity clazz = getWorkshopDetail(id);
        WorkshopRules rules = clazz.getWorkshopRules();
        if (rules == null) { rules = new WorkshopRules(); }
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
        if (clazz.getStartDate() == null) throw new RuntimeException("Cần cập nhật ngày bắt đầu trước khi Publish");
        // 🔹 Dùng Enum
        clazz.setStatus(ClassStatus.OPEN);
        return classRepo.save(clazz);
    }

    @Override
    @Transactional
    public ClassEntity cancelWorkshop(Long id, String reason) {
        ClassEntity clazz = classRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Lớp học không tồn tại"));

        // 🔹 Dùng Enum
        clazz.setStatus(ClassStatus.CANCELLED);
        ClassEntity savedClass = classRepo.save(clazz);

        Long proposalId = clazz.getServiceId();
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

    // 2. API Gửi đề xuất (SỬA LỖI CASE STATUS)
    @Override
    public WorkshopProposal submitProposal(Long id) {
        WorkshopProposal proposal = proposalRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đề xuất"));

        if (proposal.getStatus() != WorkshopProposalStatus.DRAFT &&
                proposal.getStatus() != WorkshopProposalStatus.REJECTED) {
            throw new RuntimeException("Chỉ có thể gửi đề xuất đang ở trạng thái Nháp hoặc Bị từ chối.");
        }

        // 🔹 Dùng Enum
        proposal.setStatus(WorkshopProposalStatus.PENDING);
        return proposalRepo.save(proposal);
    }
}
