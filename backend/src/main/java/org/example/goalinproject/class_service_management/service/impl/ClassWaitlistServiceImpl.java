package org.example.goalinproject.class_service_management.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.class_service_management.dto.request.InviteWaitlistRequest;
import org.example.goalinproject.class_service_management.dto.response.WaitlistResponseDTO;
import org.example.goalinproject.class_service_management.enums.WaitlistStatus;
import org.example.goalinproject.class_service_management.service.ClassWaitlistService;
import org.example.goalinproject.class_service_management.service.NotificationService;
import org.example.goalinproject.enrollment.enums.ParticipationStatus;
import org.example.goalinproject.entity.ClassEntity;
import org.example.goalinproject.entity.ClassParticipation;
import org.example.goalinproject.entity.ClassWaitlist;
import org.example.goalinproject.entity.StudentProfiles;
import org.example.goalinproject.repository.ClassParticipationRepository;
import org.example.goalinproject.repository.ClassRepository;
import org.example.goalinproject.repository.ClassWaitlistRepository;
import org.example.goalinproject.repository.StudentProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ClassWaitlistServiceImpl implements ClassWaitlistService {

    private final ClassWaitlistRepository waitlistRepository;
    private final ClassRepository classRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final NotificationService notificationService;
    private final ClassParticipationRepository participationRepository;

    // 1. Học sinh bấm tham gia hàng đợi
    @Transactional
    public void joinWaitlist(Long classId, Long userId) {
        // 🔥 1. Kiểm tra xem lớp học có tồn tại không
        classRepository.findById(classId)
                .orElseThrow(() -> new RuntimeException("Lớp học không tồn tại!"));

        // 🔥 2. Dịch User ID thành Student Profile ID
        StudentProfiles studentProfile = studentProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Tài khoản của bạn chưa có hồ sơ học viên! Vui lòng cập nhật hồ sơ trước."));

        Long realStudentId = studentProfile.getId(); // Lấy đúng ID bảng student_profiles

        // 🔥 3. Kiểm tra xem đã spam chưa (Dùng ID thực tế)
        boolean alreadyInQueue = waitlistRepository.findByClassIdAndStudentIdAndStatusIn(
                classId, realStudentId, List.of(WaitlistStatus.WAITING, WaitlistStatus.INVITED)
        ).isPresent();

        if (alreadyInQueue) {
            throw new RuntimeException("Bạn đã nằm trong danh sách chờ của lớp này rồi!");
        }

        // 🔥 4. Lưu data chuẩn xác
        ClassWaitlist waitlist = ClassWaitlist.builder()
                .classId(classId)
                .studentId(realStudentId) // Lưu đúng ID Học sinh
                .status(WaitlistStatus.WAITING)
                .build();

        waitlistRepository.save(waitlist);
    }

    // 2. Nhân viên lấy danh sách chờ của 1 lớp
    public List<WaitlistResponseDTO> getWaitlistByClass(Long classId) {
        List<ClassWaitlist> waitlists = waitlistRepository
                .findByClassIdAndStatusOrderByCreatedAtAsc(classId, WaitlistStatus.WAITING);

        return waitlists.stream().map(w -> {
            // Join nhẹ để lấy tên học viên (Nếu dự án bạn lấy thông tin User khác thì sửa lại hàm này nhé)
            StudentProfiles student = studentProfileRepository.findById(w.getStudentId()).orElse(null);
            String name = student != null ? student.getFullName() : "Unknown";
            String email = student != null && student.getUser() != null ? student.getUser().getEmail() : "";

            return WaitlistResponseDTO.builder()
                    .id(w.getId())
                    .studentId(w.getStudentId())
                    .studentName(name)
                    .studentEmail(email)
                    .status(w.getStatus().name())
                    .createdAt(w.getCreatedAt())
                    .build();
        }).collect(Collectors.toList());
    }

    // 3. Nhân viên GỬI LỜI MỜI (Phân bổ lớp)
    @Transactional
    public void inviteStudents(InviteWaitlistRequest request) {
        // Lấy lớp chuẩn bị mời vào
        ClassEntity invitedClass = classRepository.findById(request.getInvitedClassId())
                .orElseThrow(() -> new RuntimeException("Lớp học mời vào không tồn tại!"));

        // Lấy tất cả các học sinh đang được bôi đen
        List<ClassWaitlist> waitlists = waitlistRepository.findAllById(request.getWaitlistIds());

        for (ClassWaitlist w : waitlists) {
            if (w.getStatus() != WaitlistStatus.WAITING) continue; // Chỉ mời người đang chờ

            LocalDateTime expireTime = LocalDateTime.now().plusHours(24);

            w.setInvitedClassId(invitedClass.getId()); // Gắn lớp thực tế phân bổ
            w.setStatus(WaitlistStatus.INVITED);       // Đổi trạng thái
            w.setInvitedAt(LocalDateTime.now());
            w.setInviteExpiresAt(expireTime); // Cho hạn 24h để thanh toán

            // 🔥 LOGIC GỬI EMAIL: Lấy thông tin User của học sinh để gửi mail
            studentProfileRepository.findById(w.getStudentId()).ifPresent(sp -> {
                if (sp.getUser() != null) {
                    // 🔥 ĐÃ SỬA: Bổ sung classTypeId vào lời gọi hàm
                    notificationService.notifyWaitlistInvitation(
                            sp.getUser(),
                            sp.getFullName(),
                            invitedClass.getTitle(),
                            expireTime,
                            invitedClass.getId(),
                            invitedClass.getClassTypeId() // Truyền type ID xuống để tự động map Enum
                    );
                }
            });
        }

        // Lưu toàn bộ danh sách xuống DB
        waitlistRepository.saveAll(waitlists);
    }

    // ==============================================================
    // 🔥 API 4: XỬ LÝ KHI HỌC VIÊN THANH TOÁN THÀNH CÔNG (WEBHOOK)
    // ==============================================================
    @Transactional
    @Override
    public void confirmWaitlistPayment(Long waitlistId) {
        // 1. Tìm phiếu chờ của học viên
        ClassWaitlist waitlist = waitlistRepository.findById(waitlistId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy thông tin Waitlist!"));

        // 2. Validate trạng thái (Chỉ xử lý những người đang được mời)
        if (waitlist.getStatus() != WaitlistStatus.INVITED) {
            throw new RuntimeException("Phiếu chờ này chưa được mời hoặc đã xử lý xong!");
        }

        // 3. (Optional) Kiểm tra xem đã quá hạn thanh toán chưa
        if (waitlist.getInviteExpiresAt() != null && LocalDateTime.now().isAfter(waitlist.getInviteExpiresAt())) {
            waitlist.setStatus(WaitlistStatus.EXPIRED);
            waitlistRepository.save(waitlist);
            throw new RuntimeException("Lời mời này đã quá hạn thanh toán! Vui lòng xếp hàng lại.");
        }

        // 4. Đổi trạng thái Waitlist thành JOINED (Đã đóng tiền)
        waitlist.setStatus(WaitlistStatus.JOINED);
        waitlistRepository.save(waitlist);

        // 5. 🔥 "NHẬP HỘ KHẨU" CHO HỌC VIÊN VÀO BẢNG CHÍNH THỨC
        ClassParticipation participation = new ClassParticipation();
        participation.setClassId(waitlist.getInvitedClassId()); // Đưa vào lớp ĐÃ BẺ LÁI (VD: 1009)
        participation.setStudentId(waitlist.getStudentId());
        participation.setStatus(ParticipationStatus.REGISTERED);
        participationRepository.save(participation);

        // 6. Cập nhật tăng sĩ số (current_students) của lớp lên 1
        ClassEntity clazz = classRepository.findById(waitlist.getInvitedClassId()).orElse(null);
        if (clazz != null) {
            int current = clazz.getCurrentStudents() != null ? clazz.getCurrentStudents() : 0;
            clazz.setCurrentStudents(current + 1);
            classRepository.save(clazz);
        }
    }
}