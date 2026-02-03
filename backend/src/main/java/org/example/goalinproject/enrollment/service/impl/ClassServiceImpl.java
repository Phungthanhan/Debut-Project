package org.example.goalinproject.enrollment.service.impl;

import lombok.RequiredArgsConstructor;

import org.example.goalinproject.enrollment.model.response.JoinInfoResponse;
import org.example.goalinproject.entity.ClassEntity;
import org.example.goalinproject.entity.StudentProfiles; // Import StudentProfiles
import org.example.goalinproject.enrollment.repository.EnrollmentClassParticipationRepository;
import org.example.goalinproject.repository.ClassRepository;
import org.example.goalinproject.repository.StudentProfileRepository; // Import Repo này
import org.example.goalinproject.utils.SecurityUtil;
import org.springframework.stereotype.Service;
import org.example.goalinproject.enrollment.enums.ParticipationStatus;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ClassServiceImpl {

    private final ClassRepository classRepository;
    private final EnrollmentClassParticipationRepository participationRepo;

    // 🔥 1. INJECT THÊM REPO NÀY
    private final StudentProfileRepository studentProfileRepository;

    public JoinInfoResponse getJoinInfo(Long classId) {
        // 1. Lấy User ID từ Token (Ví dụ: 7)
        Long userId = SecurityUtil.getCurrentUserId();

        // 🔥 2. TÌM STUDENT PROFILE TƯƠNG ỨNG (Ví dụ: Tìm ra Student ID 4)
        StudentProfiles student = studentProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy hồ sơ học viên."));

        // 🔥 3. DÙNG STUDENT ID ĐỂ CHECK (Thay vì dùng userId)
        boolean canJoin = participationRepo.existsByClassIdAndStudentIdAndStatusIn(
                classId,
                student.getId(), // <-- Fix quan trọng nhất ở đây
                List.of(ParticipationStatus.REGISTERED, ParticipationStatus.STUDYING)
        );

        if (!canJoin) {
            // Đây chính là nguyên nhân gây lỗi 400 trước đó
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
                        .meetingUrl("https://meet.google.com/abc-xyz-123") // Mockup link
                        .sessionTitle("Buổi học: Tư duy phản biện")
                        .build())
                .build();
    }
}