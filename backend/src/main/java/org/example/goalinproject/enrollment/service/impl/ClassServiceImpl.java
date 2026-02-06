package org.example.goalinproject.enrollment.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.enrollment.dto.response.JoinInfoResponse;
import org.example.goalinproject.entity.ClassEntity;
import org.example.goalinproject.entity.StudentProfiles;
import org.example.goalinproject.entity.User; // Import User
import org.example.goalinproject.enrollment.repository.EnrollmentClassParticipationRepository;
import org.example.goalinproject.repository.ClassRepository;
import org.example.goalinproject.repository.StudentProfileRepository;
import org.springframework.stereotype.Service;
import org.example.goalinproject.enrollment.enums.ParticipationStatus;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ClassServiceImpl {

    private final ClassRepository classRepository;
    private final EnrollmentClassParticipationRepository participationRepo;
    private final StudentProfileRepository studentProfileRepository;

    // 🔥 SỬA: Thêm tham số User currentUser vào đây
    public JoinInfoResponse getJoinInfo(Long classId, User currentUser) {

        // 1. Kiểm tra User (Đã được inject từ Controller, nhưng check null cho chắc)
        if (currentUser == null) {
            throw new RuntimeException("Bạn cần đăng nhập để truy cập.");
        }
        Long userId = currentUser.getId(); // ✅ Lấy ID từ object User, không dùng SecurityUtil

        // 2. Tìm Student Profile
        StudentProfiles student = studentProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy hồ sơ học viên."));

        // 3. Check quyền tham gia
        boolean canJoin = participationRepo.existsByClassIdAndStudentIdAndStatusIn(
                classId,
                student.getId(),
                List.of(ParticipationStatus.REGISTERED, ParticipationStatus.STUDYING)
        );

        if (!canJoin) {
            throw new RuntimeException("Bạn chưa đăng ký lớp học này hoặc chưa đến giờ vào lớp.");
        }

        ClassEntity clazz = classRepository.findById(classId)
                .orElseThrow(() -> new RuntimeException("Lớp học không tồn tại"));

        return JoinInfoResponse.builder()
                .classId(clazz.getId())
                .classTitle(clazz.getTitle())
                .status("studying")
                .joinInfo(JoinInfoResponse.JoinInfoDetail.builder()
                        .platform("Google Meet")
                        .meetingUrl("https://meet.google.com/abc-xyz-123")
                        .sessionTitle("Buổi học: Tư duy phản biện")
                        .build())
                .build();
    }
}