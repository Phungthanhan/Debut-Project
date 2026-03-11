package org.example.goalinproject.interaction_feedback.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.auth.security.SecurityUtils;
import org.example.goalinproject.enrollment.enums.ClassStatus;
import org.example.goalinproject.enrollment.enums.ParticipationStatus;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.interaction_feedback.dto.response.MyEnrollmentResponse;
import org.example.goalinproject.interaction_feedback.dto.response.ProgramResponse;
import org.example.goalinproject.interaction_feedback.enums.EnrollmentStatus;
import org.example.goalinproject.interaction_feedback.service.CommunityService;
import org.example.goalinproject.repository.*;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CommunityServiceImpl implements CommunityService {
    private final ClassRepository classRepository;
    private final ClassParticipationRepository participationRepository;
    private final StudentProfileRepository studentRepository;
    private final UserRepository userRepository;
    private final ClassScheduleRepository classScheduleRepository;

    // Helper: Lấy StudentProfile từ User đang đăng nhập
    private StudentProfiles getCurrentStudent() {
        String email = SecurityUtils.getCurrentUserLogin();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy user với email: " + email));

        return studentRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Hồ sơ sinh viên chưa được tạo."));
    }

    // 1. Lấy danh sách (ĐÃ SỬA: Lấy từ ClassEntity)
    @Override
    public List<ProgramResponse> getPrograms() {
        List<ClassEntity> entities = classRepository.findAll();

        return entities.stream()
                // 🔹 Dùng Enum ClassStatus
                .filter(e -> e.getStatus() != ClassStatus.CANCELLED && e.getStatus() != ClassStatus.DRAFT)
                .map(entity -> {
                    ClassSchedule schedule = classScheduleRepository.findFirstSession(entity.getId()).orElse(null);
                    LocalDateTime startDate = (schedule != null) ? schedule.getStartTime() : null;

                    return ProgramResponse.builder()
                            .id(entity.getId())
                            .title(entity.getTitle())
                            .description(entity.getDescription())
                            .thumbnail(entity.getThumbnail())
                            .price(entity.getPrice())
                            .createdAt(entity.getCreatedAt())
                            .startDate(startDate)
                            .build();
                }).collect(Collectors.toList());
    }

    // ... (getProgramDetail giữ nguyên) ...
    @Override
    public ClassEntity getProgramDetail(Long id) {
        return classRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy chương trình/lớp học"));
    }

    @Override
    public String checkEnrollmentStatus(Long programId) {
        try {
            StudentProfiles student = getCurrentStudent();
            return participationRepository.findByStudentIdAndClassId(student.getId(), programId)
                    .map(participation -> participation.getStatus().name()) // ✅ Trả về tên String cho Frontend
                    .orElse(EnrollmentStatus.NOT_ENROLLED.name());
        } catch (Exception e) {
            return EnrollmentStatus.NOT_ENROLLED.name();
        }
    }

    @Override
    public ClassParticipation enroll(Long classId) {
        StudentProfiles student = getCurrentStudent();
        ClassEntity clazz = classRepository.findById(classId)
                .orElseThrow(() -> new RuntimeException("Lớp học không tồn tại"));

        if (clazz.getStatus() == ClassStatus.CANCELLED) {
            throw new RuntimeException("Lớp học này đã bị hủy, không thể đăng ký!");
        }
        ClassParticipation existing = participationRepository
                .findByStudentIdAndClassId(student.getId(), classId)
                .orElse(null);

        if (existing != null) {

            ParticipationStatus currentStatus = existing.getStatus();

            if (currentStatus == ParticipationStatus.REGISTERED || currentStatus == ParticipationStatus.COMPLETED) {
                throw new RuntimeException("Bạn đã đăng ký lớp này rồi.");
            }

            if (currentStatus == ParticipationStatus.CANCELLED) {
                existing.setStatus(ParticipationStatus.REGISTERED);
                existing.setCreatedAt(LocalDateTime.now());
                return participationRepository.save(existing);
            }
        }

        ClassParticipation p = new ClassParticipation();
        p.setClassId(clazz.getId());
        p.setStudentId(student.getId());
        // 🔹 Dùng Enum
        p.setStatus(ParticipationStatus.REGISTERED);
        p.setCreatedAt(LocalDateTime.now());

        return participationRepository.save(p);
    }

    @Override
    public void cancelEnrollment(Long enrollmentId) {
        ClassParticipation p = participationRepository.findById(enrollmentId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đăng ký"));

        if (!p.getStudentId().equals(getCurrentStudent().getId())) {
            throw new RuntimeException("Không có quyền hủy");
        }
        // 🔹 Dùng Enum
        p.setStatus(ParticipationStatus.CANCELLED);
        participationRepository.save(p);
    }

    @Override
    public List<MyEnrollmentResponse> getMyEnrollments() {
        StudentProfiles student = getCurrentStudent();
        List<ClassParticipation> participations = participationRepository.findActiveEnrollmentsByStudentId(student.getId());

        return participations.stream().map(p -> {
            Long classId = p.getClassId();
            ClassEntity clazz = classRepository.findById(classId)
                    .orElse(ClassEntity.builder()
                            .title("Lớp học không tồn tại/đã xóa")
                            .price(BigDecimal.ZERO)
                            .build());

            ClassSchedule schedule = classScheduleRepository.findFirstSession(classId).orElse(null);
            LocalDateTime startDate = (schedule != null) ? schedule.getStartTime() : null;
            LocalDateTime endDate = (schedule != null) ? schedule.getEndTime() : null;

            // 🛠️ LẤY TÊN GIẢNG VIÊN TỪ DATABASE
            String instructorName = "Chưa cập nhật";
            // Giả sử ClassEntity có trường createBy (lưu ID của người tạo/giảng viên)
            if (clazz.getCreateBy() != null) {
                // Tìm User dựa trên ID người tạo
                userRepository.findById(clazz.getCreateBy()).ifPresent(user -> {
                    // Ưu tiên lấy tên từ Profile Giảng viên (nếu có), nếu không lấy Email
                    if (user.getInstructorProfile() != null && user.getInstructorProfile().getFullName() != null) {
                        // Cần khai báo instructorName là mảng 1 phần tử hoặc AtomicReference nếu dùng trong lambda,
                        // nhưng cách đơn giản nhất là return ngay trong map hoặc tách hàm.
                        // Để dễ hiểu, ta làm thế này:
                    }
                });
            }

            // Cách viết gọn và an toàn nhất để gán biến trong Lambda:
            String finalInstructorName = "Chưa cập nhật";
            if (clazz.getCreateBy() != null) {
                User instructorUser = userRepository.findById(clazz.getCreateBy()).orElse(null);
                if (instructorUser != null) {
                    if (instructorUser.getInstructorProfile() != null && instructorUser.getInstructorProfile().getFullName() != null) {
                        finalInstructorName = instructorUser.getInstructorProfile().getFullName();
                    } else if (instructorUser.getFullName() != null) {
                        finalInstructorName = instructorUser.getFullName(); // Dùng hàm getFullName() bạn đã viết trong User.java
                    } else {
                        finalInstructorName = instructorUser.getEmail(); // Fallback cuối cùng
                    }
                }
            }

            // 🛠️ LẤY LINK TỪ SCHEDULE
            String meetingLink = (schedule != null) ? schedule.getMeetingUrl() : null;
            String zaloLink = (schedule != null) ? schedule.getZaloGroupLink() : null;

            return MyEnrollmentResponse.builder()
                    .id(p.getId())
                    .status(p.getStatus() != null ? p.getStatus().name() : null)
                    .enrolledAt(p.getCreatedAt())
                    .classId(clazz.getId())
                    .classTitle(clazz.getTitle())
                    .classThumbnail(clazz.getThumbnail())
                    .classPrice(clazz.getPrice())
                    .startDate(startDate)
                    .endDate(endDate)
                    // 🛠️ GÁN TÊN GIẢNG VIÊN VÀ LINK VÀO ĐÂY
                    .instructorName(finalInstructorName)
                    .meetingUrl(meetingLink)
                    .zaloGroupLink(zaloLink)
                    .classTypeId(clazz.getClassTypeId())
                    .feedbackFormId(clazz.getFeedbackFormId())
                    .build();
        }).toList();
    }
}
