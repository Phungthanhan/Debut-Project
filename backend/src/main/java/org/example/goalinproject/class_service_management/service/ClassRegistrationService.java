package org.example.goalinproject.class_service_management.service;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.class_service_management.dto.request.RescheduleRequestDTO;
import org.example.goalinproject.class_service_management.dto.response.ClassParticipationResponse;

import org.example.goalinproject.enrollment.enums.ClassStatus;
import org.example.goalinproject.enrollment.enums.ParticipationStatus;
import org.example.goalinproject.entity.ClassEntity;
import org.example.goalinproject.entity.ClassParticipation;
import org.example.goalinproject.entity.StudentProfiles; // (Hoặc StudentProfile tùy tên class bạn)
import org.example.goalinproject.entity.User;
import org.example.goalinproject.repository.*;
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
    // 🔥 Thêm dòng này để gọi bảng lịch học
    private final ClassScheduleRepository scheduleRepository;
    // 🔥 Thêm dòng này để gọi bảng Class Type
    private final ClassTypeRepository classTypeRepository;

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

    @Transactional
    public void rescheduleClass(RescheduleRequestDTO request) {
        // 1. Tìm phiếu đăng ký hiện tại
        ClassParticipation participation = participationRepository.findById(request.getParticipationId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy thông tin đăng ký!"));

        // 2. Lấy thông tin Lớp cũ và Lớp mới
        ClassEntity oldClass = classRepository.findById(participation.getClassId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy lớp học cũ!"));
        ClassEntity newClass = classRepository.findById(request.getNewClassId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy lớp học mới!"));

        // ==============================================================
        // 🔥 PHẦN B: CHECK DEAD-TIME CHO COACHING 1:1 (Lấy từ bảng Schedule)
        // ==============================================================
        // Xóa sạch đoạn loằng ngoằng cũ đi, thay bằng 1 dòng này thôi sếp:
        boolean isCoaching1on1 = (oldClass.getClassTypeId() != null && oldClass.getClassTypeId() == 2L);

        // Nếu không phải Admin ép dời, mà là User tự dời Coaching 1:1
        if (!request.isSystemAction() && isCoaching1on1) {

            // 1. Gọi DB tìm buổi học đầu tiên của lớp này
            LocalDateTime startTime = scheduleRepository.findFirstByClassIdOrderByStartTimeAsc(oldClass.getId())
                    .map(schedule -> schedule.getStartTime()) // Nếu có lịch thì lấy start_time
                    .orElse(oldClass.getRegistrationDeadline()); // Nếu chưa xếp lịch thì tạm dùng hạn chót đăng ký

            // 2. Check: Thời điểm hiện tại + 24h có vượt quá Giờ bắt đầu không?
            if (startTime != null && LocalDateTime.now().plusHours(24).isAfter(startTime)) {
                throw new RuntimeException("No-show Penalty: Không thể tự dời/hủy lịch Coaching 1:1 khi chỉ còn dưới 24h trước giờ bắt đầu. Vui lòng liên hệ Admin!");
            }
        }

        // ==============================================================
        // 🔥 PHẦN A: CHECK QUOTA DỜI LỊCH (TỐI ĐA 2 LẦN)
        // ==============================================================
        if (!request.isSystemAction()) {
            if (participation.getRescheduleCount() >= 2) {
                throw new RuntimeException("Bạn đã hết lượt dời lịch tự động (Tối đa 2 lần). Vui lòng liên hệ Admin để được hỗ trợ!");
            }
            // Hợp lệ -> Tăng số lần dời lịch lên 1
            participation.setRescheduleCount(participation.getRescheduleCount() + 1);
        }

        // ==============================================================
        // 🔥 THỰC THI CHUYỂN LỚP
        // ==============================================================
        // 1. Cập nhật lại ID lớp mới cho học viên (ĐÃ FIX BIẾN)
        participation.setClassId(request.getNewClassId());
        participationRepository.save(participation);

        // 2. (Quan trọng) Cập nhật sĩ số an toàn (Tránh NullPointerException)
        int oldCurrent = oldClass.getCurrentStudents() != null ? oldClass.getCurrentStudents() : 0;
        int newCurrent = newClass.getCurrentStudents() != null ? newClass.getCurrentStudents() : 0;

        oldClass.setCurrentStudents(Math.max(0, oldCurrent - 1));
        newClass.setCurrentStudents(newCurrent + 1);

        classRepository.save(oldClass);
        classRepository.save(newClass);
    }
}