package org.example.goalinproject.class_service_management.service;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.class_service_management.dto.response.ClassParticipationResponse;

import org.example.goalinproject.enrollment.enums.ClassStatus;
import org.example.goalinproject.enrollment.enums.ParticipationStatus;
import org.example.goalinproject.entity.ClassEntity;
import org.example.goalinproject.entity.ClassParticipation;
import org.example.goalinproject.entity.StudentProfiles; // (Hoặc StudentProfile tùy tên class bạn)
import org.example.goalinproject.entity.User;
import org.example.goalinproject.repository.ClassParticipationRepository;
import org.example.goalinproject.repository.ClassRepository;
import org.example.goalinproject.repository.StudentProfileRepository; // ✅ Import mới
import org.example.goalinproject.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ClassRegistrationService {

    private final ClassRepository classRepository;
    private final ClassParticipationRepository participationRepository;
    private final UserRepository userRepository;

    // 🔥 Inject thêm cái này để tìm info học viên
    private final StudentProfileRepository studentProfileRepository;

    // --- 1. LẤY DANH SÁCH HỌC VIÊN TRONG LỚP ---
    public List<ClassParticipationResponse> getClassRegistrations(Long classId) {
        // B1. Lấy danh sách tham gia (Chỉ chứa ID)
        // ⚠️ Nhớ sửa Repo: findByClassEntityId -> findByClassId
        List<ClassParticipation> participations = participationRepository.findByClassId(classId);

        if (participations.isEmpty()) {
            return List.of();
        }

        // B2. Gom tất cả Student ID (Profile ID) để query 1 lần (Batch Fetching)
        Set<Long> profileIds = participations.stream()
                .map(ClassParticipation::getStudentId)
                .collect(Collectors.toSet());

        // B3. Query lấy thông tin Profile
        List<StudentProfiles> profiles = studentProfileRepository.findAllById(profileIds);

        // B4. Tạo Map để tra cứu nhanh (ID -> Profile)
        Map<Long, StudentProfiles> profileMap = profiles.stream()
                .collect(Collectors.toMap(StudentProfiles::getId, Function.identity()));

        // B5. Map data vào DTO
        return participations.stream()
                .map(p -> {
                    StudentProfiles profile = profileMap.get(p.getStudentId());
                    return toResponse(p, profile);
                })
                .collect(Collectors.toList());
    }

    // Hàm phụ trợ convert (Ghép Entity + Profile rời)
    private ClassParticipationResponse toResponse(ClassParticipation entity, StudentProfiles profile) {
        Long studentUserId = null;
        String name = "---";
        String email = "---";
        String phone = "---";
        String avatar = "";

        if (profile != null) {
            name = profile.getFullName();
            avatar = profile.getAvatar();
            phone = profile.getPhone();

            // Lấy thông tin User từ Profile (Nếu Profile vẫn giữ quan hệ User)
            // Nếu Profile cũng refactor sang userId thì sửa đoạn này thành: userRepository.findById(profile.getUserId())
            if (profile.getUser() != null) {
                studentUserId = profile.getUser().getId();
                email = profile.getUser().getEmail();
            }
        }

        return ClassParticipationResponse.builder()
                .id(entity.getId())
                .status(entity.getStatus())
                .createdAt(entity.getCreatedAt())
                .studentId(studentUserId) // Trả về UserID cho Frontend link tới trang chi tiết user
                .studentName(name)
                .studentEmail(email)
                .studentPhone(phone)
                .studentAvatar(avatar)
                .build();
    }
    // --- 2. XEM DUNG LƯỢNG LỚP ---
    public Map<String, Object> getClassCapacity(Long classId) {
        ClassEntity clazz = classRepository.findById(classId)
                .orElseThrow(() -> new RuntimeException("Lớp không tồn tại"));

        // ⚠️ Nhớ sửa Repo: countCurrentStudents phải viết lại Query để dùng class_id
        // Hoặc dùng countByClassIdAndStatusIn...
        long currentCount = participationRepository.countByClassIdAndStatusIn(
                classId,
                List.of(ParticipationStatus.REGISTERED, ParticipationStatus.STUDYING)
        );

        return Map.of(
                "current", currentCount,
                "max", clazz.getTargetStudentCount() != null ? clazz.getTargetStudentCount() : 0,
                "isFull", clazz.getTargetStudentCount() != null && currentCount >= clazz.getTargetStudentCount()
        );
    }

    // --- 3. THÊM HỌC VIÊN (MANUAL ADD) ---
    @Transactional
    public ClassParticipation addStudentToClass(Long classId, Long userId) { // Input là UserID (từ dropdown admin)
        // 1. Check Lớp
        ClassEntity clazz = classRepository.findById(classId)
                .orElseThrow(() -> new RuntimeException("Lớp học không tồn tại"));

        if (clazz.getStatus() != ClassStatus.OPEN && clazz.getStatus() != ClassStatus.DRAFT) {
            throw new RuntimeException("Lớp học không trong thời gian tuyển sinh");
        }

        // 2. Check User & Lấy Profile
        // Vì tham gia lớp là tham gia bằng "Hồ sơ học viên" (Profile), không phải User Account
        User studentUser = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Tài khoản người dùng không tồn tại"));

        StudentProfiles profile = studentUser.getStudentProfile();
        // Nếu User ko map trực tiếp, hãy dùng: studentProfileRepository.findByUserId(userId)

        if (profile == null) {
            throw new RuntimeException("Học viên chưa cập nhật hồ sơ (Profile), không thể thêm vào lớp!");
        }

        Long profileId = profile.getId();

        // 3. Check đã tồn tại chưa (Dùng ID)
        // ⚠️ Cần thêm hàm này vào Repo: findByClassIdAndStudentId(Long classId, Long studentId)
        Optional<ClassParticipation> existingOpt = participationRepository.findByClassIdAndStudentId(classId, profileId);

        ParticipationStatus initialStatus = Boolean.TRUE.equals(clazz.getRequiresPaymentBeforeConfirm())
                ? ParticipationStatus.PENDING_PAYMENT
                : ParticipationStatus.REGISTERED;

        if (existingOpt.isPresent()) {
            ClassParticipation existing = existingOpt.get();
            if (existing.getStatus() != ParticipationStatus.CANCELLED) {
                throw new RuntimeException("Học viên này đã có trong lớp!");
            }
            // Nếu đã hủy trước đó -> Khôi phục lại
            existing.setStatus(initialStatus);
            existing.setCreatedAt(LocalDateTime.now());
            return participationRepository.save(existing);
        }

        // 4. Tạo mới (Chỉ Set ID)
        ClassParticipation newParticipation = ClassParticipation.builder()
                .classId(classId)      // ✅ Set ID
                .studentId(profileId)  // ✅ Set ID (Profile ID)
                .status(initialStatus)
                .build();

        return participationRepository.save(newParticipation);
    }
}